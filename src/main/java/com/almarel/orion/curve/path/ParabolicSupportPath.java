package com.almarel.orion.curve.path;

import com.almarel.orion.curve.data.CurvePoint;
import com.google.inject.Singleton;
import com.sk89q.worldedit.math.Vector3;
import java.util.ArrayList;
import java.util.List;

/** Independent parabolic spans, with analytic tangents and a <=0.5 block sample-distance bound. */
@Singleton
public final class ParabolicSupportPath implements SupportedCurvePath {
    @Override public List<CurvePoint> span(Vector3 start, Vector3 end, double depth, CurveGenerationBudget budget) {
        requireFinite(start); requireFinite(end);
        if (!Double.isFinite(depth)) throw new IllegalArgumentException("Span depth must be finite.");
        Vector3 delta = end.subtract(start);
        // |P'(t)| <= |B-A| + 4|depth|, so uniform t sampling with this bound cannot leave deep-curve gaps.
        double required = Math.ceil((delta.length() + 4 * Math.abs(depth)) * 2);
        if (!Double.isFinite(required) || required > CurveGenerationBudget.MAX_SAMPLES - 2) {
            throw new CurveBudgetExceededException();
        }
        int steps = Math.max(4, (int) required);
        if ((steps & 1) != 0) steps++; // Include exact t=0.5, not just an approximation of maximum depth.
        budget.reserveSamples((long) steps + 1);
        List<CurvePoint> result = new ArrayList<>(steps + 1);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vector3 position = i == 0 ? start : i == steps ? end
                    : start.add(delta.multiply(t)).add(0, -4 * depth * t * (1 - t), 0);
            requireFinite(position);
            Vector3 tangent = delta.add(0, -4 * depth * (1 - 2 * t), 0);
            double length = tangent.length();
            tangent = length > 1e-12 ? tangent.divide(length) : Vector3.ZERO;
            Vector3 perpendicular = Vector3.at(-tangent.getZ(), 0, tangent.getX());
            double horizontal = perpendicular.length();
            perpendicular = horizontal > 1e-12 ? perpendicular.divide(horizontal) : Vector3.ZERO;
            result.add(new CurvePoint(position, tangent, perpendicular));
        }
        return List.copyOf(result);
    }

    private static void requireFinite(Vector3 point) {
        if (!Double.isFinite(point.getX()) || !Double.isFinite(point.getY()) || !Double.isFinite(point.getZ())) {
            throw new IllegalArgumentException("Support coordinates must be finite.");
        }
    }
}
