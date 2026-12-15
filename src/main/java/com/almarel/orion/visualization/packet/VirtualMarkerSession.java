package com.almarel.orion.visualization.packet;

import com.almarel.orion.visualization.marker.PointMarker;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.ConnectionState;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.protocol.world.Location;
import io.github.twme.virtualentities.VirtualEntities;
import io.github.twme.virtualentities.VirtualEntity;
import io.github.twme.virtualentities.VirtualEntityManager;
import io.github.twme.virtualentities.VirtualViewer;

/** One manager/recipient per connection, closed when its last marker goes away. Main thread only. */
final class VirtualMarkerSession implements AutoCloseable {
    final ClientChunkState chunks;
    private final VirtualEntityManager entities;
    private final VirtualViewer recipient;

    VirtualMarkerSession(User user, ClientChunkState chunks, MarkerEntityIds ids) {
        this.chunks = chunks;
        entities = VirtualEntities.create(ids::next);
        // Reuse this EXACT recipient object: replacing it per marker would replay all existing entities.
        // This is the encoding version at our Bukkit pipeline boundary, NOT the remote client version.
        // VE uses it to choose movement packet types too. Via translates once, after User.sendPacket.
        var nativeVersion = PacketEvents.getAPI().getServerManager().getVersion().toClientVersion();
        recipient = VirtualViewer.of(user.getUUID(), nativeVersion, packet -> {
            if (chunks.connected() && !PacketEvents.getAPI().isTerminated() && user.getEncoderState() == ConnectionState.PLAY) user.sendPacket(packet);
        });
    }

    VirtualEntity create(PointMarker marker) {
        var entity = entities.entity(EntityTypes.TEXT_DISPLAY).metadata().build();
        try {
            TextPointMetadata.configure(entity.metadata(), marker.style());
            entity.addViewer(recipient).spawn(location(marker));
            return entity;
        } catch (RuntimeException | LinkageError failure) {
            try { entity.remove(); } catch (RuntimeException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    boolean isEmpty() { return entities.entities().isEmpty(); }
    boolean isClosed() { return entities.isClosed(); }
    @Override public void close() { entities.close(); }
    static Location location(PointMarker marker) { return new Location(marker.x(), marker.y(), marker.z(), 0, 0); }
}
