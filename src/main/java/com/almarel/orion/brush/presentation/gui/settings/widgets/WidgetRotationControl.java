package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.List;

public class WidgetRotationControl {

    public interface RotationCallback {
        void onRotate(String action, int deltaAngle);
    }

    public static void draw(OrionMenuHolder holder, RotationCallback callback) {
        // КРЕСТ (Динамические оси X и Z относительно камеры)
        drawBtn(holder, 11, GuiWidgetText.ROTATION_UP, "PITCH", true, callback);
        drawBtn(holder, 29, GuiWidgetText.ROTATION_DOWN, "PITCH", false, callback);

        drawBtn(holder, 19, GuiWidgetText.ROTATION_LEAN_LEFT, "ROLL", true, callback);
        drawBtn(holder, 21, GuiWidgetText.ROTATION_LEAN_RIGHT, "ROLL", false, callback);

        // ДИАГОНАЛИ (Статичная ось Y - Вращение как юла)
        drawBtn(holder, 28, GuiWidgetText.ROTATION_TURN_LEFT, "YAW", false, callback);
        drawBtn(holder, 12, GuiWidgetText.ROTATION_TURN_RIGHT, "YAW", true, callback);
    }

    private static void drawBtn(OrionMenuHolder holder, int slot,
                                String name, String action, boolean invertDir,
                                RotationCallback callback) {

        var builder = new ItemBuilder(Material.PHANTOM_MEMBRANE)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(List.of(
                        name,
                        GuiWidgetText.controlsLmbRmb("15°", "15°"),
                        GuiWidgetText.controlsShift("45°", "45°"),
                        // Подсказка про сброс на колесико
                        GuiWidgetText.controlsMmb(GuiWidgetText.ACTION_RESET))));

        holder.addButton(slot, new GuiMenuButton(builder.build(), e -> {
            ClickType click = e.getClick();

            // [NEW] Обработка клика на колесико (Сброс матрицы)
            if (click == ClickType.MIDDLE || click.isCreativeAction()) {
                callback.onRotate("RESET", 0);
                return; // Прерываем выполнение
            }

            // Стандартное вращение на ЛКМ/ПКМ
            if (click.isLeftClick() || click.isRightClick()) {
                int delta = calculateDelta(e);
                if (invertDir) delta = -delta;
                callback.onRotate(action, delta);
            }
        }));
    }

    private static int calculateDelta(InventoryClickEvent event) {
        if (event.isRightClick()) return event.isShiftClick() ? 45 : 15;
        if (event.isLeftClick()) return event.isShiftClick() ? -45 : -15;
        return 0;
    }
}
