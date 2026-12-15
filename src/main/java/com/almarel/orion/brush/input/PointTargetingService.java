package com.almarel.orion.brush.input;

import com.almarel.orion.math.RayBoxIntersection;
import com.google.inject.Singleton;
import com.sk89q.worldedit.math.BlockVector3;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import java.util.List;

/** World-facing adapter for shared ray geometry. Call on the main thread. */
@Singleton
public class PointTargetingService {
    private static final double NEAR_SIDE = 3;
    private static final double FAR_SIDE = 5;
    private static final double FAR_DISTANCE = 40;

    /** Pure per-point sizing policy. Uses eye-to-center distance, not ray entry or distance to another point. */
    static double sideForDistanceSquared(double distanceSquared) {
        return distanceSquared < FAR_DISTANCE * FAR_DISTANCE ? NEAR_SIDE : FAR_SIDE;
    }

    /** Every point has a box; nearest visible entry wins, ties retain list order. */
    public int findPoint(Player player, List<BlockVector3> points, double range) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        double visibleRange = range;
        var obstruction = player.rayTraceBlocks(range, FluidCollisionMode.NEVER);
        if (obstruction != null) visibleRange = Math.min(range, obstruction.getHitPosition().distance(eye.toVector()) + 1e-6);
        int selected = -1;
        double nearest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < points.size(); i++) {
            BlockVector3 point = points.get(i);
            double cx = point.x() + 0.5, cy = point.y() + 0.5, cz = point.z() + 0.5;
            double dx = cx - eye.getX(), dy = cy - eye.getY(), dz = cz - eye.getZ();
            double side = sideForDistanceSquared(dx * dx + dy * dy + dz * dz);
            double distance = RayBoxIntersection.distance(eye.getX(), eye.getY(), eye.getZ(),
                    direction.getX(), direction.getY(), direction.getZ(),
                    cx, cy, cz, side / 2, visibleRange);
            if (distance < nearest) { nearest = distance; selected = i; }
        }
        return selected;
    }
}
