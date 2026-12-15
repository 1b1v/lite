package com.almarel.orion.visualization.marker;

/** Partial perspective compensation, not constant screen size: distant points still look smaller. */
public final class MarkerDistanceScale {
    private MarkerDistanceScale() {}

    public static MarkerStyle apply(MarkerStyle base, double distance) {
        if (!Double.isFinite(distance) || distance < 0) throw new IllegalArgumentException("Invalid marker distance");
        // Keep the original near-point size. This is visual policy, independent of hit-test boxes.
        if (distance <= 40) return base;
        // Continuous at40, sublinear beyond it: scale/distance still decreases, even at the cutoff.
        double factor = Math.pow(Math.min(distance, PointMarkerRenderer.VIEW_DISTANCE) / 40, 0.9);
        // Fine buckets suppress tiny updates without coarse perspective reversals at whole-block steps.
        factor = Math.round(factor * 512) / 512.0;
        float scale = (float) Math.min(MarkerStyle.MAX_SCALE, base.scale() * factor);
        return scale == base.scale() ? base : new MarkerStyle(base.rgb(), scale);
    }
}
