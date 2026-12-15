package com.almarel.orion.curve.path;

import com.almarel.orion.curve.data.CurvePoint;
import com.sk89q.worldedit.math.Vector3;
import java.util.List;

/** Technical path strategy, not a GUI capability. Inputs are exact world centers, never block corners. */
public interface SupportedCurvePath {
    /** Fixed endpoints; positive depth bends down. The midpoint's offset from the chord is exactly depth. */
    List<CurvePoint> span(Vector3 start, Vector3 end, double depth, CurveGenerationBudget budget);
}
