package com.almarel.orion.brush.data.pattern;

import java.util.Objects;

/** Immutable code-defined slot metadata. No inventory positions, colors or player values. */
public record PatternSlotDefinition(String key, String role, String defaultExpression, boolean optional) {
    public PatternSlotDefinition {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(role, "role");
        if (!key.matches("[a-z][a-z0-9_-]*") || role.isBlank()) {
            throw new IllegalArgumentException("Invalid pattern slot: " + key);
        }
        defaultExpression = normalize(defaultExpression, optional, key);
    }

    public String normalize(String expression) {
        return normalize(expression, optional, key);
    }

    private static String normalize(String expression, boolean optional, String key) {
        if (expression == null || expression.isBlank()) {
            if (!optional) throw new IllegalArgumentException("Pattern slot '" + key + "' is required");
            return null;
        }
        return expression.strip();
    }
}
