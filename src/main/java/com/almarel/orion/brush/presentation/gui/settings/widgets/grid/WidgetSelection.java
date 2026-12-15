// TYPE B: FULL FILE (Новый класс)
package com.almarel.orion.brush.presentation.gui.settings.widgets.grid;

import com.almarel.orion.brush.data.capabilities.FloodFillable;
import com.almarel.orion.brush.data.capabilities.IgnoreListable;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;

/**
 * Отвечает за виджеты, управляющие алгоритмами пространственного выделения (Selection Engine).
 */
public class WidgetSelection {

    public static void drawFloodFillWidget(OrionMenuHolder holder, int slot, FloodFillable state,
                                           Runnable callback) {
        boolean enabled = state.isFloodFillEnabled();
        boolean exact = state.isExactSelection();

        String statusText;
        Material icon = Material.WATER_BUCKET;
        boolean glow = false;

        if (!enabled) {
            statusText = GuiWidgetText.SELECTION_DEFAULT;
            icon = Material.BUCKET;
        } else if (!exact) {
            statusText = GuiWidgetText.SELECTION_BOX;
        } else {
            statusText = GuiWidgetText.SELECTION_EXACT;
            glow = true;
        }

        var builder = new ItemBuilder(icon)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(GuiWidgetText.selectionName(statusText),
                        GuiWidgetText.SELECTION_LORE));

        if (glow) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            if (!state.isFloodFillEnabled()) {
                state.setFloodFillEnabled(true);
                state.setExactSelection(false);
            } else if (!state.isExactSelection()) {
                state.setExactSelection(true);
            } else {
                state.setFloodFillEnabled(false);
                state.setExactSelection(false);
            }
            callback.run();
        }));
    }

    public static void drawIgnoreListWidget(OrionMenuHolder holder, int slot, IgnoreListable state,
                                            boolean hasIgnore, java.util.List<String> baseLore,
                                            java.util.function.Consumer<Material> onAddMaterial,
                                            Runnable onClear, Runnable onOpenEditor) {
        boolean whitelistMode = state.isIgnoreWhitelist();
        boolean useTarget = state.isUseTargetBlock();

        Material icon = useTarget ? Material.TARGET : (whitelistMode ? Material.REDSTONE : (hasIgnore ? Material.GLOWSTONE_DUST : Material.SUGAR));

        String name;
        if (useTarget) {
            name = GuiWidgetText.filterName(GuiWidgetText.FILTER_TARGET);
        } else if (whitelistMode) {
            name = GuiWidgetText.filterName(GuiWidgetText.FILTER_INCLUDE);
        } else {
            name = GuiWidgetText.filterName(GuiWidgetText.FILTER_EXCLUDE);
        }

        // [FIX] Собираем весь лор в один список, чтобы ничего не перезаписалось
        java.util.List<String> finalLore = new java.util.ArrayList<>();

        if (useTarget) {
            finalLore.addAll(GuiWidgetText.TARGET_FILTER_LORE);
        } else {
            finalLore.addAll(baseLore);
        }

        finalLore.add(null);
        finalLore.add(GuiWidgetText.IGNORE_HINT_OPEN);

        if (!useTarget) {
            finalLore.add(GuiWidgetText.IGNORE_HINT_ADD);
            if (hasIgnore) {
                finalLore.add(GuiWidgetText.IGNORE_HINT_CLEAR);
            }
        }

        var builder = new ItemBuilder(icon)
                .name(WidgetControls.ITEM_NAME)
                .lore(WidgetControls.widgetLore(name, finalLore));

        if (hasIgnore || whitelistMode || useTarget) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            org.bukkit.inventory.ItemStack cursor = event.getCursor();
            boolean hasItemInHand = cursor != null && cursor.getType() != Material.AIR && cursor.getType().isBlock();

            // Если кликаем предметом -> Добавляем в фильтр
            if (hasItemInHand) {
                onAddMaterial.accept(cursor.getType());
                return;
            }

            // Если кликаем пустой мышкой:
            if (event.isLeftClick()) {
                if (onOpenEditor != null) onOpenEditor.run();
            } else if (event.isRightClick()) {
                onClear.run();
            }
        }));
    }
}
