package com.almarel.orion.framework.gui.widgets;

import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.List;
import java.util.function.Consumer;

/**
 * Кнопка «назад» для вложенных меню. Текст — {@link GuiWidgetText#ACTION_BACK}
 * (ADR-0028: конфиг в виджет больше не передаётся).
 *
 * <p>Лора идёт с жёлтым баром {@code ▍}: раньше виджет клал строки напрямую, и кнопка
 * «назад» была единственной кнопкой меню без полоски (issue #37, замечание 1.1).</p>
 */
public class WidgetNavigation {

    public static void drawBackButton(OrionMenuHolder holder, int slot, List<String> lore,
                                      Consumer<InventoryClickEvent> action) {
        var builder = new ItemBuilder(Material.BARRIER)
                .name(GuiWidgetText.ACTION_BACK);

        if (lore != null && !lore.isEmpty()) {
            builder.lore(Palette.paintBarBody(lore, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT));
        }

        holder.addButton(slot, new GuiMenuButton(builder.build(), action));
    }
}
