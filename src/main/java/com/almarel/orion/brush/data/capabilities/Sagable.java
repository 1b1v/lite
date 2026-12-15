package com.almarel.orion.brush.data.capabilities;

/** Sag is a percentage; the path strategy defines whole-path versus per-support-span length. Positive bends down, negative bends up. */
public interface Sagable {
    double getSagPercent();
    void setSagPercent(double value);
    /** Numeric UI bound; consumers with a generated-work budget may allow any finite percentage. */
    default double getMaxSagPercent() { return 100; }
    default double getDefaultSagPercent() { return -10; }
}
