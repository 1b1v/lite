package com.almarel.orion.visualization;

import com.almarel.orion.framework.loader.packet.ManagedPacketRuntime;
import com.almarel.orion.visualization.marker.PointMarkerBackend;
import com.almarel.orion.visualization.marker.UnavailableMarkerBackend;
import com.almarel.orion.visualization.packet.PacketMarkerBackend;
import com.google.inject.Inject;
import com.google.inject.Provider;
import org.bukkit.plugin.java.JavaPlugin;

/** Optional dependency boundary: the outer provider must load even when no PacketEvents classes exist. */
public class PointMarkerBackendProvider implements Provider<PointMarkerBackend> {
    private final JavaPlugin plugin;
    private final ManagedPacketRuntime runtime;
    @Inject public PointMarkerBackendProvider(JavaPlugin plugin, ManagedPacketRuntime runtime) {
        this.plugin = plugin; this.runtime = runtime;
    }

    @Override public PointMarkerBackend get() {
        if (!runtime.isReady()) return new UnavailableMarkerBackend();
        try { return PacketSupport.create(); }
        catch (RuntimeException | LinkageError failure) {
            plugin.getLogger().log(java.util.logging.Level.WARNING, "Point markers disabled: incompatible PacketEvents", failure);
            return new UnavailableMarkerBackend();
        }
    }

    /** Delay resolution of packet classes until the private runtime readiness has been checked. */
    private static final class PacketSupport {
        static PointMarkerBackend create() {
            var api = com.github.retrooper.packetevents.PacketEvents.getAPI();
            if (api == null || !api.isInitialized() || api.isTerminated()
                    || api.getVersion().compareTo(new com.github.retrooper.packetevents.util.PEVersion(2, 13, 0)) < 0
                    || api.getServerManager().getVersion().isOlderThan(
                            com.github.retrooper.packetevents.manager.server.ServerVersion.V_1_20_5)) {
                throw new IllegalStateException("PacketEvents 2.13.0+, initialized on Minecraft 1.20.5+, is required");
            }
            return new PacketMarkerBackend();
        }
    }
}
