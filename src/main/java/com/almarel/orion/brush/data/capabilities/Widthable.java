package com.almarel.orion.brush.data.capabilities;

import com.sk89q.worldedit.math.Vector3;
import java.util.List;

/** Full width in blocks, not a FAWE brush radius. */
public interface Widthable {
    default double getDefaultWidth() { return 14; }
    double getWidth();
    void setWidth(double value);
    default boolean isAutoWidth() { return false; }
    default void resetWidth() { setWidth(getDefaultWidth()); }
    /** Read-only resolution for a main-thread build/GUI snapshot; never stores the result. */
    default double resolveWidth(List<Vector3> points) { return getWidth(); }
}
