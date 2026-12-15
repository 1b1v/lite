package com.almarel.orion.framework.gui.common;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.presentation.gui.selector.BrushListText;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;

import java.util.ArrayList;
import java.util.List;

/**
 * Статичный текст framework-виджетов и nav-bar (ADR-0028, срез 2 issue #37).
 *
 * <p>Раньше эти строки жили в {@code lang/guicommon.yml} и читались через
 * {@code CommonGuiConfig}; теперь текст рядом с кодом, который его рисует, а `config`
 * больше не ходит параметром через сигнатуры виджетов.</p>
 *
 * <p>Каждая константа в комментарии называет прежний ключ {@code gui.common.*}. Тела строк
 * перенесены из {@code TextFormatter.process}, а затем перекрашены тем же проходом
 * ADR-0028 (issue #37): ванильных {@code §}-кодов и легси-констант {@code Palette.BTN_*}/
 * {@code VAL_*} в тексте больше нет (сами константы удалены из палитры) — только акценты
 * через {@code Palette.color}/{@code bold}, состояния через {@link Palette#state} и {@code LORE_*}. Фразы и
 * раскладка подсказок остались прежними: менялся только цвет.</p>
 */
public final class GuiWidgetText {

    private GuiWidgetText() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Лора кнопки без заголовка: все строки — описание с баром {@code ▍}.
     *
     * <p>У кнопок nav-bar, вкладок и пагинации заголовок живёт в {@code name()}, а лора —
     * только подсказки. {@link Palette#paintBar} считает первую строку заголовком (жирность
     * и заголовочный отступ), из-за чего первая подсказка читалась как название кнопки —
     * поэтому здесь {@link Palette#paintBarBody}.</p>
     */
    private static List<String> barBody(String... lines) {
        return Palette.paintBarBody(List.of(lines), Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
    }

    // ==========================================
    // values
    // ==========================================

    /*
     * Слова состояний приходят без тона: цвет ставит вызывающий через Palette.state(on, …).
     * Раньше здесь был LORE_TEXT, и «§a§7On» давало серое «On» вместо зелёного.
     */
    /** {@code values.on} — «включено»; цвет ставит {@link Palette#state}. */
    public static final String VALUE_ON = "On";
    /** {@code values.off} — «выключено»; цвет ставит {@link Palette#state}. */
    public static final String VALUE_OFF = "Off";
    /** {@code values.none} — прочерк вместо отсутствующего значения. */
    public static final String VALUE_NONE = Palette.LORE_TEXT + "-";

    // ==========================================
    // nav: кнопки nav-bar
    // ==========================================

    /*
     * Три кнопки nav-bar — один виджет и одна структура предмета, как у карточек Brush List
     * (gui-style: пустое имя → заголовок → описание). Раньше у каждой кнопки она была своя:
     * заголовок жил в name() (и потому не был жирным у двух из трёх), подсказка — отдельной
     * лорой, а активное состояние дописывало ещё строку. Отсюда три замечания владельца
     * (issue #37, 2–4): «Current menu» только у одной кнопки, разное число строк, разная
     * жирность.
     *
     * Теперь у всех трёх: имя пустое, строка 1 тултипа пустая, строка 2 — заголовок с баром
     * и жирностью (её ставит paintBar), строка 3 — описание. Тон заголовка — по домену и не
     * зависит от состояния; состояние показывает glow.
     */

    /** Имя айтема навигации пустое: заголовок — первая строка лоры (gui-style). */
    public static final String NAV_ITEM_NAME = " ";

    /** Заголовок кнопки буфера — домен Clipboard: тёплый красный, как активная вкладка. */
    public static final String NAV_BUFFER_TITLE =
            Palette.bold(Palette.color(Palette.CLIPBOARD_GLOBAL), "Buffer");
    /** Заголовок кнопки команд — домен Command: бирюзовый, жирный. */
    public static final String NAV_COMMANDS_TITLE = Palette.bold(Palette.ACCENT_TEAL, "Commands");

    /*
     * Описания кнопок несут собственный серый §7. Строка лоры без цветового кода наследует
     * стиль предыдущей строки, а после §r клиент рисует текст дефолтным тёмно-фиолетовым —
     * именно так «описание навигации» и выглядело у Brush List, настроек и Commands.
     */

    /** Описание кнопки буфера. */
    public static final String NAV_BUFFER_HINT = Palette.LORE_TEXT + "Open buffer";
    /** Описание, когда у кисти в руке есть активный буфер. */
    public static final String NAV_BUFFER_ACTIVE_HINT = Palette.LORE_TEXT + "Open brush buffer";
    /** Описание кнопки команд. */
    public static final String NAV_COMMANDS_HINT = Palette.LORE_TEXT + "Open commands";
    /** Описание центральной кнопки, когда она ведёт в Brush List. */
    public static final String NAV_LIST_HINT = Palette.LORE_TEXT + "Open brush list";
    /** Описание центральной кнопки, когда она ведёт в настройки. */
    public static final String NAV_SETTINGS_HINT = Palette.LORE_TEXT + "Open settings";

    /** Тон центральной кнопки (кисти): cyan — лёгкий градиент к светлому дублю. */
    public static final String NAV_BRUSH_TONE = Palette.ACCENT_CYAN;
    public static final String NAV_BRUSH_TONE_LIGHT = Palette.ACCENT_CYAN_LIGHT;

    /**
     * {@code nav.center.settings-name} — заголовок центральной кнопки: «{@code Brush <имя>}».
     *
     * <p>Имя и префикс берутся у состояния через {@code BrushListText.menuTitle} — то же
     * правило, что в списке кистей и крошке настроек (ADR-0029): у инструмента {@code Tool Tree},
     * без кисти — {@code Brush Unknown}. Слово {@code Settings} не дописывается: меню настроек
     * уже открыто, и «Brush Sphere Settings» не помещался в бирку nav-bar. Имя идёт лёгким
     * cyan-градиентом (тон домена кистей), градиент делает заголовок жирным.</p>
     */
    public static String navSettingsName(BrushState state) {
        return Palette.gradient(BrushListText.menuTitle(state), NAV_BRUSH_TONE, NAV_BRUSH_TONE_LIGHT);
    }

    /** Заголовок «{@code Brush List}» — cyan-градиент, тон домена кистей, жирный. */
    public static String navListName() {
        return Palette.gradient("Brush List", NAV_BRUSH_TONE, NAV_BRUSH_TONE_LIGHT);
    }

    /**
     * Лора навигационной кнопки: заголовок и описание, бар {@code ▍} у обеих строк.
     *
     * <p>Форма одна для всех кнопок nav-bar: {@code [заголовок, описание]}. Заголовок получает
     * заголовочный отступ и жирность от {@link Palette#paintBar}, описание — отступ описания.
     * Никакого статуса «Current menu» здесь нет: активное состояние показывает glow, иначе у
     * активной кнопки было на строку больше, чем у двух соседних (issue #37, 2–3).</p>
     */
    public static List<String> navLore(String title, String hint) {
        return Palette.paintBar(List.of(title, hint),
                Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
    }

    /**
     * То же с четвёртой строкой — вторым описанием.
     *
     * <p>Второе описание допускается только тогда, когда у кнопки действительно есть что
     * сказать второй строкой; по умолчанию у всех кнопок по одной строке описания, чтобы
     * бирки были одинаковой высоты.</p>
     */
    public static List<String> navLore(String title, String hint, String secondHint) {
        return Palette.paintBar(List.of(title, hint, secondHint),
                Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
    }

    // ==========================================
    // actions: общие кнопки
    // ==========================================

    /** {@code actions.back} — кнопка «назад» (иконка {@code BARRIER}), тон навигации. */
    public static final String ACTION_BACK = Palette.color(Palette.ACCENT_CYAN) + "Back";
    /** {@code actions.reset} — сброс значения; подставляется в подсказку СКМ. */
    public static final String ACTION_RESET = Palette.LORE_TEXT + "Reset";
    /** {@code actions.macro-back} — «Back to list» в редакторе макроса. */
    public static final String ACTION_MACRO_BACK =
            Palette.bold(Palette.color(Palette.ACCENT_CYAN), "Back to list");

    // Кнопки списков: меню сами добавляли тон к серому тексту ключа — сохраняем как было.

    /** {@code actions.add-block} — добавить блок в список материалов. */
    public static final String ACTION_ADD_BLOCK =
            Palette.color(Palette.ACCENT_CYAN) + Palette.LORE_TEXT + "Add block";
    /** {@code actions.clear-list} — очистить список. */
    public static final String ACTION_CLEAR_LIST = Palette.bold(Palette.WARN, "Clear list");
    /** {@code actions.done-back} — «Done / Back». */
    public static final String ACTION_DONE_BACK =
            Palette.bold(Palette.color(Palette.ACCENT_CYAN), "Done / Back");

    /** {@code actions.next-mode} / {@code actions.prev-mode} — подписи для подсказки. */
    public static final String ACTION_NEXT_MODE = Palette.LORE_TEXT + "Next mode";
    /** см. {@link #ACTION_NEXT_MODE}. */
    public static final String ACTION_PREV_MODE = Palette.LORE_TEXT + "Prev mode";

    // ==========================================
    // controls: подсказки «клавиша — действие»
    // ==========================================

    /**
     * {@code controls.lkm-pkm} — ЛКМ/ПКМ шагают на малое значение.
     * Знаки приходят аргументами: {@code +1 / -1}.
     */
    public static String controlsLmbRmb(String plus, String minus) {
        return Palette.LORE_TEXT + plus + " / " + minus
                + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "LMB / RMB";
    }

    /** {@code controls.shift} — Shift шагает на большое значение. */
    public static String controlsShift(String plus, String minus) {
        return Palette.LORE_TEXT + plus + " / " + minus
                + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "Shift";
    }

    /** {@code controls.skm} — средняя кнопка делает переданное действие. */
    public static String controlsMmb(String action) {
        return Palette.LORE_TEXT + action + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "MMB";
    }

    /** {@code controls.set-item} — «добавить/задать кликом с предметом». */
    public static final String CONTROLS_SET_ITEM =
            Palette.LORE_TEXT + "Add/Set" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "Click with item";
    /** {@code controls.edit-skm}. */
    public static final String CONTROLS_EDIT_MMB =
            Palette.LORE_TEXT + "Edit" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "MMB";
    /** {@code controls.reset-pkm}. */
    public static final String CONTROLS_RESET_RMB =
            Palette.LORE_TEXT + "Reset" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "RMB";
    /** {@code controls.toggle-lkm}. */
    public static final String CONTROLS_TOGGLE_LMB =
            Palette.LORE_TEXT + "Toggle" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "LMB";
    /** {@code controls.toggle-skm}. */
    public static final String CONTROLS_TOGGLE_MMB =
            Palette.LORE_TEXT + "Toggle" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "MMB";
    /** {@code controls.delete-pkm} — удаление во вложенных списках. */
    public static final String CONTROLS_DELETE_RMB =
            Palette.LORE_TEXT + "Delete" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "RMB";
    /** {@code controls.add-block-hint} — «кликните блоком из инвентаря». */
    public static final String CONTROLS_ADD_BLOCK_HINT =
            Palette.LORE_TEXT + "Click here with a block from inventory.";
    /** {@code controls.shift-lkm-confirm} — подтверждение очистки списка. */
    public static final String CONTROLS_SHIFT_LMB_CONFIRM =
            Palette.LORE_TEXT + "Shift+LMB to confirm";

    // ==========================================
    // pagination: WidgetPageNavigation
    // ==========================================

    /**
     * Лора кнопки пагинации по канону {@code gui-style}: имя айтема пустое, заголовок
     * «Page N» — первой строкой лоры, подсказка — второй.
     *
     * <p>Раньше заголовок жил в {@code name()}, а лора была одной строкой подсказки: тултип
     * выходил как {@code Page 2} над {@code ▍ Click to go forward} — первая строка без бара,
     * и {@code ▍} оказывалась не рядом с «Page», а этажом ниже (issue #37, косяк 5). Строка
     * разделителя пустая: номер не прилипает к подсказке и читается как заголовок.</p>
     *
     * @param page номер страницы, на которую ведёт кнопка
     */
    public static List<String> pageLore(int page, boolean previous) {
        List<String> content = new ArrayList<>();
        content.add(pageHeader(page));
        content.add(null);
        content.add(Palette.LORE_TEXT + (previous ? "Click to go back" : "Click to go forward"));
        return paintBar(content);
    }

    /** «Page N»: тон акцента плагина, номер — белым. */
    private static String pageHeader(int page) {
        return Palette.color(Palette.ACCENT_CYAN) + "Page " + Palette.LORE_VAL + page;
    }

    private static List<String> paintBar(List<String> content) {
        return Palette.paintBar(content, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT);
    }

    // ==========================================
    // tabs: WidgetTabPanel
    // ==========================================

    /** {@code tabs.settings} — лора вкладки настроек кисти. */
    public static final List<String> TAB_SETTINGS_LORE = barBody(
            Palette.LORE_TEXT + "Brush parameters, size,", Palette.LORE_TEXT + "masks and scroll.");
    /** {@code tabs.point}. */
    public static final List<String> TAB_POINT_LORE = barBody(
            Palette.LORE_TEXT + "Property editor", Palette.LORE_TEXT + "of active group/point.");
    /** {@code tabs.group}. */
    public static final List<String> TAB_GROUP_LORE = barBody(
            Palette.LORE_TEXT + "Constructor manager.", Palette.LORE_TEXT + "Select active group.");
    /** {@code tabs.title-point} — тон задаёт вызывающий (активная вкладка красная). */
    public static final String TAB_TITLE_POINT = "Group Setting";
    /** {@code tabs.title-group}. */
    public static final String TAB_TITLE_GROUP = "Group List";

    // ==========================================
    // pro / params: подписи виджетов настроек кисти
    // ==========================================

    /** {@code pro.radius-limit} — потолок радиуса в подсказке (тон технической меты). */
    public static String proRadiusLimit(String limit) {
        return Palette.LORE_TEXT + "Limit" + Palette.LORE_VAL + ": " + Palette.LORE_VAL + limit;
    }

    /** {@code params.pattern}. */
    public static String paramPattern(String value) {
        return param("Material", value);
    }

    /** {@code params.mask}. */
    public static String paramMask(String value) {
        return param("Mask", value);
    }

    /** {@code params.source} — источник команд для инлайн-макроса. */
    public static String paramSource(String value) {
        return param("Source", value);
    }

    /** {@code params.source-mask}. */
    public static String paramSourceMask(String value) {
        return param("Source Mask", value);
    }

    /** {@code params.scale}. */
    public static String paramScale(String value) {
        return param("Scale", value);
    }

    public static String paramDepth(String value) { return param("Depth", value); }
    public static String widthSetting(boolean automatic, double value) {
        return paramWidth((automatic ? "Auto: " : "") + String.format(java.util.Locale.ROOT, "%.2f", value));
    }
    public static String paramWidth(String value) { return param("Width", value); }
    public static String paramSag(String value) { return param("Sag", value + "%"); }
    public static String paramStemLength(String value) { return param("Stem Length", value); }
    public static String paramLianaCount(String value) { return param("Lianas", value); }

    /** {@code params.size}. */
    public static String paramSize(String value) {
        return param("Size", value);
    }

    /** {@code params.range}; {@code -1} показывается как {@code MAX}. */
    public static String paramRange(String value) {
        return param("Distance", value);
    }

    /** {@code pro.gravity}: гравитация кисти — тот же вид подписи параметра. */
    public static String paramGravity(String value) {
        return param("Gravity", value);
    }

    /** {@code scale-axis.name}: {@code Size X: 64} — подпись размера по оси. */
    public static String paramSizeAxis(String axis, String value) {
        return param("Size " + axis, value);
    }

    /** {@code params.seed}. */
    public static String paramSeed(String value) {
        return param("Random Seed", value);
    }

    /** {@code params.smear}. */
    public static String paramSmear(String value) {
        return param("Smear", value);
    }

    /** {@code params.rotation}. */
    public static String paramRotation(String value) {
        return param("Rotation", value);
    }

    /** {@code cp.smooth}. */
    public static String paramSmooth(String value) {
        return param("Smoothing", value);
    }

    /** {@code pro.hollow}. */
    public static String paramHollow(String value) {
        return param("Hollow", value);
    }

    /** {@code pro.angle}. */
    public static String paramAngle(String value) {
        return param("Rotation (Angle)", value);
    }

    /** {@code scale-axis.name}: {@code Scale X: 1}. */
    public static String paramScaleAxis(String axis, String value) {
        return param("Scale " + axis, value);
    }

    /**
     * Общий вид подписи параметра: имя — лёгким жёлто-золотым градиентом (как заголовки
     * карточек в Clipboard и Macro), значение — своим тоном в белом.
     *
     * <p>Градиент именно <b>на метке</b>, а не на всей строке: значение несёт состояние
     * ({@code Palette.state}: {@code On}/{@code Off}/{@code Angle}) и обязано сохранить свой
     * тон — если перекрашивать всю подпись, «включено» перестаёт отличаться от «выключено».
     * Заголовки сетки используют яркую {@link Palette#BRUSH_SETTINGS_HEADER_YELLOW} гамму,
     * но остаются отличными от жёлтого бара {@code ▍}.</p>
     */
    private static String param(String label, String value) {
        return Palette.gradient(label, Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT)
                + Palette.LORE_VAL + ": " + Palette.LORE_VAL + value;
    }

    // ==========================================
    // selection / ignore: режимы выделения (бывшие хардкоды WidgetSelection)
    // ==========================================

    /** Режим по умолчанию: радиус кисти. */
    public static final String SELECTION_DEFAULT = Palette.color(Palette.CARD_STATUS_DEFAULT) + "Default (Radius)";
    /** Связный кубоид вокруг блоков. */
    public static final String SELECTION_BOX = Palette.color(Palette.ACCENT_YELLOW) + "Connected Box";
    /** Точное связное выделение. */
    public static final String SELECTION_EXACT = Palette.color(Palette.STATE_ON) + "Connected Exact";

    /** {@code Selection: <режим>} — имя виджета. */
    public static String selectionName(String status) {
        // Метка — лёгким градиентом, значение — своим тоном: статус цикла режимов
        // (серый/жёлтый/зелёный) обязан читаться, а не растворяться в цвете заголовка.
        return Palette.gradient("Selection: ", Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT) + status;
    }

    /**
     * Лора виджета выделения: подсказка о цикле режимов.
     * Без отступов — их и бар {@code ▍} расставляет {@code Palette.paintBar}.
     */
    public static final List<String> SELECTION_LORE = List.of(
            Palette.LORE_TEXT + "Click to cycle selection modes:",
            Palette.LORE_META + "- Default: Standard radius-based brush",
            Palette.LORE_META + "- Connected Box: Cuboid around connected blocks",
            Palette.LORE_META + "- Connected Exact: Pixel-perfect connectivity");

    /** Целевой блок вместо списка. */
    public static final String FILTER_TARGET = Palette.color(Palette.ACCENT_CYAN) + "Target Block";
    /** Белый список блоков. */
    public static final String FILTER_INCLUDE = Palette.color(Palette.STATE_ON) + "Include List";
    /** Чёрный список блоков. */
    public static final String FILTER_EXCLUDE = Palette.color(Palette.STATE_OFF) + "Exclude List";

    /** {@code Filter: <режим>} — имя виджета игнора. */
    public static String filterName(String mode) {
        // Тон режима приходит готовым (FILTER_TARGET/INCLUDE/EXCLUDE) — градиент только на «Filter: ».
        return Palette.gradient("Filter: ", Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT) + mode;
    }

    /** Лора режима «только по целевому блоку». */
    public static final List<String> TARGET_FILTER_LORE = List.of(
            Palette.LORE_TEXT + "Ignores the list and strictly",
            Palette.LORE_TEXT + "flows only through the block",
            Palette.LORE_TEXT + "you initially clicked on.");

    /** {@code ignore.list-header} — заголовок перечня исключений. */
    public static final String IGNORE_LIST_HEADER = Palette.LORE_TEXT + "Ignored:";

    /** {@code ignore.item} — строка перечня: блок и его имя. */
    public static String ignoreItem(String item) {
        return Palette.color(Palette.STATE_ON) + "- " + Palette.LORE_VAL + item
                + Palette.color(Palette.STATE_ON);
    }

    /** {@code ignore.more} — «…и ещё N». */
    public static String ignoreMore(String count) {
        return Palette.LORE_TEXT + "...and " + Palette.LORE_VAL + count + Palette.LORE_TEXT + " more";
    }

    /** {@code ignore.empty} — список пуст. */
    public static final String IGNORE_EMPTY = Palette.LORE_TEXT + "List is empty";
    /** {@code ignore.mode-white} — режим белого списка. */
    public static final String IGNORE_MODE_WHITE =
            Palette.LORE_TEXT + "Mode" + Palette.LORE_VAL + ": " + Palette.LORE_VAL
                    + Palette.color(Palette.STATE_ON) + "WHITELIST "
                    + Palette.LORE_TEXT + "(Only these)";
    /** Подсказка «открыть меню настройки» в виджете игнора. */
    public static final String IGNORE_HINT_OPEN =
            Palette.hint("LMB", "Open Setup Menu");
    /** Подсказка «добавить блок кликом». */
    public static final String IGNORE_HINT_ADD =
            Palette.hint("Click with Block", "Quick Add");
    /** Подсказка «очистить список». */
    public static final String IGNORE_HINT_CLEAR =
            Palette.hint("RMB", "Quick Clear");

    /** {@code ignore.mode-black} — режим чёрного списка. */
    public static final String IGNORE_MODE_BLACK =
            Palette.LORE_TEXT + "Mode" + Palette.LORE_VAL + ": " + Palette.LORE_VAL
                    + Palette.color(Palette.STATE_OFF) + "BLACKLIST "
                    + Palette.LORE_TEXT + "(Except these)";

    // ==========================================
    // info: иконка сведений о кисти
    // ==========================================

    /** {@code info.no-access} — заголовок «нет доступа» (тон ошибки). */
    public static final String INFO_NO_ACCESS = Palette.bold(Palette.WARN, "Access denied");
    /** {@code info.no-permission} — лора отказа. */
    public static final String INFO_NO_PERMISSION =
            Palette.LORE_TEXT + "You do not have permission to use this.";
    /**
     * {@code info.expand-view} — подсказка «MMB — развернуть лору».
     *
     * <p>Клавиша — <b>белая</b> ({@code LORE_VAL}), действие — серое ({@code LORE_TEXT}):
     * так же читаются все остальные подсказки меню ({@code LORE_VAL} на клавише, {@code LORE_TEXT}
     * на слове действия). Раньше клавиша здесь была жёлтой, а действие белым — единственная
     * подсказка в меню наоборот.</p>
     */
    public static final String INFO_EXPAND_VIEW =
            Palette.LORE_VAL + "MMB" + Palette.LORE_TEXT + " - expand lore";
    /**
     * Подсказка в конце лоры кисти: СКМ обновляет сводку. Живёт здесь, а не в домене —
     * {@code INFO_EXPAND_VIEW} уже описывает СКМ, и две подсказки об одной клавише
     * должны отличаться только словами, но не тоном.
     */
    public static final String INFO_MMB_HINT =
            Palette.LORE_VAL + "MMB" + Palette.LORE_TEXT + " - refresh summary";

    /** Read-only curve diagnostics; no extra GUI slots or actions. */
    public static java.util.List<String> curveDraftSummary(int points, boolean building, int selectedIndex) {
        return java.util.List.of(
                Palette.LORE_TEXT + "Points: " + Palette.LORE_VAL + points
                        + Palette.LORE_TEXT + " | Selected: " + Palette.LORE_VAL + (selectedIndex < 0 ? "none" : selectedIndex + 1),
                Palette.LORE_TEXT + "Building: " + Palette.state(building, building ? "Yes" : "No"),
                Palette.hint("RMB", "Add point; click last point again to build"),
                Palette.hint("LMB", "Select/deselect point; click destination to move"),
                Palette.hint("Shift + click", "Clear all points"));
    }


    // ==========================================
    // editors: заголовки чат-редакторов строк
    // ==========================================

    /** {@code editors.pattern} — заголовок редактора паттерна. */
    public static final String EDITOR_PATTERN = Palette.color(Palette.ACCENT_YELLOW) + "Pattern Editor";
    /** {@code editors.mask} — заголовок редактора маски. */
    public static final String EDITOR_MASK = Palette.color(Palette.ACCENT_YELLOW) + "Mask Editor";
    /** {@code editors.source-mask} — заголовок редактора исходной маски. */
    public static final String EDITOR_SOURCE_MASK = Palette.color(Palette.ACCENT_YELLOW) + "Source Mask";

    // ==========================================
    // scroll: режимы прокрутки (WidgetScroll)
    // ==========================================

    /** {@code scroll.main-name} — сердце режима прокрутки; статус приходит аргументом. */
    public static String scrollMainName(String status) {
        // Тон блока — жёлтый градиент заголовка, а не cyan действия: это параметр, не кнопка.
        return Palette.gradient("Scroll Mode: ", Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT) + status;
    }

    /** {@code scroll.checkbox} — «{@code <ось>: <статус>}». */
    public static String scrollCheckbox(String name, String status) {
        return Palette.gradient(name + ": ", Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT) + status;
    }

    /** {@code scroll.toggle-lore} — подсказка главного переключателя режима скролла. */
    public static final List<String> SCROLL_MAIN_LORE = List.of(CONTROLS_TOGGLE_LMB);

    /** {@code scroll.checkbox-lore} — подсказка включения отдельной оси. */
    public static final List<String> SCROLL_CHECKBOX_LORE = List.of(
            Palette.LORE_TEXT + "Toggle in scroll" + Palette.LORE_VAL + " — " + Palette.LORE_VAL + "LMB");

    /** {@code scroll.radius} — ось «Radius». */
    public static final String SCROLL_RADIUS = "Radius";
    /** {@code scroll.scale} — ось «Scale». */
    public static final String SCROLL_SCALE = "Scale";
    /** {@code scroll.scale-axis} — оси масштаба X/Y/Z. */
    public static final String SCROLL_SCALE_AXIS = "Axis Scale";
    /** Оси размера: отдельная подпись — иначе две разные оси читались одинаково. */
    public static final String SCROLL_SIZE_AXIS = "Size Axis";
    /** {@code scroll.rotation} — ось вращения. */
    public static final String SCROLL_ROTATION = "Rotation";
    /** {@code scroll.buffer-slot} — слот буфера. */
    public static final String SCROLL_BUFFER_SLOT = "Buffer Slot";

    // ==========================================
    // anchor / rotation: виджеты настроек
    // ==========================================

    /** {@code anchor.name} — «Anchor: <режим>». */
    public static String anchorName(String mode) {
        return Palette.gradient("Anchor", Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT)
                + Palette.LORE_VAL + ": " + Palette.LORE_VAL + mode;
    }

    /** {@code anchor.lore-offset} — «Y Offset: <±n>». */
    public static String anchorOffset(String offset) {
        return Palette.LORE_TEXT + "Y Offset" + Palette.LORE_VAL + ": "
                + Palette.LORE_VAL + offset + Palette.LORE_TEXT;
    }

    /**
     * {@code rotation.name} — подписи кнопок вращения.
     *
     * <p>Тон — жёлтый градиент заголовка блока, как у остальных виджетов правой сетки: раньше
     * эти шесть кнопок были единственными с cyan-заголовком, и блок вращения читался как
     * другая секция меню. Градиент лёгкий (тон → светлый дубль), жирность ставит он сам.</p>
     */
    public static String rotationName(String text) {
        return Palette.gradient(text, Palette.BRUSH_SETTINGS_HEADER_YELLOW,
                Palette.BRUSH_SETTINGS_HEADER_YELLOW_LIGHT);
    }

    /** Подпись кнопки вращения «Up». */
    public static final String ROTATION_UP = rotationName("Up");
    /** см. {@link #ROTATION_UP}. */
    public static final String ROTATION_DOWN = rotationName("Down");
    /** см. {@link #ROTATION_UP}. */
    public static final String ROTATION_LEAN_LEFT = rotationName("Lean Left");
    /** см. {@link #ROTATION_UP}. */
    public static final String ROTATION_LEAN_RIGHT = rotationName("Lean Right");
    /** см. {@link #ROTATION_UP}. */
    public static final String ROTATION_TURN_LEFT = rotationName("Turn Left");
    /** см. {@link #ROTATION_UP}. */
    public static final String ROTATION_TURN_RIGHT = rotationName("Turn Right");
}
