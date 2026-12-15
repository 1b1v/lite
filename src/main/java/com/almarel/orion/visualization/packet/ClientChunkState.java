package com.almarel.orion.visualization.packet;

import java.util.HashMap;
import java.util.Map;

/** Per connection, not per UUID. Network-thread writes, main-thread reads. Tokens survive unload/reload races. */
final class ClientChunkState {
    private final Map<Long, Long> chunks = new HashMap<>();
    private long sequence;
    private boolean connected = true;

    synchronized void loaded(int x, int z) {
        if (connected) chunks.put(key(x, z), ++sequence);
    }
    synchronized void unloaded(int x, int z) { chunks.remove(key(x, z)); }
    synchronized void reset() { chunks.clear(); }
    synchronized void disconnect() { connected = false; chunks.clear(); }
    synchronized long token(int x, int z) { return connected ? chunks.getOrDefault(key(x, z), 0L) : 0; }
    synchronized boolean connected() { return connected; }
    private static long key(int x, int z) { return ((long) x << 32) | (z & 0xFFFFFFFFL); }
}
