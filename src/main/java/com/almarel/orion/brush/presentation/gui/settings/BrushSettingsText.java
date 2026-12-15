package com.almarel.orion.brush.presentation.gui.settings;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.pattern.PatternSlotDefinition;
import com.almarel.orion.brush.presentation.gui.selector.BrushListText;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.common.GuiWidgetText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Текст окна настроек кисти (срез issue #37, ADR-0028): меню списка материалов,
 * редакторы строк, списки намерений и имена виджетов настроек.
 *
 * <p>Раньше эти строки собирались прямо в {@code GuiMaterialListMenu}/контроллере, а часть
 * жила в {@code GuiWidgetText} общими константами. Разделение такое: общий слой
 * ({@code GuiWidgetText}) — вид, одинаковый для всех доменов («параметр: значение»,
 * «клавиша - действие»); здесь — слова, которые знает только кисть (лимит, список,
 * выбор режима).</p>
 *
 * <p>Все лоры — «сырые» строки без бара: бар {@code ▍} и отступы ставит
 * {@link Palette#paintBar} на стороне виджета. Заголовок идёт первой строкой лоры,
 * имя айтема пустое ({@link #ITEM_NAME}) — по правилам структуры предмета
 * ({@code framework/gui-style}).</p>
 */
public final class BrushSettingsText {

    private BrushSettingsText() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** Пустое имя айтема: заголовок живёт в первой строке лоры, а не в {@code name()}. */
    public static final String ITEM_NAME = " ";

    public static String patternName(int index) { return index == 0 ? "Pattern" : "Pattern" + (index + 1); }

    public static List<String> patternLore(int index,
            PatternSlotDefinition slot, String expression) {
        return List.of(
                Palette.gradient(patternName(index), Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                        Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT) + Palette.LORE_VAL + ": " + slot.role(),
                Palette.LORE_TEXT + "Material: " + Palette.LORE_VAL + (expression == null ? "none" : expression),
                GuiWidgetText.CONTROLS_SET_ITEM,
                GuiWidgetText.CONTROLS_EDIT_MMB,
                GuiWidgetText.CONTROLS_RESET_RMB);
    }

    // ==========================================
    // Меню списка материалов
    // ==========================================

    /** Строка-элемент списка: имя блока белым — значение параметра. */
    public static String listItemName(String materialName) {
        return Palette.LORE_VAL + materialName;
    }

    /** Лора элемента списка: единственное действие — удаление. */
    public static List<String> listItemLore() {
        return List.of(Palette.LORE_TEXT + GuiWidgetText.CONTROLS_DELETE_RMB);
    }

    /** Лора кнопки «добавить блок»: держите блок на курсоре. */
    public static List<String> addBlockLore() {
        return List.of(Palette.LORE_TEXT + GuiWidgetText.CONTROLS_ADD_BLOCK_HINT);
    }

    /** Лора кнопки «очистить список»: очистка требует Shift, случайного клика мало. */
    public static List<String> clearListLore() {
        return List.of(Palette.LORE_TEXT + GuiWidgetText.CONTROLS_SHIFT_LMB_CONFIRM);
    }

    // ==========================================
    // Заголовки редакторов (крошки)
    // ==========================================

    /**
     * Крошка редактора списка материалов: {@code Brush <кисть>: <редактор>}.
     *
     * <p>Крошка одна. Раньше рядом жила вторая, «расписанная» ({@code Brush <кисть> <редактор>},
     * без двоеточия), и в коде она не вызывалась — только в тесте: экран её не показывал, а
     * поддерживать приходилось. Остался единственный вид, который действительно уходит в заголовок
     * инвентаря.</p>
     *
     * <p><b>Без цвета и с пределом Bukkit.</b> {@code Bukkit.createInventory} с {@code String}-заголовком
     * у Paper 1.21.8 парсит legacy-коды, а hex-формат {@code §x§F§F…} в заголовке не читается и
     * приезжает в игру мусором — поэтому крошка возвращается сырой строкой, тона редактора сюда не
     * подмешиваются. Длина ограничена {@link #TITLE_MAX_CHARS}: длиннее — {@code createInventory}
     * кидает исключение, поэтому хвост режется с многоточием.</p>
     *
     * <p>Редактор отделён двоеточием: у длинных имён ({@code Super Sphere}) без разделителя не видно,
     * где кончается кисть, а на пределе 32 символов двоеточие ещё и экономит место — обрезка не
     * съедает разделитель.</p>
     *
     * <p>Имя берётся у состояния, а префикс — у {@link BrushListText#menuTitle}: своей склейки
     * {@code "Brush " + name} здесь нет. Раньше крошка собирала строку сама и потому была
     * единственным местом, где двойной префикс не отсекался ({@code Brush Brush Sphere}).</p>
     *
     * @param state      состояние кисти; {@code null} даёт {@code Brush Unknown ...}
     * @param editorName подпись редактора ({@code Pattern}, {@code Mask}, {@code Filter})
     */
    public static String breadcrumbPlain(BrushState state, String editorName) {
        String text = BrushListText.menuTitle(state) + ": " + editorName;
        return text.length() > TITLE_MAX_CHARS ? text.substring(0, TITLE_MAX_CHARS - 3) + "..." : text;
    }

    /** Предел заголовка инвентаря у Bukkit. */
    private static final int TITLE_MAX_CHARS = 32;

    // ==========================================
    // Виджеты настроек
    // ==========================================

    /** Счётчик режима вращения: {@code Random}, а {@code OFF} — словом {@code Off}. */
    public static String rotationModeName(Object mode) {
        if (mode == null) {
            return "Off";
        }
        String name = mode.toString().toLowerCase(Locale.ROOT);
        return name.isEmpty() ? "Off" : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    /** Статус режима вращения: включённый — {@code STATE_ON}, выключенный — {@code Off}. */
    public static String rotationModeStatus(Object mode, boolean active) {
        return Palette.state(active, active ? rotationModeName(mode) : "Off");
    }

    /**
     * Лора режима вращения: ЛКМ — следующий режим, ПКМ — предыдущий.
     * Без отступа — его и бар {@code ▍} расставляет {@code Palette.paintBar}.
     */
    public static List<String> rotationModeLore() {
        return List.of(GuiWidgetText.controlsLmbRmb("Next mode", "Prev mode"));
    }

    /** Режим якоря: {@code none} показывается словом {@code default}. */
    public static String anchorModeName(String rawMode) {
        if (rawMode == null || rawMode.isEmpty()) {
            return "default";
        }
        return "none".equalsIgnoreCase(rawMode) ? "default" : rawMode.toLowerCase(Locale.ROOT);
    }

    /** Якорь активен, когда режим не {@code none}. */
    public static boolean anchorActive(String rawMode) {
        return rawMode != null && !"none".equalsIgnoreCase(rawMode);
    }

    // ==========================================
    // Список намерений (ignore / filter)
    // ==========================================

    /**
     * Содержимое лоры виджета фильтра: режим, перечень исключений и хвост.
     * Бар и отступы добавляет вызывающий через {@code paintBar}.
     *
     * @param whitelist  режим белого списка ({@code true}) или чёрного
     * @param materials  имена блоков списка (уже без {@code AIR}), может быть пустым
     * @param totalCount сколько блоков в состоянии всего — по нему считается хвост
     */
    public static List<String> ignoreLore(boolean whitelist, List<String> materials, int totalCount) {
        List<String> lore = new ArrayList<>();
        lore.add(whitelist ? GuiWidgetText.IGNORE_MODE_WHITE : GuiWidgetText.IGNORE_MODE_BLACK);
        lore.add(null);

        if (materials == null || materials.isEmpty()) {
            lore.add(GuiWidgetText.IGNORE_EMPTY);
            return lore;
        }

        lore.add(GuiWidgetText.IGNORE_LIST_HEADER);
        materials.stream().limit(IGNORE_PREVIEW_LIMIT).forEach(m -> lore.add(GuiWidgetText.ignoreItem(m)));
        if (totalCount > IGNORE_PREVIEW_LIMIT + 1) {
            lore.add(GuiWidgetText.ignoreMore(String.valueOf(totalCount - IGNORE_PREVIEW_LIMIT - 1)));
        }
        return lore;
    }

    /** Сколько блоков списка показывать до строки «…и ещё N». */
    private static final int IGNORE_PREVIEW_LIMIT = 5;

    // ==========================================
    // Прочее
    // ==========================================
}
