package com.almarel.orion.brush.input;

import java.util.concurrent.TimeUnit;

/** Main-thread, leading-edge filter for one input stream. No player references, scheduler, or double-click action. */
public final class RepeatClickGuard {
    public static final long DEFAULT_QUIET_PERIOD_MILLIS = 200;
    private final long quietPeriodNanos;
    private boolean observed;
    private long lastObserved;

    public RepeatClickGuard() { this(DEFAULT_QUIET_PERIOD_MILLIS); }

    public RepeatClickGuard(long quietPeriodMillis) {
        if (quietPeriodMillis <= 0) throw new IllegalArgumentException("Quiet period must be positive");
        quietPeriodNanos = TimeUnit.MILLISECONDS.toNanos(quietPeriodMillis);
    }

    /** Supply monotonic System.nanoTime (or a deterministic clock in tests), not wall-clock milliseconds. */
    public boolean tryAccept(long nowNanos) {
        boolean accepted = !observed || nowNanos - lastObserved >= quietPeriodNanos;
        // Even a rejected repeat extends the quiet period: a held button must not periodically re-arm.
        observed = true;
        lastObserved = nowNanos;
        return accepted;
    }
}
