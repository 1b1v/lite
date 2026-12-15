package com.almarel.orion.brush.data.capabilities;

import com.almarel.orion.brush.data.pattern.BrushPatterns;
import com.almarel.orion.brush.data.pattern.PatternSchema;

/** Named pattern slots. A GUI number is presentation, not a generator's slot identity. */
public interface Patternable {
    BrushPatterns getPatterns();

    default PatternSchema getPatternSchema() { return PatternSchema.SINGLE; }

    default String getPattern(String key) {
        return getPatterns().get(getPatternSchema().slot(key));
    }

    default void setPattern(String key, String expression) {
        getPatterns().set(getPatternSchema().slot(key), expression);
    }

    default void resetPattern(String key) {
        getPatterns().reset(getPatternSchema().slot(key));
    }
}
