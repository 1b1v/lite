package com.almarel.orion.brush.presentation.gui.settings.widgets.grid;

import com.almarel.orion.brush.data.capabilities.*;
import com.almarel.orion.brush.data.enums.BrushRotationMode;
import com.almarel.orion.brush.presentation.gui.settings.BrushSettingsText;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;

public class WidgetTransform {

    public static void drawGlobalScaleWidget(OrionMenuHolder holder, int slot, Scalable state, WidgetControls.DoubleCallback onChange) {
        WidgetControls.drawDoubleControl(holder, slot, Material.SLIME_BALL, state.getScale(), 0.1, 10.0, 1.0, 0.1, 0.5,
                GuiWidgetText::paramScale, onChange);
    }

    public static void drawWidthWidget(OrionMenuHolder holder, int slot, Widthable state, double resolvedWidth,
                                       WidgetControls.DoubleCallback callback, Runnable reset) {
        WidgetControls.drawDoubleControl(holder, slot, Material.OAK_SLAB, resolvedWidth, 1, 128, state.getDefaultWidth(),
                ignored -> GuiWidgetText.widthSetting(state.isAutoWidth(), resolvedWidth), callback, reset);
    }

    public static void drawDepthPercentWidget(OrionMenuHolder holder, int slot, DepthPercentable state, WidgetControls.DoubleCallback callback) {
        WidgetControls.drawDoubleControl(holder, slot, Material.IRON_SHOVEL, state.getDepthPercent(), 0.1, 12800, state.getDefaultDepthPercent(), 0.1, 5,
                value -> GuiWidgetText.paramDepth(value + "%"), callback);
    }

    public static void drawSagWidget(OrionMenuHolder holder, int slot, Sagable state, WidgetControls.DoubleCallback callback) {
        WidgetControls.drawDoubleControl(holder, slot, Material.STRING, state.getSagPercent(), -state.getMaxSagPercent(), state.getMaxSagPercent(), state.getDefaultSagPercent(),
                GuiWidgetText::paramSag, callback);
    }

    public static void drawStemLengthWidget(OrionMenuHolder holder, int slot, StemLengthable state, WidgetControls.IntCallback callback) {
        WidgetControls.drawIntControl(holder, slot, Material.VINE, state.getStemLength(), 0, 128, 10, 1, 5,
                GuiWidgetText::paramStemLength, callback);
    }

    public static void drawLianaCountWidget(OrionMenuHolder holder, int slot, LianaCountable state, WidgetControls.IntCallback callback) {
        WidgetControls.drawIntControl(holder, slot, Material.DARK_OAK_LEAVES, state.getLianaCount(), 1, 8, 2, 1, 1,
                GuiWidgetText::paramLianaCount, callback);
    }

    public static void drawSizeWidget(OrionMenuHolder holder, int slot, Sizeable state, double maxSize, WidgetControls.DoubleCallback onChange) {
        WidgetControls.drawDoubleControl(holder, slot, Material.MAGMA_CREAM, state.getSize(), 1.0, maxSize, 5.0,
                GuiWidgetText::paramSize, onChange);
    }

    public static void drawRangeWidget(OrionMenuHolder holder, int slot, Rangeable state, WidgetControls.IntCallback onChange) {
        WidgetControls.drawIntControl(holder, slot, Material.BOW, state.getRange(), -1, 10000, -1, 5, 15,
                (valStr) -> GuiWidgetText.paramRange(valStr.contains("-1") ? "MAX" : valStr), onChange);
    }

    public static void drawAngleToggleWidget(OrionMenuHolder holder, int slot, AngleModeable state, WidgetControls.ToggleCallback callback) {
        WidgetControls.drawToggle(holder, slot, Material.MOJANG_BANNER_PATTERN, state.isAngleMode(),
                GuiWidgetText::paramAngle, callback);
    }

    public static void drawRotationModeWidget(OrionMenuHolder holder, int slot, RotationModeable state, WidgetControls.ActionCallback callback) {
        BrushRotationMode currentMode = state.getRotationMode();
        boolean isActive = currentMode != null && currentMode != BrushRotationMode.OFF;

        // Режим — состояние, а не слово из перечисления: Random / Angle живут своим тоном.
        // Заголовок — жёлтый градиент, как у всех виджетов правого блока: перечисление режимов
        // (Random/Angle/…) приходит в заголовок и тоже читается как текст, а не как разметка.
        String modeStatus = BrushSettingsText.rotationModeStatus(currentMode, isActive);
        String title = GuiWidgetText.paramRotation(modeStatus);

        var rotBuilder = new ItemBuilder(Material.MOJANG_BANNER_PATTERN)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(title, BrushSettingsText.rotationModeLore()));

        if (isActive) rotBuilder.glow();

        holder.addButton(slot, new GuiMenuButton(rotBuilder.build(), callback::onAction));
    }
}