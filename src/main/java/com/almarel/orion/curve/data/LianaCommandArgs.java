package com.almarel.orion.curve.data;

import com.sk89q.worldedit.function.pattern.Pattern;

/** Immutable generation snapshot; Sag is always percent, never blocks. */
public record LianaCommandArgs(
        Pattern pattern,
        Pattern stemPattern,
        Pattern tipPattern,
        double sagPercent,
        int stemLength,
        int lianaCount
) {}