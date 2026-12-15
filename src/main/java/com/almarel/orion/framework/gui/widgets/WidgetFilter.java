package com.almarel.orion.framework.gui.widgets;

import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import org.bukkit.Material;

public class WidgetFilter {

    /**
     * Отрисовывает виджет фильтрации в виде таб-бара (3 предмета).
     *
     * @param holder     Контейнер меню, куда добавляется кнопка.
     * @param slots      Массив из 3 слотов (например: 3, 4, 5), где будет отрисован таб-бар.
     * @param isPersonal true, если текущий фильтр Personal, false — если Presets.
     * @param onClick    Действие при клике (переключение фильтра).
     */
    public static void draw(OrionMenuHolder holder, int[] slots, boolean isPersonal, Runnable onClick) {

        Material activeMaterial = isPersonal ? Material.BLACK_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE;

        // Тона повторяют фильтр в заголовке окон списков: My — cyan, Presets — жёлтый.
        String myTone = Palette.color(Palette.ACCENT_CYAN);
        String presetsTone = Palette.color(Palette.ACCENT_YELLOW);
        String activeText = Palette.bold(isPersonal ? myTone : presetsTone, isPersonal ? "My" : "Presets");
        String inactiveText = Palette.LORE_TEXT + (isPersonal ? "Presets" : "My");

        String bracket = Palette.LORE_META + "[ ";
        String title = activeText + " " + bracket + inactiveText + Palette.LORE_META + " ]";
        String lore = "  " + Palette.LORE_TEXT + "Switch to "
                + Palette.LORE_VAL + (isPersonal ? "server presets" : "your brushes");

        ItemBuilder builder = new ItemBuilder(activeMaterial)
                .name(title)
                .lore(
                        lore,
                        "",
                        "  " + Palette.hint("LMB", "Toggle")
                );

        for (int slot : slots) {
            holder.addButton(slot, new GuiMenuButton(builder.build(), e -> {
                if (e.isLeftClick()) {
                    onClick.run();
                }
            }));
        }
    }
}