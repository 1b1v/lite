package com.almarel.orion.visualization.marker;

/** Transport-independent text marker appearance. Scale is a glyph multiplier, not a block diameter. */
public record MarkerStyle(int rgb, float scale) {
    public static final float MAX_SCALE = 96;
    public static final MarkerStyle CYAN = new MarkerStyle(0x16D9FF, 12.0f);
    public static final MarkerStyle RED = new MarkerStyle(0xFF355E, 14.0f);

    public MarkerStyle {
        if ((rgb & 0xFF000000) != 0) throw new IllegalArgumentException("Expected 24-bit RGB");
        if (!Float.isFinite(scale) || scale < 0.25f || scale > MAX_SCALE) throw new IllegalArgumentException("Scale must be 0.25..96");
    }
}
