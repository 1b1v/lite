package com.almarel.orion.visualization.packet;

import com.almarel.orion.visualization.marker.MarkerStyle;
import com.almarel.orion.visualization.marker.PointMarkerRenderer;
import com.github.retrooper.packetevents.util.Vector3f;
import io.github.twme.virtualentities.metadata.EntityMetadataFlags;
import io.github.twme.virtualentities.metadata.GeneratedEntityMetadataKeys;
import io.github.twme.virtualentities.metadata.VirtualMetadata;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

/** One camera-facing, full-bright glyph; named versioned keys, never hard-coded metadata indices. */
final class TextPointMetadata {
    private TextPointMetadata() { }

    static void configure(VirtualMetadata metadata, MarkerStyle style) {
        metadata.set(GeneratedEntityMetadataKeys.TextDisplay.BACKGROUND_COLOR, 0)
                .set(GeneratedEntityMetadataKeys.TextDisplay.TEXT_OPACITY, (byte) -1)
                .setFlag(EntityMetadataFlags.TextDisplay.SHADOW, true)
                // Control points are centered INSIDE clicked blocks; depth-tested text is hidden by that block.
                .setFlag(EntityMetadataFlags.TextDisplay.SEE_THROUGH, true)
                .set(GeneratedEntityMetadataKeys.Display.BILLBOARD_RENDER_CONSTRAINTS, (byte) 3)
                .set(GeneratedEntityMetadataKeys.Display.BRIGHTNESS_OVERRIDE, (15 << 4) | (15 << 20))
                // Display view_range is a multiplier of the client's base 64-block display range.
                .set(GeneratedEntityMetadataKeys.Display.VIEW_RANGE, (float) (PointMarkerRenderer.VIEW_DISTANCE / 64));
        style(metadata, style);
        // Spawn at the final scale immediately; only subsequent changes interpolate.
        metadata.set(GeneratedEntityMetadataKeys.Display.TRANSFORMATION_INTERPOLATION_DURATION, 0);
    }

    static void style(VirtualMetadata metadata, MarkerStyle style) {
        // Expand the client-side culling box with the glyph, including on selection/style changes.
        float bounds = Math.max(1f, style.scale() * 0.5f);
        metadata.set(GeneratedEntityMetadataKeys.Display.TRANSFORMATION_INTERPOLATION_DURATION, 4)
                .set(GeneratedEntityMetadataKeys.Display.TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS, 0)
                .set(GeneratedEntityMetadataKeys.Display.WIDTH, bounds)
                .set(GeneratedEntityMetadataKeys.Display.HEIGHT, bounds)
                .set(GeneratedEntityMetadataKeys.TextDisplay.TEXT,
                        Component.text("\u25CF", TextColor.color(style.rgb())).font(Key.key("minecraft", "default")))
                .set(GeneratedEntityMetadataKeys.Display.SCALE, new Vector3f(style.scale(), style.scale(), style.scale()))
                .set(GeneratedEntityMetadataKeys.Display.TRANSLATION, new Vector3f(0, -0.125f * style.scale(), 0));
    }
}
