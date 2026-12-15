package com.almarel.orion.framework.gui.widgets;

import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Глобальная фабрика интерактивных элементов управления (Inputs).
 * Предоставляет готовые виджеты для изменения чисел, строк и переключателей.
 * Защищена от фантомных кликов (DROP, NUMBER_KEY, DOUBLE_CLICK).
 */
public class WidgetControls {

    private static final DecimalFormat DF = new DecimalFormat("0.##", new DecimalFormatSymbols(Locale.ROOT));

    // --- Interfaces ---
    public interface DoubleCallback { void onChange(double newValue); }
    public interface IntCallback { void onChange(int newValue); }
    public interface ActionCallback { void onAction(InventoryClickEvent event); }
    public interface ToggleCallback { void onToggle(); }
    public interface NameGenerator { String generate(String valueString); }

    // --- Control Builders ---

    /**
     * Имя айтема виджета: пустая строка, а заголовок — первая строка лоры.
     *
     * <p>Так устроены все меню плагина (ADR-0028, {@code framework/gui-style}): пустое имя
     * даёт «воздух» над заголовком, и колонка бара {@code ▍} начинается сразу под ним и не
     * рвётся. Виджеты настроек кисти рисовали текст в {@code name()}, поэтому у них не было
     * ни пустой первой строки, ни бара — теперь есть, как в Clipboard и Macro.</p>
     */
    public static final String ITEM_NAME = " ";

