package com.almarel.orion.visualization.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.event.UserDisconnectEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Observes sent client chunks, never Bukkit worlds. Callbacks may run on Netty; no Bukkit access here. */
final class PacketClientChunks extends PacketListenerAbstract implements AutoCloseable {
    private final Map<User, ClientChunkState> connections = new ConcurrentHashMap<>();
    private volatile boolean closed;

    PacketClientChunks() { super(PacketListenerPriority.MONITOR); }
    ClientChunkState state(User user) { return connections.get(user); }

    @Override public void onPacketSend(PacketSendEvent event) {
        if (closed || event.isCancelled()) return;
        var type = event.getPacketType();
        User user = event.getUser();
        if (type == PacketType.Play.Server.CHUNK_DATA) {
            var chunk = PacketChunkCoordinates.read(event);
            int x = chunk.x(), z = chunk.z();
            // Capture before scheduling: completion must NEVER reinsert a disconnected User in the map.
            var state = track(user);
            if (state != null) event.getTasksAfterSend().add(() -> state.loaded(x, z));
        } else if (type == PacketType.Play.Server.UNLOAD_CHUNK) {
            var chunk = PacketChunkCoordinates.read(event);
            int x = chunk.x(), z = chunk.z();
            event.getTasksAfterSend().add(() -> {
                var state = connections.get(user);
                if (state != null) state.unloaded(x, z);
            });
        } else if (type == PacketType.Play.Server.RESPAWN || type == PacketType.Play.Server.JOIN_GAME
                || type == PacketType.Play.Server.CONFIGURATION_START) {
            event.getTasksAfterSend().add(() -> {
                var state = connections.get(user);
                if (state != null) state.reset();
            });
        }
    }

    @Override public synchronized void onUserDisconnect(UserDisconnectEvent event) {
        var state = connections.remove(event.getUser());
        if (state != null) state.disconnect();
    }

    private synchronized ClientChunkState track(User user) {
        return closed ? null : connections.computeIfAbsent(user, ignored -> new ClientChunkState());
    }

    @Override public synchronized void close() {
        closed = true;
        connections.values().forEach(ClientChunkState::disconnect);
        connections.clear();
    }
}
