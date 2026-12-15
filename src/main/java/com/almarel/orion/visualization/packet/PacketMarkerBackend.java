package com.almarel.orion.visualization.packet;

import com.almarel.orion.visualization.marker.PointMarker;
import com.almarel.orion.visualization.marker.PointMarkerBackend;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.ConnectionState;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import io.github.twme.virtualentities.VirtualEntity;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Owns only our virtual manager and packet listener, never PacketEvents init/terminate or server entities. */
public final class PacketMarkerBackend implements PointMarkerBackend {
    private final PacketClientChunks chunks = new PacketClientChunks();
    private final MarkerEntityIds ids = new MarkerEntityIds();
    private final Map<User, VirtualMarkerSession> sessions = new HashMap<>();
    private boolean started;
    private boolean closed;

    @Override public void start() {
        if (closed) throw new IllegalStateException("Marker transport closed; server restart required");
        if (started) return;
        PacketEvents.getAPI().getEventManager().registerListener(chunks);
        started = true;
    }

    @Override public boolean canRender(Player viewer, PointMarker marker) {
        if (closed || !started || PacketEvents.getAPI().isTerminated()) return false;
        User user = PacketEvents.getAPI().getPlayerManager().getUser(viewer);
        if (user == null || user.getEncoderState() != ConnectionState.PLAY) return false;
        var client = user.getClientVersion();
        if (client == null || !client.isRelease() || client.isOlderThan(ClientVersion.V_1_20_5)) return false;
        // Bukkit PE emits SERVER-native packets through the normal outbound pipeline.
        // ViaVersion/ViaBackwards translates them, just like packets for real TextDisplays.
        // Never require equality with the server protocol or rewrite metadata for the remote client here.
        var state = chunks.state(user);
        return state != null && state.token(marker.chunkX(), marker.chunkZ()) != 0;
    }

    @Override public Optional<Handle> tryCreate(Player viewer, PointMarker marker) {
        if (!canRender(viewer, marker)) return Optional.empty();
        User user = PacketEvents.getAPI().getPlayerManager().getUser(viewer);
        var state = chunks.state(user);
        if (state == null) return Optional.empty();
        long token = state.token(marker.chunkX(), marker.chunkZ());
        if (token == 0) return Optional.empty();
        var session = sessions.computeIfAbsent(user, ignored -> new VirtualMarkerSession(user, state, ids));
        try {
            var entity = session.create(marker);
            return Optional.of(new MarkerHandle(user, session, entity, token, marker));
        } catch (RuntimeException | LinkageError failure) {
            try { retire(user, session); } catch (RuntimeException cleanup) { failure.addSuppressed(cleanup); }
            throw new IllegalStateException("Cannot create virtual point marker", failure);
        }
    }

    private void retire(User user, VirtualMarkerSession session) {
        if (session.isEmpty()) {
            sessions.remove(user, session);
            session.close(); // Releases the library's retained viewer transport and connection reference.
        }
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        RuntimeException failure = null;
        try {
            for (var session : List.copyOf(sessions.values())) {
                try { session.close(); }
                catch (RuntimeException e) { if (failure == null) failure = e; else failure.addSuppressed(e); }
            }
        } finally {
            sessions.clear();
            chunks.close();
            PacketEvents.getAPI().getEventManager().unregisterListener(chunks);
        }
        if (failure != null) throw failure;
    }

    private final class MarkerHandle implements Handle {
        private final VirtualEntity entity;
        private final User user;
        private final VirtualMarkerSession session;
        private long token;
        private PointMarker marker;
        MarkerHandle(User user, VirtualMarkerSession session, VirtualEntity entity, long token, PointMarker marker) {
            this.user = user; this.session = session; this.entity = entity; this.token = token; this.marker = marker;
        }
        @Override public boolean isValid() {
            return !closed && !session.isClosed() && !entity.isRemoved() && token != 0
                    && session.chunks.token(marker.chunkX(), marker.chunkZ()) == token;
        }
        @Override public boolean update(PointMarker replacement) {
            long replacementToken = session.chunks.token(replacement.chunkX(), replacement.chunkZ());
            // Crossing a chunk boundary recreates the marker: an unload racing a teleport could otherwise
            // delete the source entity while the retained handle incorrectly adopts the destination token.
            if (!isValid() || replacement.chunkX() != marker.chunkX() || replacement.chunkZ() != marker.chunkZ()
                    || replacementToken != token) return false;
            if (!marker.style().equals(replacement.style())) {
                TextPointMetadata.style(entity.metadata(), replacement.style());
                entity.syncMetadata();
            }
            if (marker.x() != replacement.x() || marker.y() != replacement.y() || marker.z() != replacement.z()) {
                entity.teleport(VirtualMarkerSession.location(replacement));
            }
            marker = replacement;
            token = replacementToken;
            return true;
        }
        @Override public void remove() {
            try { entity.remove(); } finally { retire(user, session); }
        }
    }
}