    /**
     * Лора виджета: строки без бара собираются в один {@link Palette#paintBar}, который
     * расставляет {@code ▍}, отступы и жирность заголовка по позиции строки.
     *
     * <p>Вызывающий передаёт строки «как есть»: первая станет заголовком, остальные —
     * описанием. {@code null} между строками даёт разделитель — строку только с баром.</p>
     *
     * <p><b>Бар всегда жёлтый</b> — во всех меню плагина, включая окно настроек кисти.
     * Цвет и градиент различают <i>заголовки</i> блоков, а не полоску: раньше блок осей
     * X/Y/Z был покрашен в оранжевый вместе с баром, и колонка {@code ▍} в одном меню
     * шла двумя разными гаммами. Блоки различаются тоном заголовка
     * ({@link #HEADER_ORANGE}, {@link #HEADER_YELLOW}), а полоска остаётся общей.</p>
     */
    public static List<String> widgetLore(List<String> content) {
        return Palette.paintBar(content, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
    }

    /** Лора виджета, у которого заголовок — отдельная строка (первой строкой станет он). */
    public static List<String> widgetLore(String title, List<String> lines) {
        List<String> content = new ArrayList<>(lines.size() + 1);
        content.add(title);
        content.addAll(lines);
        return widgetLore(content);
    }

    // ==========================================
    // Тона заголовков блоков
    // ==========================================

    /**
     * Заголовок блока осей X/Y/Z — оранжевый градиент.
     *
     * <p>Оси — отдельный блок слева, и его заголовок отличается от сетки параметров цветом,
     * а не баром: полоска {@code ▍} у всего меню одна и та же жёлтая.</p>
     */
    public static final String HEADER_ORANGE = Palette.ACCENT_ORANGE;
    public static final String HEADER_ORANGE_LIGHT = Palette.ACCENT_ORANGE_LIGHT;

    /** Яркий жёлтый заголовок сетки параметров, отдельный от тона бара. */
    public static final String HEADER_YELLOW = Palette.BRUSH_SETTINGS_HEADER_YELLOW;
    public static final String HEADER_YELLOW_LIGHT = Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT;

    /**
     * Заголовок виджета одним градиентом: тон → светлый дубль, жирный (это делает
     * {@link Palette#gradient}). Градиент лёгкий — как в Clipboard и Macro, где заголовок
     * карточки идёт двумя близкими тонами одного семейства.
     *
     * <p>Заголовок использует более яркую {@link Palette#BRUSH_SETTINGS_HEADER_YELLOW} гамму,
     * но остаётся чуть темнее полоски {@code ▍} ({@code ACCENT_YELLOW}), чтобы текст не сливался
     * с баром.</p>
     */
    public static String header(String text, String fromHex, String toHex) {
        // Цвет из подписи снимается: градиент красит посимвольно и на готовых §-кодах выдал бы
        // мусор (коды стали бы символами), а жирность он ставит сам.
        return Palette.gradient(Palette.stripColor(text), fromHex, toHex);
    }

    /**
     * Заголовок оси: оранжевый градиент на метке, значение — своим тоном.
     *
     * <p>Подпись уже приходит из {@code GuiWidgetText.param*}, где метка идёт жёлтым
     * градиентом, а значение — своим ({@code Palette.state}/белым). Здесь метка
     * перекрашивается в оранжевый блок, а значение остаётся как есть: иначе вместе с
     * заголовком терялся бы тон состояния.</p>
     */
    private static String axisHeader(String text, String fromHex, String toHex) {
        int split = text.indexOf(Palette.LORE_VAL + ": ");
        if (split < 0) {
            return header(text, fromHex, toHex);
        }
        String label = Palette.stripColor(text.substring(0, split));
        String value = text.substring(split + (Palette.LORE_VAL + ": ").length());
        return header(label + ": ", fromHex, toHex) + Palette.LORE_VAL + value;
    }

    public static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, NameGenerator nameGen, DoubleCallback callback) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, 1.0, 5.0, false, nameGen, callback);
    }

    public static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, double stepSmall, double stepLarge, NameGenerator nameGen, DoubleCallback callback) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, stepSmall, stepLarge, false, nameGen, callback);
    }

    /**
     * Контрол с чужим тоном заголовка: блок осей X/Y/Z отдаёт оранжевый
     * ({@link #HEADER_ORANGE}), сетка остаётся жёлтой ({@link #HEADER_YELLOW}).
     *
     * <p>Тон касается только заголовка — бар {@code ▍} у всего меню один и тот же жёлтый:
     * раньше вместе с заголовком перекрашивался и бар, и колонка полосок шла двумя гаммами.</p>
     */
    public static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, double stepSmall, double stepLarge, String headerFromHex, String headerToHex, NameGenerator nameGen, DoubleCallback callback) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, stepSmall, stepLarge, false,
                headerFromHex, headerToHex, nameGen, callback);
    }

    /** Numeric control with a semantic reset (for example, restoring automatic width). */
    public static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, NameGenerator nameGen, DoubleCallback callback, Runnable onReset) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, 1, 5, false,
                HEADER_YELLOW, HEADER_YELLOW_LIGHT, nameGen, callback, onReset);
    }

    public static void drawIntControl(OrionMenuHolder holder, int slot, Material icon, int value, int min, int max, int def, int stepSmall, int stepLarge, NameGenerator nameGen, IntCallback callback) {
        String title = nameGen.generate(Palette.LORE_VAL + value);
        var builder = new ItemBuilder(icon).name(ITEM_NAME).lore(widgetLore(List.of(
                title,
                GuiWidgetText.controlsLmbRmb("+" + stepSmall, "-" + stepSmall),
                GuiWidgetText.controlsShift("+" + stepLarge, "-" + stepLarge),
                GuiWidgetText.controlsMmb(GuiWidgetText.ACTION_RESET))));

        if (value != def) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            ClickType click = event.getClick();
            if (click == ClickType.MIDDLE) {
                callback.onChange(def);
            } else if (click.isLeftClick() || click.isRightClick()) {
                int delta = event.isShiftClick() ? (event.isRightClick() ? -stepLarge : stepLarge) : (event.isRightClick() ? -stepSmall : stepSmall);
                callback.onChange(Math.max(min, Math.min(value + delta, max)));
            }
        }));
    }

    public static void drawTextControl(OrionMenuHolder holder, int slot, Material icon, String value, String defaultVal, NameGenerator nameGen, ActionCallback callback) {
        boolean isSet = value != null && !value.isEmpty() && !value.equals(defaultVal);
        String fallback = defaultVal == null ? GuiWidgetText.VALUE_NONE : defaultVal;
        String title = nameGen.generate(Palette.state(isSet, isSet ? value : fallback));

        var builder = new ItemBuilder(icon).name(ITEM_NAME).lore(widgetLore(List.of(
                title,
                GuiWidgetText.CONTROLS_SET_ITEM,
                GuiWidgetText.CONTROLS_EDIT_MMB,
                GuiWidgetText.CONTROLS_RESET_RMB)));

        if (isSet) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            ClickType click = event.getClick();
            if (click.isLeftClick() || click.isRightClick() || click == ClickType.MIDDLE) {
                callback.onAction(event);
            }
        }));
    }

    public static void drawToggle(OrionMenuHolder holder, int slot, Material icon, boolean state, NameGenerator nameGen, ToggleCallback callback) {
        String status = Palette.state(state, state ? GuiWidgetText.VALUE_ON : GuiWidgetText.VALUE_OFF);
        var builder = new ItemBuilder(icon).name(ITEM_NAME).lore(widgetLore(List.of(
                nameGen.generate(status),
                GuiWidgetText.CONTROLS_TOGGLE_LMB)));

        if (state) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            ClickType click = event.getClick();
            if (click.isLeftClick() || click.isRightClick() || click == ClickType.MIDDLE) {
                callback.onToggle();
            }
        }));
    }

    private static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, double stepSmall, double stepLarge, boolean showLimit, NameGenerator nameGen, DoubleCallback callback) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, stepSmall, stepLarge, showLimit,
                HEADER_YELLOW, HEADER_YELLOW_LIGHT, nameGen, callback);
    }

    private static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, double stepSmall, double stepLarge, boolean showLimit, String headerFromHex, String headerToHex, NameGenerator nameGen, DoubleCallback callback) {
        drawDoubleControl(holder, slot, icon, value, min, max, def, stepSmall, stepLarge, showLimit,
                headerFromHex, headerToHex, nameGen, callback, () -> callback.onChange(def));
    }

    private static void drawDoubleControl(OrionMenuHolder holder, int slot, Material icon, double value, double min, double max, double def, double stepSmall, double stepLarge, boolean showLimit, String headerFromHex, String headerToHex, NameGenerator nameGen, DoubleCallback callback, Runnable onReset) {
        String valStr = Palette.LORE_VAL
                + String.format(Locale.ROOT, (stepSmall < 1.0 ? "%.1f" : "%.0f"), value);
        List<String> content = new ArrayList<>(List.of(
                axisHeader(nameGen.generate(valStr), headerFromHex, headerToHex),
                GuiWidgetText.controlsLmbRmb("+" + DF.format(stepSmall), "-" + DF.format(stepSmall)),
                GuiWidgetText.controlsShift("+" + DF.format(stepLarge), "-" + DF.format(stepLarge)),
                GuiWidgetText.controlsMmb(GuiWidgetText.ACTION_RESET)));
        if (showLimit && max < 10000) {
            content.add(null);
            content.add(GuiWidgetText.proRadiusLimit(String.valueOf(max)));
        }
        var builder = new ItemBuilder(icon).name(ITEM_NAME).lore(widgetLore(content));
        if (Math.abs(value - def) > 0.001) builder.glow();

        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            ClickType click = event.getClick();
            if (click == ClickType.MIDDLE) {
                onReset.run();
            } else if (click.isLeftClick() || click.isRightClick()) {
                double delta = event.isShiftClick() ? (event.isRightClick() ? -stepLarge : stepLarge) : (event.isRightClick() ? -stepSmall : stepSmall);
                callback.onChange(Math.max(min, Math.min(value + delta, max)));
            }
        }));
    }
}