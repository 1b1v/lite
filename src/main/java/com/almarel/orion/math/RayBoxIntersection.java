package com.almarel.orion.math;

/** Pure ray/AABB geometry shared by point editors. Distances are in blocks. */
public final class RayBoxIntersection {
    private RayBoxIntersection() {}

    /** Returns entry distance, or positive infinity on a miss. Direction need not be normalized. */
    public static double distance(double ox, double oy, double oz, double dx, double dy, double dz,
                                  double cx, double cy, double cz, double halfExtent, double maxDistance) {
        double[] origin = {ox, oy, oz};
        double[] direction = {dx, dy, dz};
        double[] center = {cx, cy, cz};
        if (!Double.isFinite(halfExtent) || halfExtent <= 0
                || !Double.isFinite(maxDistance) || maxDistance < 0) return Double.POSITIVE_INFINITY;
        for (int i = 0; i < 3; i++) {
            if (!Double.isFinite(origin[i]) || !Double.isFinite(direction[i])
                    || !Double.isFinite(center[i])) return Double.POSITIVE_INFINITY;
        }
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(length) || length < 1e-12) return Double.POSITIVE_INFINITY;
        double entry = 0;
        double exit = maxDistance;
        for (int i = 0; i < 3; i++) {
            double d = direction[i] / length;
            double min = center[i] - halfExtent;
            double max = center[i] + halfExtent;
            if (Math.abs(d) < 1e-12) {
                if (origin[i] < min || origin[i] > max) return Double.POSITIVE_INFINITY;
            } else {
                double a = (min - origin[i]) / d;
                double b = (max - origin[i]) / d;
                entry = Math.max(entry, Math.min(a, b));
                exit = Math.min(exit, Math.max(a, b));
                if (entry > exit) return Double.POSITIVE_INFINITY;
            }
        }
        return entry;
    }
}
