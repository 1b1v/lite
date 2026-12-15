package com.almarel.orion.visualization.marker;

import org.bukkit.entity.Player;
import java.util.Optional;

/** Main-thread transport boundary. No curve, WorldEdit, or packet classes leak into consumers. */
public interface PointMarkerBackend extends AutoCloseable {
    void start();
    boolean canRender(Player viewer, PointMarker marker);
    /** Empty if client readiness changed since canRender; retry on the next snapshot, not a transport failure. */
    Optional<Handle> tryCreate(Player viewer, PointMarker marker);
    @Override void close();

    interface Handle {
        boolean isValid();
        /** False if a client chunk vanished concurrently; caller removes this handle and retries next snapshot. */
        boolean update(PointMarker marker);
        void remove();
    }
}
