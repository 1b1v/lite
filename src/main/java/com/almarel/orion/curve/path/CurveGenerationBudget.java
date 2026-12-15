package com.almarel.orion.curve.path;

/** One instance per build; all arcs and decorative branches share this budget before any writes. */
public final class CurveGenerationBudget {
    public static final long MAX_SAMPLES = 250_000;
    public static final long MAX_STEM_VISITS = 8_000_000;
    private long samples;

    public void reserveSamples(long count) {
        if (count < 0 || count > MAX_SAMPLES - samples) throw new CurveBudgetExceededException();
        samples += count;
    }

    public void checkStemWork(int maxStemLength) {
        if (maxStemLength < 0 || samples > MAX_STEM_VISITS / ((long) maxStemLength + 1)) {
            throw new CurveBudgetExceededException();
        }
    }
}
