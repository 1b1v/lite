package com.almarel.orion.framework.gui.widgets;

import com.almarel.orion.framework.data.OrionPermissions;
import com.almarel.orion.framework.gui.data.enums.BrushTab;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.data.GuiLayout;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class WidgetTabPanel {

    public interface TabSwitcher {
        void switchTab(BrushTab tab);
    }

    // --- Main Implementation ---

    public static void draw(OrionMenuHolder holder, BrushTab currentTab, String brushTitle,
                            Player player, TabSwitcher switcher) {
        drawInternal(holder, currentTab, brushTitle, player, true, switcher);
    }

    private static void drawInternal(OrionMenuHolder holder, BrushTab currentTab, String brushTitle,
                                     Player player, boolean supportsConstruct, TabSwitcher switcher) {

        // 1. Отрисовка базовой вкладки настроек
        drawSettingsTab(holder, currentTab, brushTitle, switcher);

    }

    /** Имя любой вкладки: активная — красный градиент, неактивная — жирный зелёный. */
    static String tabName(boolean active, String text) {
        return active
                ? Palette.gradient(text, Palette.TAB_ACTIVE_START, Palette.TAB_ACTIVE_END)
                : Palette.gradient(text, Palette.HEADER_TEXT_GREEN, Palette.HEADER_TEXT_GREEN_LIGHT);
    }

    // --- Tab Renderers ---

    private static void drawSettingsTab(OrionMenuHolder holder, BrushTab currentTab,
                                        String brushTitle, TabSwitcher switcher) {
        boolean isSet = (currentTab == BrushTab.SETTINGS);

        var item = new ItemBuilder(isSet ? Material.BEETROOT_SOUP : Material.MUSHROOM_STEW)
                .name(tabName(isSet, brushTitle))
                .lore(GuiWidgetText.TAB_SETTINGS_LORE);

        if (isSet) item.glow();

        holder.addButton(GuiLayout.SLOT_TAB_SETTINGS, new GuiMenuButton(item.build(), e -> switcher.switchTab(BrushTab.SETTINGS)));
    }

}