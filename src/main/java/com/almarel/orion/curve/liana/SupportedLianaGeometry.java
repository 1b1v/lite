package com.almarel.orion.curve.liana;

import com.almarel.orion.curve.data.CurvePoint;
import com.almarel.orion.curve.data.LianaCommandArgs;
import com.almarel.orion.curve.path.CurveGenerationBudget;
import com.almarel.orion.curve.path.CurveBudgetExceededException;
import com.almarel.orion.curve.path.SupportedCurvePath;
import com.google.inject.Inject;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.math.Vector3;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/** Shared command/brush support semantics; all paths are preflighted before renderer writes. */
public final class SupportedLianaGeometry {
    private final SupportedCurvePath paths;
    private final LianaRenderer renderer;

    @Inject public SupportedLianaGeometry(SupportedCurvePath paths, LianaRenderer renderer) {
        this.paths = paths; this.renderer = renderer;
    }

    public int generate(EditSession session, List<Vector3> supports, LianaCommandArgs args) {
        var generated = calculatePaths(supports, args, ThreadLocalRandom.current());
        return renderer.renderPaths(session, generated, args.pattern(), args.stemPattern(), args.tipPattern(), args.stemLength());
    }

    List<List<CurvePoint>> calculatePaths(List<Vector3> supports, LianaCommandArgs args, RandomGenerator random) {
        if (supports.size() < 2 || supports.size() > 64 || !Double.isFinite(args.sagPercent())
                || args.stemLength() < 0 || args.stemLength() > 128 || args.lianaCount() < 1 || args.lianaCount() > 8) {
            throw new IllegalArgumentException("Invalid supported-liana parameters.");
        }
        // Center exactly once. Decorative attachments below are already world coordinates, never round-trip through blocks.
        var centers = supports.stream().map(p -> p.add(0.5, 0.5, 0.5)).toList();
        var budget = new CurveGenerationBudget();
        List<List<CurvePoint>> result = new ArrayList<>();
        if (args.lianaCount() == 3) {
            List<CurvePoint> main = new ArrayList<>();
            List<List<CurvePoint>> branches = new ArrayList<>();
            for (int i = 1; i < centers.size(); i++) {
                Vector3 a = centers.get(i - 1), b = centers.get(i);
                double depth = depth(a, b, args.sagPercent());
                var span = paths.span(a, b, depth, budget);
                append(main, span);
                // Independent decoration per support span: no secondary branch bypasses an intermediate support.
                int last = span.size() - 1;
                double start = 0.05 + random.nextDouble(0.05);
                double end = 0.90 + random.nextDouble(0.05);
                int from = (int) (last * start);
                int to = Math.min(last, Math.max(from + 2, (int) (last * end)));
                int split = Math.min(to - 1, Math.max(from + 1, (int) (from + (to - from) * 2.0 / 3)));
                branches.add(paths.span(span.get(from).position(), span.get(split).position(),
                        depth * (0.50 + random.nextDouble(0.10)), budget));
                branches.add(paths.span(span.get(split).position(), span.get(to).position(),
                        depth * (0.25 + random.nextDouble(0.10)), budget));
            }
            result.add(List.copyOf(main));
            result.addAll(branches);
        } else {
            for (int arc = 0; arc < args.lianaCount(); arc++) {
                List<CurvePoint> path = new ArrayList<>();
                for (int i = 1; i < centers.size(); i++) {
                    Vector3 a = centers.get(i - 1), b = centers.get(i);
                    append(path, paths.span(a, b, depth(a, b, args.sagPercent() / (1 + arc)), budget));
                }
                result.add(List.copyOf(path));
            }
        }
        budget.checkStemWork(args.stemLength());
        return List.copyOf(result);
    }

    private static double depth(Vector3 a, Vector3 b, double percent) {
        double depth = percent / 100 * a.distance(b);
        if (!Double.isFinite(depth)) throw new CurveBudgetExceededException();
        return depth;
    }

    private static void append(List<CurvePoint> target, List<CurvePoint> span) {
        target.addAll(target.isEmpty() ? span : span.subList(1, span.size()));
    }
}
