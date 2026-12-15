package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.brush.data.capabilities.IgnoreListable;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import org.bukkit.Material;

public class WidgetFilterExtras {

    /**
     * Создает кнопку "Target Block Mask" для меню списка материалов.
     */
    public static GuiMenuButton createTargetBlockMaskButton(IgnoreListable state, Runnable reOpenEditor) {
        boolean active = state.isUseTargetBlock();

        ItemBuilder builder = new ItemBuilder(Material.TARGET)
                .name(Palette.bold(Palette.color(Palette.ACCENT_YELLOW), "Target Block Mask: ")
                        + Palette.state(active, active ? "ON" : "OFF"))
                .lore(" ",
                        "  " + Palette.LORE_TEXT + "If enabled, the brush will ignore",
                        "  " + Palette.LORE_TEXT + "the list and strictly replace",
                        "  " + Palette.LORE_TEXT + "ONLY the type of block you",
                        "  " + Palette.LORE_TEXT + "initially clicked on.",
                        " ",
                        "  " + Palette.LORE_VAL + "Click " + Palette.LORE_TEXT + "to toggle");

        if (active) builder.glow();

        return new GuiMenuButton(builder.build(), event -> {
            boolean nextState = !active;
            state.setUseTargetBlock(nextState);

            // [FIX] Форсируем Whitelist (Заменять ТОЛЬКО такие же блоки), если включили Target
            if (nextState) {
                state.setIgnoreWhitelist(true);
            }

            reOpenEditor.run(); // Перерисовываем меню
        });
    }

    /**
     * Создает кнопку переключения режима (WhiteList / BlackList) для меню списка материалов.
     */
    public static GuiMenuButton createWhitelistToggleButton(IgnoreListable state, Runnable reOpenEditor) {
        boolean isWhitelist = state.isIgnoreWhitelist();

        Material icon = isWhitelist ? Material.LIME_DYE : Material.GRAY_DYE;
        String modeName = Palette.state(isWhitelist,
                isWhitelist ? "Include List (Whitelist)" : "Exclude List (Blacklist)");

        ItemBuilder builder = new ItemBuilder(icon)
                .name(Palette.bold(Palette.color(Palette.ACCENT_YELLOW), "Mode: ") + modeName)
                .lore(" ",
                        "  " + Palette.LORE_TEXT + "Current behavior:",
                        Palette.state(isWhitelist, isWhitelist ? "  Matches ONLY blocks" : "  Ignores ALL blocks"),
                        Palette.state(isWhitelist, isWhitelist ? "  that are in this list." : "  that are in this list."),
                        " ",
                        "  " + Palette.LORE_VAL + "Click " + Palette.LORE_TEXT + "to toggle mode");

        if (isWhitelist) builder.glow();

        return new GuiMenuButton(builder.build(), event -> {
            state.setIgnoreWhitelist(!isWhitelist);
            reOpenEditor.run(); // Перерисовываем меню
        });
    }
}