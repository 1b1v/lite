package com.almarel.orion.brush.data.pattern;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persisted expression overrides only; schema/defaults live in code. Main-thread mutable.
 * Empty string represents an explicitly cleared optional slot (survives Gson's omission of nulls).
 */
public final class BrushPatterns {
    private Map<String, String> values = new LinkedHashMap<>();

    public String get(PatternSlotDefinition slot) {
        if (values == null) throw new IllegalStateException("Missing pattern values");
        return slot.normalize(values.containsKey(slot.key()) ? values.get(slot.key()) : slot.defaultExpression());
    }

    public void set(PatternSlotDefinition slot, String expression) {
        String normalized = slot.normalize(expression);
        values.put(slot.key(), normalized == null ? "" : normalized);
    }

    public void reset(PatternSlotDefinition slot) {
        values.remove(slot.key());
    }

    /** Validate after deserialization before any worker/GUI can consume the values. */
    public void validate(PatternSchema schema) {
        if (values == null) throw new IllegalStateException("Missing pattern values");
        for (var entry : values.entrySet()) {
            if (entry.getValue() == null) throw new IllegalArgumentException("Null pattern storage value: " + entry.getKey());
            schema.slot(entry.getKey()).normalize(entry.getValue());
        }
    }

    public void resetAll() { values = new LinkedHashMap<>(); }

    public BrushPatterns copy() {
        BrushPatterns copy = new BrushPatterns();
        copy.values.putAll(values);
        return copy;
    }
}
