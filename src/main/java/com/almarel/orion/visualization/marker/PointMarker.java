package com.almarel.orion.visualization.marker;

import java.util.Objects;

/** Immutable world-space point; ID is stable within one viewer/channel, independent of position. */
public record PointMarker(String id, double x, double y, double z, MarkerStyle style) {
    public PointMarker {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(style, "style");
        if (id.isBlank()) throw new IllegalArgumentException("Empty marker ID");
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || Math.abs(x) > 30_000_000 || Math.abs(z) > 30_000_000 || Math.abs(y) > 20_000_000) {
            throw new IllegalArgumentException("Invalid marker coordinates");
        }
    }
    public int chunkX() { return (int) Math.floor(x) >> 4; }
    public int chunkZ() { return (int) Math.floor(z) >> 4; }
}
