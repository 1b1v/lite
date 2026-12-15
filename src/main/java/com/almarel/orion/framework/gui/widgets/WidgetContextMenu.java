// TYPE B: FULL FILE
package com.almarel.orion.framework.gui.widgets;

import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;

/**
 * Универсальный виджет контекстного меню (5-я строка).
 * Используется для специальных действий над выбранным элементом (Экспорт, Форк / Публикация).
 *
 * <p>Лора собирается «сырым» списком и красится {@link Palette#paintBar} — пустое имя,
 * заголовок первой строкой, бар {@code ▍} и подсказки ниже. Раньше строки клались напрямую
 * с ручными отступами ({@code "  "}), и у воронки Publish/Fork не было ни полоски, ни
 * градиента (issue #37, замечание 2). Заголовок идёт лёгким градиентом акцента к его
 * светлому дублю, как заголовки остальных карточек.</p>
 */
public class WidgetContextMenu {

    /** Пустое имя предмета: заголовок живёт первой строкой лоры (ADR-0028). */
    private static final String ITEM_NAME = " ";

    public static void draw(OrionMenuHolder holder,
                            boolean isGlobal, boolean isAdmin,
                            Runnable onPublishFork, Runnable onExport) {

        // [1] Экспорт (Слот 38) - Рисуется только если передан коллбек
        if (onExport != null) {
            // Arrays.asList, а не List.of: null — это строка-разделитель для paintBar.
            List<String> content = Arrays.asList(
                    Palette.gradient("Export", Palette.ACCENT_CYAN, Palette.ACCENT_CYAN_LIGHT),
                    Palette.LORE_TEXT + "Get JSON code",
                    null,
                    Palette.hint("LMB", "Copy to chat"));

            holder.addButton(38, new GuiMenuButton(new ItemBuilder(Material.WRITTEN_BOOK)
                    .name(ITEM_NAME)
                    .lore(Palette.paintBar(content, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT))
                    .glow().build(), e -> {
                if (e.isLeftClick()) onExport.run();
            }));
        }

        // [2] Форк / Публикация (Слот 40)
        if (isGlobal || isAdmin) {
            Material pIcon = isGlobal ? (isAdmin ? Material.PAPER : Material.DISPENSER) : Material.HOPPER;
            // Действие — акцент плагина: публикация на сервер идёт жёлтой гаммой («важно»),
            // локальная копия — cyan. Оба тона с градиентом к светлому дублю.
            String pTitle = isGlobal
                    ? (isAdmin
                        ? Palette.gradient("Create local draft", Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT)
                        : Palette.gradient("Copy to self [Fork]", Palette.ACCENT_CYAN, Palette.ACCENT_CYAN_LIGHT))
                    : Palette.gradient("Publish to server", Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
            String pDesc = isGlobal
                    ? Palette.LORE_TEXT + "Creates a local copy for editing"
                    : Palette.LORE_TEXT + "Template will be available to all players";

            List<String> content = Arrays.asList(
                    pTitle,
                    pDesc,
                    null,
                    Palette.hint("LMB", "Confirm"));

            holder.addButton(40, new GuiMenuButton(new ItemBuilder(pIcon)
                    .name(ITEM_NAME)
                    .lore(Palette.paintBar(content, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT))
                    .glow().build(), e -> {
                if (e.isLeftClick() && onPublishFork != null) onPublishFork.run();
            }));
        }
    }
}
