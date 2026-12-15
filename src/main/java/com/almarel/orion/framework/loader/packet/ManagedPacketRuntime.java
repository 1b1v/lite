package com.almarel.orion.framework.loader.packet;

import com.almarel.orion.framework.loader.DependencyManager;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Early optional-library lifecycle, independent of Guice/packet classes. Owns only our private runtime. */
public final class ManagedPacketRuntime implements AutoCloseable {
    @FunctionalInterface interface Libraries { void load() throws Exception; }
    private enum State { NEW, LOADED, READY, FAILED, CLOSED }
    private final Logger logger;
    private final Libraries libraries;
    private final Supplier<PacketRuntime> factory;
    private PacketRuntime runtime;
    private State state = State.NEW;

    public ManagedPacketRuntime(JavaPlugin plugin) {
        this(plugin.getLogger(), () -> new DependencyManager(plugin).loadPacketLibraries(),
                () -> Bridge.create(plugin));
    }
    ManagedPacketRuntime(Logger logger, Libraries libraries, Supplier<PacketRuntime> factory) {
        this.logger = logger; this.libraries = libraries; this.factory = factory;
    }

    /** onLoad: install both libraries first, THEN resolve implementation classes and inject PE. */
    public void load() {
        if (state != State.NEW) return;
        try {
            libraries.load();
            runtime = factory.get();
            runtime.load();
            state = State.LOADED;
        } catch (Exception | LinkageError failure) { fail(failure); }
    }

    /** onEnable after core dependency/FAWE guards, before the Guice graph and marker consumers. */
    public void initialize() {
        if (state != State.LOADED) return;
        try { runtime.initialize(); state = State.READY; }
        catch (RuntimeException | LinkageError failure) { fail(failure); }
    }

    public boolean isReady() { return state == State.READY; }

    private void fail(Throwable failure) {
        state = State.FAILED;
        try { if (runtime != null) runtime.close(); }
        catch (RuntimeException | LinkageError cleanup) { if (cleanup != failure) failure.addSuppressed(cleanup); }
        finally { runtime = null; }
        logger.log(Level.WARNING, "Private packet runtime unavailable; point markers disabled. Brushes remain available. "
                + "Check network/cache and restart the server to retry.", failure);
    }

    /** Called in Orion.onDisable finally, AFTER renderer cleanup, even when Bootstrap never finished. */
    @Override public void close() {
        if (state == State.CLOSED) return;
        state = State.CLOSED;
        try { if (runtime != null) runtime.close(); }
        catch (RuntimeException | LinkageError failure) { logger.log(Level.WARNING, "Failed to close private packet runtime", failure); }
    }

    private static final class Bridge {
        static PacketRuntime create(JavaPlugin plugin) { return new PacketEventsRuntime(plugin); }
    }
}
