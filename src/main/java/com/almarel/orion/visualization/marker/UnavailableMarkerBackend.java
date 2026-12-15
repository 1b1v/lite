package com.almarel.orion.visualization.marker;

import org.bukkit.entity.Player;
import java.util.Optional;

/** Explicit feature-off state: editing works when the optional private packet runtime is unavailable; no native fallback. */
public final class UnavailableMarkerBackend implements PointMarkerBackend {
    @Override public void start() { }
    @Override public boolean canRender(Player viewer, PointMarker marker) { return false; }
    @Override public Optional<Handle> tryCreate(Player viewer, PointMarker marker) { return Optional.empty(); }
    @Override public void close() { }
}
