package com.almarel.orion.curve;

import com.sk89q.worldedit.math.Vector3;
import java.util.List;

/** Unit conversion only: percent of the raw 3D polyline, never of the already bent curve. */
public final class RelativeSag {
    public static final double MAX_PERCENT = 100;
    private RelativeSag() { }

    public static void validateFinitePercent(double percent) {
        if (!Double.isFinite(percent)) throw new IllegalArgumentException("Sag percentage must be finite.");
    }

    public static double parseFinitePercent(String input) {
        double value = Double.parseDouble(withoutSuffix(input));
        validateFinitePercent(value);
        return value;
    }

    public static void validatePercent(double percent) {
        if (!Double.isFinite(percent) || Math.abs(percent) > MAX_PERCENT) {
            throw new IllegalArgumentException("Sag must be a finite percentage between -100% and 100%.");
        }
    }

    /** A bare number is also a percentage; a trailing % is optional, not a second unit mode. */
    public static double parsePercent(String input) {
        double value = Double.parseDouble(withoutSuffix(input));
        validatePercent(value);
        return value;
    }

    /** Classifies a numeric first brush argument, including non-finite values that validation must reject. */
    public static boolean isNumericInput(String input) {
        try { Double.parseDouble(withoutSuffix(input)); return true; }
        catch (NumberFormatException e) { return false; }
    }

    private static String withoutSuffix(String input) {
        String value = input.trim();
        return value.endsWith("%") ? value.substring(0, value.length() - 1) : value;
    }

    /** Returns the signed absolute parameter expected by existing renderers; does not mutate the points. */
    public static double toBlocks(double percent, List<Vector3> points) {
        validatePercent(percent);
        double length = 0;
        for (int i = 0; i < points.size(); i++) {
            Vector3 point = points.get(i);
            if (!Double.isFinite(point.getX()) || !Double.isFinite(point.getY()) || !Double.isFinite(point.getZ())) {
                throw new IllegalArgumentException("Sag path must contain finite coordinates.");
            }
            if (i > 0) length += point.distance(points.get(i - 1));
        }
        if (!Double.isFinite(length)) throw new IllegalArgumentException("Sag path length must be finite.");
        return percent / 100 * length;
    }
}
