package com.almarel.orion.brush.data.pattern;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/** Immutable ordered schema. The optional nativeFillKey is explicit, never inferred from order. */
public record PatternSchema(List<PatternSlotDefinition> slots, String nativeFillKey) {
    public static final String MAIN = "main";
    public static final PatternSchema SINGLE = new PatternSchema(List.of(
            new PatternSlotDefinition(MAIN, "Material", "stone", false)), MAIN);
    public static final PatternSchema OPTIONAL_SINGLE = new PatternSchema(List.of(
            new PatternSlotDefinition(MAIN, "Override", null, true)), MAIN);

    public PatternSchema {
        slots = List.copyOf(slots);
        if (slots.isEmpty()) throw new IllegalArgumentException("A pattern schema needs at least one slot");
        var keys = new HashSet<String>();
        for (var slot : slots) {
            if (!keys.add(slot.key())) throw new IllegalArgumentException("Duplicate pattern key: " + slot.key());
        }
        if (nativeFillKey != null && !keys.contains(nativeFillKey)) {
            throw new IllegalArgumentException("Unknown native fill key: " + nativeFillKey);
        }
    }

    public PatternSlotDefinition slot(String key) {
        Objects.requireNonNull(key, "key");
        return slots.stream().filter(slot -> slot.key().equals(key)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown pattern slot: " + key));
    }
}
