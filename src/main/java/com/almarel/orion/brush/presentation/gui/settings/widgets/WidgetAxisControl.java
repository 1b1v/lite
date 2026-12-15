package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.brush.data.capabilities.AxisScalable;
import com.almarel.orion.brush.data.capabilities.AxisSizeable;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;

/**
 * Виджеты масштаба и размера по осям X, Y и Z.
 *
 * <p>Это отдельный блок меню — слева от сетки параметров, — и его <b>заголовки</b>
 * оранжевые ({@link WidgetControls#HEADER_ORANGE}); сетка параметров остаётся жёлтой.
 * Бар {@code ▍} при этом общий для всего меню — жёлтый: полоска не участвует в
 * разделении блоков, иначе колонка бара шла бы двумя разными гаммами.</p>
 */
public class WidgetAxisControl {

    // --- CALLBACKS ---
    public interface ScaleCallback {
        void onScale(String axis, double delta);
    }

    public interface SizeCallback {
        void onSize(String axis, double delta);
    }

    // =========================================
    // 1. SCALE AXIS (Дробный масштаб, шаг 0.1)
    // =========================================
    public static void drawScaleAxisWidget(OrionMenuHolder holder, AxisScalable state, ScaleCallback callback) {
        drawScale(holder, state.getScaleX(), state.getScaleY(), state.getScaleZ(), callback);
    }

    public static void drawScale(OrionMenuHolder holder, double sX, double sY, double sZ, ScaleCallback callback) {
        drawScaleBtn(holder, 9, "X", sX, callback);
        drawScaleBtn(holder, 18, "Y", sY, callback);
        drawScaleBtn(holder, 27, "Z", sZ, callback);
    }

    private static void drawScaleBtn(OrionMenuHolder holder, int slot, String axis, double currentVal, ScaleCallback callback) {
        WidgetControls.drawDoubleControl(holder, slot, Material.STRING, currentVal, 0.1, 100.0, 1.0, 0.1, 0.5,
                WidgetControls.HEADER_ORANGE, WidgetControls.HEADER_ORANGE_LIGHT,
                (valStr) -> GuiWidgetText.paramScaleAxis(axis, valStr),
                (newVal) -> callback.onScale(axis, newVal - currentVal)
        );
    }

    // =========================================
    // 2. SIZE AXIS (Абсолютный размер, шаг 1.0)
    // =========================================
    public static void drawSizeAxisWidget(OrionMenuHolder holder, AxisSizeable state, SizeCallback callback) {
        drawSizeBtn(holder, 9, "X", state.getSizeX(), callback);
        drawSizeBtn(holder, 18, "Y", state.getSizeY(), callback);
        drawSizeBtn(holder, 27, "Z", state.getSizeZ(), callback);
    }

    private static void drawSizeBtn(OrionMenuHolder holder, int slot, String axis, double currentVal, SizeCallback callback) {
        WidgetControls.drawDoubleControl(holder, slot, Material.STRING, currentVal, 1.0, 100.0, 1.0, 1.0, 5.0,
                WidgetControls.HEADER_ORANGE, WidgetControls.HEADER_ORANGE_LIGHT,
                (valStr) -> GuiWidgetText.paramSizeAxis(axis, valStr),
                (newVal) -> callback.onSize(axis, newVal - currentVal)
        );
    }
}