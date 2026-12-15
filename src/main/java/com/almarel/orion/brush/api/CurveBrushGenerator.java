package com.almarel.orion.brush.api;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.math.Vector3;
import java.util.List;

/**
 * Worker-stage extension point, not a GUI capability. Parameters must be a detached snapshot.
 * The caller owns scheduling, flush, history and close; implementations must not do those again.
 */
@FunctionalInterface
public interface CurveBrushGenerator<P> {
    int generate(EditSession session, List<Vector3> points, P parameters) throws Exception;
}
