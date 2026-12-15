package com.almarel.orion.curve.path;

/** Predictable preflight rejection, not a renderer failure. */
public final class CurveBudgetExceededException extends IllegalArgumentException {
    public CurveBudgetExceededException() { super("Curve exceeds the generation budget; reduce Sag, stem length or path length."); }
}
