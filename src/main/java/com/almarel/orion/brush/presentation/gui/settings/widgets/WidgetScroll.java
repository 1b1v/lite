package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.brush.data.enums.ScrollAction;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;

import java.util.Set;

/**
 * Виджеты режима прокрутки мыши. Текст — {@link GuiWidgetText} (ADR-0028),
 * конфиг в сигнатуры не передаётся.
 */
public class WidgetScroll {

    public interface ToggleCallback {
        void onToggle();
    }

    public interface ActionCallback {
        void onActionToggle(ScrollAction action);
    }

    public static void drawToggle(OrionMenuHolder holder, int slot, boolean isEnabled, ToggleCallback callback) {
        String st = Palette.state(isEnabled, isEnabled ? GuiWidgetText.VALUE_ON : GuiWidgetText.VALUE_OFF);

        var heart = new ItemBuilder(Material.HEART_OF_THE_SEA)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(GuiWidgetText.scrollMainName(st),
                        GuiWidgetText.SCROLL_MAIN_LORE));

        if (isEnabled) heart.glow();

        holder.addButton(slot, new GuiMenuButton(heart.build(), e -> callback.onToggle()));
    }

    public static void drawCheckbox(OrionMenuHolder holder, int slot, String name, ScrollAction action,
                                    Set<ScrollAction> activeSet, ActionCallback callback) {
        boolean isActive = activeSet.contains(action);
        Material icon = isActive ? Material.RED_DYE : Material.WHITE_DYE;

        String status = Palette.state(isActive, isActive ? GuiWidgetText.VALUE_ON : GuiWidgetText.VALUE_OFF);

        var builder = new ItemBuilder(icon)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(GuiWidgetText.scrollCheckbox(name, status),
                        GuiWidgetText.SCROLL_CHECKBOX_LORE));

        if (isActive) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), e -> callback.onActionToggle(action)));
    }
}
