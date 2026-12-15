package com.almarel.orion.brush.presentation.gui.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Conservative GUI editing boundary, not a parser for FAWE's expression language. */
public final class PatternMaterialList {
    private PatternMaterialList() { }

    public static boolean isEditable(String expression) {
        return expression == null || expression.isBlank()
                || expression.matches("[a-z0-9_]+(?::[a-z0-9_]+)?(,[a-z0-9_]+(?::[a-z0-9_]+)?)*");
    }

    public static List<String> elements(String expression) {
        if (!isEditable(expression)) throw new IllegalArgumentException("Complex pattern is not a material list");
        return expression == null || expression.isBlank() ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(expression.split(",")));
    }
}
