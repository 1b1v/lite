package com.almarel.orion.brush.curve;

import com.sk89q.worldedit.math.BlockVector3;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Main-thread-only, unsaved click state. Never placed in a brush DTO or preset. */
public final class CurveDraft {
    public static final int MAX_POINTS = 64;
    public static final double MAX_LENGTH = 2048;
    private final UUID world;
    private final List<BlockVector3> points = new ArrayList<>();
    private boolean building;
    private int selectedIndex = -1;

    public CurveDraft(UUID world) { this.world = world; }
    public UUID world() { return world; }
    public List<BlockVector3> points() { return List.copyOf(points); }
    /** Zero-based runtime selection, or -1. Point order never changes when moving. */
    public int selectedIndex() { return selectedIndex; }
    public boolean isBuilding() { return building; }
    public void setBuilding(boolean building) { this.building = building; }
    public void clear() {
        if (!building) { points.clear(); selectedIndex = -1; }
    }

    public boolean select(int index) {
        if (building || index < 0 || index >= points.size()) return false;
        selectedIndex = index;
        return true;
    }

    public void clearSelection() { if (!building) selectedIndex = -1; }

    /** Validate the whole replacement path before committing; failure preserves points and selection. */
    public boolean moveSelected(BlockVector3 point) {
        if (building || selectedIndex < 0) return false;
        int occupied = points.indexOf(point);
        if (occupied >= 0 && occupied != selectedIndex) return false;
        var candidate = new ArrayList<>(points);
        candidate.set(selectedIndex, point.toImmutable());
        if (length(candidate) > MAX_LENGTH) return false;
        points.set(selectedIndex, point.toImmutable());
        return true;
    }

    public boolean add(BlockVector3 point) {
        if (building || points.size() >= MAX_POINTS || points.contains(point)) return false;
        var candidate = new ArrayList<>(points);
        candidate.add(point.toImmutable());
        if (length(candidate) > MAX_LENGTH) return false;
        points.add(point.toImmutable());
        selectedIndex = -1;
        return true;
    }

    private static double length(List<BlockVector3> path) {
        double length = 0;
        for (int i = 1; i < path.size(); i++) {
            length += path.get(i).toVector3().distance(path.get(i - 1).toVector3());
        }
        return length;
    }
}
