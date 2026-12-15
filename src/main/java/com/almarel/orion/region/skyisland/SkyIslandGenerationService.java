package com.almarel.orion.region.skyisland;

import com.google.inject.Singleton;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.function.pattern.Pattern;
import com.sk89q.worldedit.internal.expression.Expression;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;

@Singleton
public class SkyIslandGenerationService {
    private static final String FORMULA_TEMPLATE = "y=y*1.75 rotate(y,z,pi) ;sqrt((x+0.1*cos(pi*y))^2+(z+0.1*sin(pi*y))^2)<=0.64*(y+1)^0.5*(y-1)^2-0.75*(1-y)^2*(1+y)^0.75*ridgedmulti(%d,x,0,z,2,1) > ((-y+1)*0.525)&&((-y+0.9)*0.5)";

    public int fillSkyIsland(Region region, Pattern pattern, EditSession session) throws WorldEditException {
        BlockVector3 min = region.getMinimumPoint();
        double originX = min.getX() + region.getWidth() / 2.0 - 0.5;
        double originY = min.getY() + region.getHeight() / 2.0 - 0.5;
        double originZ = min.getZ() + region.getLength() / 2.0 - 0.5;
        // The original //g formula is evaluated in normalized coordinates (//g 41
        // supplies a radius of 41). Scale the region into that same unit space.
        double radius = Math.max(region.getWidth(), Math.max(region.getHeight(), region.getLength())) / 2.0;
        if (radius <= 0.0) return 0;
        int seed = java.util.concurrent.ThreadLocalRandom.current().nextInt(1, 65);
        String formula = String.format(java.util.Locale.ROOT, FORMULA_TEMPLATE, seed);
        ThreadLocal<Expression> expressions = ThreadLocal.withInitial(() -> {
            try {
                return Expression.compile(formula, "x", "y", "z");
            } catch (Exception e) {
                throw new IllegalStateException("Invalid built-in sky-island formula", e);
            }
        });
        // Compile before scanning so a syntax/API issue fails the job instead of silently
        // treating every coordinate as outside the shape.
        expressions.get();
        int count = 0;
        for (BlockVector3 point : region) {
            double x = (point.getX() - originX) / radius;
            double y = (point.getY() - originY) / radius;
            double z = (point.getZ() - originZ) / radius;
            try {
                if (expressions.get().evaluate(x, y, z) > 0 && session.setBlock(point, pattern)) count++;
            } catch (Exception ignored) {
                // Invalid expression result at a coordinate is treated as outside the generated shape.
            }
        }
        return count;
    }
}
