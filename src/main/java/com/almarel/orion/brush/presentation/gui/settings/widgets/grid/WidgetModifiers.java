package com.almarel.orion.brush.presentation.gui.settings.widgets.grid;

import com.almarel.orion.brush.data.capabilities.*;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;

import java.util.List;

public class WidgetModifiers {

    public static void drawHollowWidget(OrionMenuHolder holder, int slot, Hollowable state, WidgetControls.ToggleCallback callback) {
        WidgetControls.drawToggle(holder, slot, Material.BUCKET, state.isHollow(),
                GuiWidgetText::paramHollow, callback);
    }

    public static void drawGravityWidget(OrionMenuHolder holder, int slot, Gravityable state, WidgetControls.ToggleCallback callback) {
        WidgetControls.drawToggle(holder, slot, Material.ANVIL, state.hasGravity(),
                GuiWidgetText::paramGravity, callback);
    }

    public static void drawSeedWidget(OrionMenuHolder holder, int slot, Seedable state, WidgetControls.ToggleCallback callback) {
        WidgetControls.drawToggle(holder, slot, Material.ENDER_EYE, state.isRandomSeed(),
                GuiWidgetText::paramSeed, callback);
    }

    public static void drawSmearWidget(OrionMenuHolder holder, int slot, Smearable state, WidgetControls.IntCallback callback) {
        int depth = state.getSmearDepth();
        String status = (depth > 0)
                ? Palette.color(Palette.STATE_ON) + depth + " down"
                : Palette.color(Palette.STATE_OFF) + "Off";
        var builder = new ItemBuilder(Material.FEATHER)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(List.of(
                        GuiWidgetText.paramSmear(status),
                        GuiWidgetText.controlsLmbRmb("+1", "-1"),
                        GuiWidgetText.controlsShift("+5", "-5"))));

        if (depth > 0) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            int delta = event.isShiftClick() ? (event.isRightClick() ? -5 : 5) : (event.isRightClick() ? -1 : 1);
            callback.onChange(Math.max(0, Math.min(depth + delta, 256)));
        }));
    }

    public static void drawSmoothWidget(OrionMenuHolder holder, int slot, Smoothable state, WidgetControls.IntCallback callback) {
        int smoothVal = state.getSmoothIterations();
        String smoothStatus = (smoothVal > 0)
                ? Palette.color(Palette.STATE_ON) + smoothVal + "x"
                : Palette.color(Palette.STATE_OFF) + "Off";
        var smoothBuilder = new ItemBuilder(Material.SNOWBALL)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(List.of(
                        GuiWidgetText.paramSmooth(smoothStatus),
                        GuiWidgetText.controlsLmbRmb("+1", "-1"),
                        GuiWidgetText.controlsShift("+5", "-5"))));
        if (smoothVal > 0) smoothBuilder.glow();

        holder.addButton(slot, new GuiMenuButton(smoothBuilder.build(), event -> {
            int delta = event.isShiftClick() ? (event.isRightClick() ? -5 : 5) : (event.isRightClick() ? -1 : 1);
            int newVal = Math.max(0, smoothVal + delta);
            callback.onChange(newVal);
        }));
    }
}
