package com.almarel.orion.curve;

/** Expected rejection before the first world write, with an actionable, player-safe English reason. */
public final class CurvePreflightException extends IllegalArgumentException {
    public CurvePreflightException(String reason) { super(reason); }
}
