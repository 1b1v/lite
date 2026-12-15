package com.almarel.orion.framework.loader.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.injector.ChannelInjector;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.settings.PacketEventsSettings;
import com.github.retrooper.packetevents.util.PEVersion;
import com.github.retrooper.packetevents.util.adventure.AdventureConversionInjector;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import io.github.retrooper.packetevents.injector.SpigotChannelInjector;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/** All PE bootstrap calls live here. Maven + Libby relocate every PE symbol to our private namespace. */
final class PacketEventsRuntime implements PacketRuntime {
    private final JavaPlugin plugin;
    private PacketEventsAPI<Plugin> api;
    private boolean closed;
    PacketEventsRuntime(JavaPlugin plugin) { this.plugin = plugin; }

    @Override public void load() {
        // Reject unsupported software before PE.init, whose own version guard can disable its host plugin.
        PEVersion server = PEVersion.fromString(Bukkit.getMinecraftVersion());
        if (server.isOlderThan(PEVersion.fromString("1.20.5"))
                || server.isNewerThan(PEVersion.fromString(ServerVersion.getLatest().getReleaseName()))) {
            throw new IllegalStateException("Private PacketEvents does not support server " + server);
        }
        var settings = new PacketEventsSettings().checkForUpdates(false).debug(false).reEncodeByDefault(false);
        api = SpigotPacketEventsBuilder.buildNoCache(plugin, settings);
        PacketEvents.setAPI(api); // Our relocated static singleton, NOT the external plugin's API.
        PacketEventsStartupLog.load(api, plugin.getName(), plugin.getLogger());
    }

    @Override public void initialize() {
        verifyCompatibility(plugin.getServer().getPluginManager());
        api.init();
        if (!api.isInitialized()) throw new IllegalStateException("Private PacketEvents initialization did not complete");
    }

    /** PE 2.13 would disable its HOST on these old versions. Fail this optional feature before calling init. */
    static void verifyCompatibility(PluginManager plugins) {
        minimumVersion(plugins, "ViaVersion", 4, 5);
        minimumVersion(plugins, "ProtocolLib", 5, 0);
    }

    private static void minimumVersion(PluginManager plugins, String name, int minimumMajor, int minimumMinor) {
        Plugin installed = plugins.getPlugin(name);
        if (installed == null) return;
        String version = installed.getDescription().getVersion();
        String[] parts = version.split("[.]", 3);
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            if (major < minimumMajor || major == minimumMajor && minor < minimumMinor) {
                throw new IllegalStateException("Private PacketEvents needs " + name + " >= " + minimumMajor + "." + minimumMinor);
            }
        } catch (NumberFormatException malformed) {
            throw new IllegalStateException("Cannot validate " + name + " version " + version, malformed);
        }
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        if (api == null) return;
        if (api.isInitialized()) api.terminate();
        else cleanupBeforeInitialization(api, AdventureConversionInjector::uninject, plugin.getLogger());
    }

    /** PE 2.13 terminate() is a no-op before init, including after a partially completed load. */
    static void cleanupBeforeInitialization(PacketEventsAPI<?> api, Runnable clearConversionCache, Logger logger) {
        Throwable failure = null;
        try {
            ChannelInjector injector = api.getInjector();
            if (shouldUninject(injector, logger)) injector.uninject();
        } catch (RuntimeException | LinkageError problem) { failure = problem; }
        try { api.getEventManager().unregisterAllListeners(); }
        catch (RuntimeException | LinkageError problem) { failure = accumulate(failure, problem); }
        try { clearConversionCache.run(); }
        catch (RuntimeException | LinkageError problem) { failure = accumulate(failure, problem); }
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof LinkageError linkage) throw linkage;
    }

    /** Library reflection only, no NMS: PE's -1 sentinel means inject() cannot yet have run.
     * isLoaded() is insufficient: inject() can partially fail before PE sets loaded=true.
     */
    static boolean shouldUninject(ChannelInjector injector, Logger logger) {
        if (!(injector instanceof SpigotChannelInjector spigot)) return true;
        if (!spigot.injectedConnectionChannels.isEmpty()) return true;
        try {
            var index = SpigotChannelInjector.class.getDeclaredField("connectionChannelsListIndex");
            index.setAccessible(true);
            return index.getInt(spigot) != -1;
        } catch (ReflectiveOperationException | RuntimeException incompatible) {
            // Unknown state must not silently abandon potentially injected resources.
            logger.log(Level.FINE, "Private PE injector state unavailable; attempting normal cleanup", incompatible);
            return true;
        }
    }

    private static Throwable accumulate(Throwable previous, Throwable problem) {
        if (previous == null) return problem;
        if (previous != problem) previous.addSuppressed(problem);
        return previous;
    }
}
