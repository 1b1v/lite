package com.almarel.orion.framework.loader.packet;

/** Library-free lifecycle boundary; implementations may only be linked after downloads/classpath installation. */
public interface PacketRuntime extends AutoCloseable {
    void load();
    void initialize();
    @Override void close();
}
