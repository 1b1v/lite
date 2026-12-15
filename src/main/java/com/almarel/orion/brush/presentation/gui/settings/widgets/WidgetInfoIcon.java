package com.almarel.orion.brush.presentation.gui.settings.widgets;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.capabilities.SourceMaskable;
import com.almarel.orion.framework.gui.data.GuiLayout;
import com.almarel.orion.brush.presentation.gui.selector.BrushDescriptionService;
import com.almarel.orion.brush.presentation.gui.selector.BrushListText;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WidgetInfoIcon {

    // --- Builders (Legacy Runnable) ---

    public static InfoBuilder builder(OrionMenuHolder holder, ItemStack iconItem, String name, Runnable action) {
        return new InfoBuilder(holder, iconItem, name, (e) -> action.run());
    }

    public static InfoBuilder builder(OrionMenuHolder holder, Material material, String name, Runnable action) {
        return new InfoBuilder(holder, new ItemStack(material), name, (e) -> action.run());
    }

    // --- Builders (Event Consumer) ---

    public static InfoBuilder builder(OrionMenuHolder holder, ItemStack iconItem, String name, Consumer<InventoryClickEvent> action) {
        return new InfoBuilder(holder, iconItem, name, action);
    }

    public static InfoBuilder builder(OrionMenuHolder holder, Material material, String name, Consumer<InventoryClickEvent> action) {
        return new InfoBuilder(holder, new ItemStack(material), name, action);
    }

    /**
     * Отрисовка иконки информации о кисти.
     * Использует BrushDescriptionService для генерации унифицированного списка параметров.
     */
    public static void drawBrushDetails(OrionMenuHolder holder,
                                        Player player,
                                        BrushState state,
                                        BrushDescriptionService descriptionService,
                                        boolean isExpanded,
                                        Consumer<InventoryClickEvent> action) {

        Material iconMat = determineIconMaterial(state);
        // Бар у всего меню один — жёлтый; заголовок панели идёт лёгким градиентом тона
        // провайдера кисти, как заголовок карточки в Brush List.
        String title = Palette.gradient(BrushListText.menuTitle(state),
                BrushListText.providerTone(state), BrushListText.providerLightTone(state));
        InfoBuilder builder = new InfoBuilder(holder, new ItemStack(iconMat), title, action);

        List<String> params = descriptionService.getParameters(state, isExpanded);
        for (String line : params) {
            builder.addRawLine(line);
        }

        for (String line : descriptionService.getRuntimeParameters(player, state)) {
            builder.addRawLine(line);
        }

        appendSourceMask(builder, state);
        appendFooterNote(builder, state);

        builder.draw();
    }

    // =========================================
    // PRIVATE HELPERS
    // =========================================

    private static Material determineIconMaterial(BrushState state) {
        return (state.getTool() != null && state.getTool() != Material.AIR)
                ? state.getTool()
                : Material.BRUSH;
    }

    private static void appendSourceMask(InfoBuilder builder, BrushState state) {
        if (state instanceof SourceMaskable sourceMaskable) {
            String srcMask = sourceMaskable.getSourceMask();
            if (srcMask != null) {
                builder.addProperty("Source Mask", srcMask);
            }
        }
    }

    private static void appendFooterNote(InfoBuilder builder, BrushState state) {
        // Хвостовая подсказка отделена от списка параметров строкой-разделителем (только бар ▍):
        // раньше она шла вплотную к последнему параметру, и подсказка о клавише читалась как
        // ещё одна характеристика кисти. Пропуск в одну строку делит лору на два блока.
        builder.addSeparator();
            // Строка обновления была пустым тоном (&e без текста) — читалась как «мусор».
            builder.addActionNote(GuiWidgetText.INFO_MMB_HINT);
    }

    public static class InfoBuilder {
        private final OrionMenuHolder holder;
        private final ItemStack iconItem;
        private final String name;
        private final Consumer<InventoryClickEvent> action;
        private final List<String> lore = new ArrayList<>();

        public InfoBuilder(OrionMenuHolder holder, ItemStack iconItem, String name, Consumer<InventoryClickEvent> action) {
            this.holder = holder;
            this.iconItem = iconItem;
            this.name = name;
            this.action = action;
        }

        public InfoBuilder addRawLine(String text) {
            if (text != null && !text.isEmpty()) this.lore.add(text);
            return this;
        }

        public InfoBuilder addProperty(String key, Object value) {
            this.lore.add(Palette.LORE_TEXT + key + ": " + Palette.LORE_VAL + value);
            return this;
        }

        /** Разделитель секций: {@code null} даёт строку только с баром {@code ▍}. */
        public InfoBuilder addSeparator() {
            this.lore.add(null);
            return this;
        }

        public InfoBuilder addActionNote(String note) {
            if (note != null && !note.isEmpty()) this.lore.add(note);
            return this;
        }

        public void draw() {
            // Имя пустое, заголовок — первая строка лоры с баром: как у виджетов настроек и в
            // Clipboard/Macro. Раньше заголовок стоял в name(), поэтому у панели параметров не было
            // ни пустой первой строки, ни колонки ▍ — она выглядела «плоским» списком.
            List<String> content = new ArrayList<>(lore.size() + 1);
            content.add(name);
            content.addAll(lore);

            ItemBuilder builder = new ItemBuilder(iconItem)
                    .name(WidgetControls.ITEM_NAME)
                    .lore(WidgetControls.widgetLore(content))
                    .glow();

            holder.addButton(GuiLayout.SLOT_INFO_MAIN, new GuiMenuButton(builder.build(), event -> {
                if (action != null) action.accept(event);
            }));
        }
    }
}