package com.almarel.orion.brush.presentation.gui.settings.widgets.grid;

import com.almarel.orion.brush.data.BrushState;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Leading controls occupy a contiguous prefix; other widgets retain preferred slots where possible. */
public class DynamicGridBuilder {
    private static final List<Integer> GRID_SLOTS = List.of(14, 15, 16, 23, 24, 25, 32, 33, 34);
    private final BrushState state;
    private final Map<Integer, Consumer<Integer>> exactPlacements = new LinkedHashMap<>();
    private final List<Consumer<Integer>> orphans = new ArrayList<>();
    private final List<Consumer<Integer>> leadingPlacements = new ArrayList<>();

    public DynamicGridBuilder(BrushState state) {
        this.state = state;
    }

    public <T> DynamicGridBuilder tryInject(int preferredSlot, Class<T> featureClass, BiConsumer<Integer, T> drawAction) {
        if (featureClass.isInstance(state)) {
            T castedState = featureClass.cast(state);
            tryInjectIf(preferredSlot, true, slot -> drawAction.accept(slot, castedState));
        }
        return this;
    }

    public DynamicGridBuilder tryInjectIf(int preferredSlot, boolean condition, Consumer<Integer> drawAction) {
        if (condition) {
            if (!exactPlacements.containsKey(preferredSlot)) exactPlacements.put(preferredSlot, drawAction);
            else orphans.add(drawAction);
        }
        return this;
    }

    /** First grid slots, in registration order, regardless of other providers' preferred slots. */
    public void injectLeading(Consumer<Integer> drawAction) {
        if (leadingPlacements.size() == GRID_SLOTS.size()) {
            throw new IllegalStateException("The settings grid supports at most " + GRID_SLOTS.size() + " leading controls");
        }
        leadingPlacements.add(drawAction);
    }

    /** Call after all providers have registered their controls. */
    public void commit() {
        List<Integer> available = new ArrayList<>(GRID_SLOTS);
        for (Consumer<Integer> leading : leadingPlacements) leading.accept(available.remove(0));

        List<Consumer<Integer>> displaced = new ArrayList<>();
        for (var entry : exactPlacements.entrySet()) {
            if (GRID_SLOTS.contains(entry.getKey()) && !available.contains(entry.getKey())) {
                displaced.add(entry.getValue());
            } else {
                entry.getValue().accept(entry.getKey());
                available.remove(entry.getKey());
            }
        }
        displaced.addAll(orphans);
        for (Consumer<Integer> orphan : displaced) {
            if (available.isEmpty()) break;
            orphan.accept(available.remove(0));
        }
    }
}
