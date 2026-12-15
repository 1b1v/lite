package com.almarel.orion.curve.width;

import com.sk89q.worldedit.math.Vector3;
import java.util.List;

/** Pure automatic full-width policy. Null means omitted; an explicit number is never inferred as auto. */
public final class CurveWidthPolicy {
    public static final double REFERENCE_LENGTH = 40;
    private static final double EXPONENT = Math.log(0.9) / Math.log(2);
    private CurveWidthPolicy() { }

    public static double resolve(Double requested, double referenceWidth, List<Vector3> points, boolean horizontal) {
        validate(referenceWidth);
        if (requested != null) { validate(requested); return requested; }
        double length = 0;
        Vector3 previous = null;
        for (var point : points) {
            if (!Double.isFinite(point.getX()) || !Double.isFinite(point.getY()) || !Double.isFinite(point.getZ())) {
                throw new IllegalArgumentException("Width path must contain finite coordinates.");
            }
            if (previous != null) length += horizontal
                    ? Math.hypot(point.getX() - previous.getX(), point.getZ() - previous.getZ()) : point.distance(previous);
            previous = point;
        }
        if (!Double.isFinite(length)) throw new IllegalArgumentException("Width path length must be finite.");
        // A preview with fewer than two nodes has no path yet; use the reference value without persisting it.
        return points.size() < 2 ? referenceWidth : forLength(referenceWidth, length);
    }

    public static double forLength(double referenceWidth, double length) {
        validate(referenceWidth);
        if (!Double.isFinite(length) || length < 0) throw new IllegalArgumentException("Invalid width path length.");
        if (length == 0) return 1;
        // f(40)=1, f(80)=1.20, f(160)=1.38; continuous diminishing growth with asymptote 3x.
        return Math.max(1, Math.min(128, referenceWidth * (3 - 2 * Math.pow(length / REFERENCE_LENGTH, EXPONENT))));
    }

    public static void validate(double width) {
        if (!Double.isFinite(width) || width < 1 || width > 128) throw new IllegalArgumentException("Width must be 1..128.");
    }
}
