package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;

import java.util.List;

public class WidgetAnchor {

    public interface AnchorCallback {
        void onOffsetChange(int delta);
        void onModeSwitch();
    }

    public static void draw(OrionMenuHolder holder,
                            String modeDisplayName, boolean isActive, int currentOffset,
                            AnchorCallback callback) {
        // Хардкод слота 43 оставлен для обратной совместимости
        draw(holder, 43, modeDisplayName, isActive, currentOffset, callback);
    }

    private static void draw(OrionMenuHolder holder, int slot,
                             String modeDisplayName, boolean isActive, int currentOffset,
                             AnchorCallback callback) {

        Material icon = isActive ? Material.GOLD_INGOT : Material.IRON_INGOT;
        String offsetStr = (currentOffset > 0 ? "+" : "") + currentOffset;

        var builder = new ItemBuilder(icon)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(List.of(
                        GuiWidgetText.anchorName(modeDisplayName),
                        GuiWidgetText.CONTROLS_TOGGLE_MMB,
                        GuiWidgetText.anchorOffset(offsetStr),
                        GuiWidgetText.controlsLmbRmb("+1", "-1"))));

        if (isActive) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            ClickType click = event.getClick();
            if (click == ClickType.MIDDLE) {
                callback.onModeSwitch();
            } else if (click.isLeftClick() || click.isRightClick()) {
                int delta = 0;
                if (event.isShiftClick()) delta = event.isRightClick() ? -5 : 5;
                else delta = event.isRightClick() ? -1 : 1;

                callback.onOffsetChange(delta);
            }
        }));
    }
}
