package com.almarel.orion.brush.presentation.gui.selector;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.enums.BrushProvider;
import com.almarel.orion.brush.fawe.data.ArceonBrushState;
import com.almarel.orion.brush.fawe.data.FaweBrushState;
import com.almarel.orion.brush.fawe.data.FaweToolState;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;

import java.util.ArrayList;
import java.util.List;

/**
 * Статичный текст Brush List: заголовок окна, заголовок карточки, её лора и подсказки.
 *
 * <p>Срез issue #37 / ADR-0028: текст рядом с рендером, а не в {@code lang/guibrushlist.yml}.
 * Структура карточки повторяет принятый пилот command-меню:
 * имя айтема пустое ({@link #ITEM_NAME}), визуальная строка 1 тултипа пустая, строка 2 —
 * бар {@code ▍} + заголовок, строки 3+ — бар на два пробела правее + описание.</p>
 */
public final class BrushListText {

    /** Имя айтема пустое: первая строка тултипа остаётся воздухом, заголовок идёт лорой. */
    public static final String ITEM_NAME = " ";

    /** Заголовок окна без фильтра. */
    public static final String TITLE = "Brush List";

    /** Суффикс заголовка для личных кистей. */
    public static final String TITLE_MY = "My";

    /** Суффикс заголовка для глобальных пресетов. */
    public static final String TITLE_PRESETS = "Presets";

    /** Источник кисти неизвестен — нейтральное серое имя. */
    public static final String CARD_UNKNOWN = "Brush Unknown";

    // --- Заголовок меню настроек кисти ---
    // Единственное место, где к имени кисти добавляется слово вида («Brush » или «Tool »).
    // Состояния отдают только имя (getGuiIdentifier) и вид (getDisplayPrefix), склейку делает
    // menuTitle — вызывают его меню настроек, панель вкладок, иконка параметров и карточка
    // селектора. Суффикса « (in your hand)» больше нет — он расходился с карточкой
    // («Sphere Brush») и с заголовком меню («Brush Sphere»).

    /** Слово-префикс имени кисти: в меню, в карточке и в навигации оно всегда первое. */
    public static final String PREFIX = "Brush ";

    /**
     * Заголовок меню настроек — «{@code <префикс><имя>}»: {@code Brush Sphere} или {@code Tool Tree}.
     *
     * <p><b>Единственное место</b>, где имя склеивается с префиксом. Раньше его собирали состояния
     * по-своему (три порядка слов, два разделителя, «Smooth Brush» без префикса), а карточка в
     * селекторе брала имя из третьего метода — отсюда «Brush X» в заголовке и «X Brush» на
     * предмете. Имя и вид кисти приходят из состояния ({@code getGuiIdentifier},
     * {@code getDisplayPrefix}); вид — данные, а не второй словарь в тексте, иначе окно настроек
     * называло инструмент кистью.</p>
     *
     * <p>Принимается состояние, а не строка: так нельзя передать несочетаемые имя и префикс.</p>
     */
    public static String menuTitle(BrushState state) {
        if (state == null) {
            return withPrefix(PREFIX, null);
        }
        return withPrefix(state.getDisplayPrefix(), state.getGuiIdentifier());
    }

    /**
     * Склейка «префикс + имя» — единственное место, где это происходит.
     *
     * <p>Имя, уже несущее свой префикс, второй раз не префиксуется: вызывающие передают сырое имя
     * состояния, но защита остаётся — так в игре не появится {@code Brush Brush Sphere}.</p>
     */
    private static String withPrefix(String prefix, String brushName) {
        String name = (brushName == null || brushName.isEmpty()) ? "Unknown" : brushName;
        String safePrefix = (prefix == null || prefix.isBlank()) ? PREFIX : prefix;
        return name.startsWith(safePrefix) ? name : safePrefix + name;
    }

    // --- Два тона описания (задача #4) ---
    // Первый абзац — параметры кисти, он глуше; второй — функционал/подсказки, светлее.
    // Оба тона тёмные и близкие по яркости: это описание, а не заголовок, яркие цвета запрещены.

    /** Ключ параметра — самый глухой тон описания. */
    public static final String TONE_PARAM_KEY = "#6B6B6B";
    /** Значение параметра — чуть светлее ключа. */
    public static final String TONE_PARAM_VALUE = "#A6A6A6";
    /** Ключ подсказки действия — светлый «активный» тон. */
    public static final String TONE_ACTION_KEY = "#D9D9D9";
    /** Действие подсказки — средний тон, между двумя абзацами. */
    public static final String TONE_ACTION = "#9C9C9C";

    // ==========================================
    // Кнопка формулы (контекстное меню выбранной кисти)
    // ==========================================

    /** Имя кнопки переключения формулы: cyan, жирным, без градиента — это действие, не заголовок. */
    public static String formulaToggleName(boolean expanded) {
        String text = expanded ? "Collapse the formula" : "Expand the formula";
        return Palette.bold(Palette.color(Palette.ACCENT_CYAN), text);
    }

    /**
     * Лора кнопки формулы: заголовок-действие (cyan, жирный), две строки пояснения светлым тоном,
     * разделитель и подсказка LMB.
     */
    public static List<String> formulaToggleLore() {
        java.util.List<String> content = new ArrayList<>(5);
        content.add(Palette.bold(Palette.color(Palette.ACCENT_CYAN), "Formula"));
        content.add(note("The formula will be displayed"));
        content.add(note("fully or compactly"));
        content.add(null);
        content.add(hint("LMB", "Switch it over"));
        return content;
    }

    private BrushListText() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ==========================================
    // Заголовок окна
    // ==========================================

    /**
     * Заголовок инвентаря: {@code Brush List} трёхшаговым жирным градиентом от cyan к тёмному
     * дублю (читается на светло-сером фоне меню), затем фильтр своим цветом и номер страницы.
     */
    public static String menuTitle(String filterSuffix, String filterColorHex, int page) {
        String base = Palette.title(TITLE, Palette.ACCENT_CYAN, Palette.ACCENT_CYAN_DEEP);
        String title = (filterSuffix == null || filterSuffix.isEmpty())
                ? base
                : base + " " + Palette.bold(Palette.color(filterColorHex), filterSuffix);

        return page > 0 ? title + " " + Palette.bold(Palette.LORE_VAL, "(" + (page + 1) + ")") : title;
    }

    // ==========================================
    // Заголовок карточки
    // ==========================================

    /**
     * Заголовок карточки: {@code Brush <имя>} одним тоном провайдера с коротким градиентом
     * к светлому дублю, затем статус — своим цветом по типу кисти и без жирности.
     *
     * <p>Имя кисти приходит готовым: {@code cardText(state)} уже добавил префикс вида
     * ({@code Brush Sphere}, {@code Tool Tree}), поэтому второй {@code Brush } здесь не
     * добавляется — иначе получалось {@code Brush Brush Sphere}.</p>
     *
     * @param cardText готовый текст заголовка без статуса ({@code Brush Sphere}, {@code Brush Crystal},
     *                 {@code Tool Stacker}); пустой → {@code Brush Unknown}
     * @param state    состояние для выбора тона провайдера (может быть {@code null})
     * @param status   метка статуса — текст из {@code status*()} в паре с {@code CARD_STATUS_*};
     *                 может быть пустой
     * @param statusTone hex-тон метки ({@link Palette#CARD_STATUS_DEFAULT},
     *                 {@link Palette#CARD_STATUS_TEMP}, {@link Palette#CARD_STATUS_PERM},
     *                 {@link Palette#CARD_STATUS_BUFFERED}); игнорируется для пустого статуса
     */
    public static String cardTitle(String cardText, BrushState state, String status, String statusTone) {
        String text = (cardText == null || cardText.isEmpty()) ? CARD_UNKNOWN : cardText;

        // gradient уже жирный: §l ставится после цвета каждого символа.
        String body = Palette.gradient(text, providerTone(state), providerLightTone(state));

        // Статус — часть строки, но не часть заголовка: без §l и своим цветом по типу кисти.
        return (status == null || status.isEmpty())
                ? body
                : body + " " + Palette.color(statusTone) + status;
    }

    /**
     * Текст карточки: {@code Brush Sphere} или {@code Tool Tree}. Склейка та же, что у меню, —
     * префикс решает состояние, второго пути нет.
     */
    public static String cardText(BrushState state) {
        if (state == null) {
            return null;
        }
        String name = state.getGuiIdentifier();
        if (name == null || name.isEmpty()) {
            return null;
        }
        return withPrefix(state.getDisplayPrefix(), name);
    }

    /** Базовый тон заголовка по источнику кисти (hex, не legacy-код). */
    public static String providerTone(BrushState state) {
        return switch (resolveProvider(state)) {
            case FAWE -> Palette.PROVIDER_FAWE;
            case EZEDITS -> Palette.PROVIDER_EZEDITS;
            case ARCEON -> Palette.PROVIDER_ARCEON;
            case ORION -> Palette.PROVIDER_ORION;
        };
    }

    /** Светлый дубль базового тона — конец лёгкого градиента заголовка карточки. */
    public static String providerLightTone(BrushState state) {
        return switch (resolveProvider(state)) {
            case FAWE -> Palette.PROVIDER_FAWE_LIGHT;
            case EZEDITS -> Palette.PROVIDER_EZEDITS_LIGHT;
            case ARCEON -> Palette.PROVIDER_ARCEON_LIGHT;
            case ORION -> Palette.PROVIDER_ORION_LIGHT;
        };
    }

    /**
     * Источник кисти. {@code BrushProvider} — публичное поле FAWE/Arceon-состояний, там же
     * лежит источник EzEdits; у собственных кистей 1b1v поле не задано, поэтому сначала
     * проверяется класс, затем значение поля.
     */
    private static BrushProvider resolveProvider(BrushState state) {
        if (state instanceof ArceonBrushState arceon) {
            return arceon.getProvider() == null ? BrushProvider.ARCEON : arceon.getProvider();
        }
        if (state instanceof FaweBrushState fawe) {
            return fawe.getProvider() == null ? BrushProvider.FAWE : fawe.getProvider();
        }
        if (state instanceof FaweToolState tool) {
            return tool.getProvider() == null ? BrushProvider.FAWE : tool.getProvider();
        }
        return BrushProvider.ORION;
    }

    // ==========================================
    // Статусы и значения
    // ==========================================

    // Метки — полными словами: «Perm» понятно только тому, кто уже знает слово
    // «permanent», тогда как «[Permanent]» читается без расшифровки.
    // Цвет метки задаётся отдельно (CARD_STATUS_*), чтобы слово и тон не расходились.

    /** Метка постоянной кисти. */
    public static String statusDefault() {
        return "[Default]";
    }

    /** Метка временной кисти. */
    public static String statusTemp() {
        return "[Temporary]";
    }

    /** Метка постоянной кисти. */
    public static String statusPerm() {
        return "[Permanent]";
    }

    /** Метка кисти, привязанной к буферу. */
    public static String statusBuffered() {
        return "[Buffered]";
    }

    /** Тон метки для статуса {@link #statusDefault()}. */
    public static String statusDefaultTone() {
        return Palette.CARD_STATUS_DEFAULT;
    }

    /** Тон метки для статуса {@link #statusTemp()}. */
    public static String statusTempTone() {
        return Palette.CARD_STATUS_TEMP;
    }

    /** Тон метки для статуса {@link #statusPerm()}. */
    public static String statusPermTone() {
        return Palette.CARD_STATUS_PERM;
    }

    /** Тон метки для статуса {@link #statusBuffered()}. */
    public static String statusBufferedTone() {
        return Palette.CARD_STATUS_BUFFERED;
    }

    public static String valueOn() {
        return "On";
    }

    public static String valueOff() {
        return "Off";
    }

    // ==========================================
    // Первый абзац: параметры кисти (глухой тон)
    // ==========================================

    /** Строка-параметр первого абзаца: ключ глуше значения — {@code Pattern: stone}. */
    public static String parameter(String key, String value) {
        return Palette.color(TONE_PARAM_KEY) + key + ": " + Palette.color(TONE_PARAM_VALUE) + value;
    }

    public static String schematicsInBuffer(String count) {
        return parameter("Schematics in buffer", count);
    }

    public static String scrollMode(String status) {
        return parameter("Scroll Mode", status);
    }

    public static String pointsCount(String count) {
        return parameter("Points", count);
    }

    public static String group(String groupName) {
        return parameter("Group", groupName);
    }

    public static String anchor(String anchorMode) {
        return parameter("Anchor", anchorMode);
    }

    /** Заголовок раскрытой формулы: остаётся частью первого абзаца, поэтому глухой. */
    public static String formulaTitle() {
        return Palette.color(TONE_PARAM_KEY) + "Formula:";
    }

    public static String formulaChunk(String chunk) {
        return Palette.color(TONE_PARAM_VALUE) + chunk;
    }

    // ==========================================
    // Второй абзац: функционал и подсказки (светлее)
    // ==========================================

    /** Строка второго абзаца — обычный текст светлого тона. */
    public static String note(String text) {
        return Palette.color(TONE_ACTION) + text;
    }

    public static String pointEditingMode() {
        return note("Point editing mode");
    }

    public static String expandFormulaHint() {
        return note("(MMB to expand)");
    }

    public static String collapseFormulaHint() {
        return note("(MMB to collapse)");
    }

    /**
     * Подсказки действий: клавиша светлым тоном, действие средним. Бар и отступы
     * расставляет {@link Palette#paintBar}.
     *
     * <p>Третья строка повторяет правило селектора по {@code getSortPriority()}:
     * временная кисть (уровень 1) предлагает сделать постоянной, CopyPaste-кисть — создать
     * буфер, остальные — сделать временной.</p>
     */
    public static List<String> controls(int sortPriority, boolean copyPasteBrush) {
        List<String> lines = new ArrayList<>(6);
        lines.add(hint("LMB", "Equip brush"));
        lines.add(hint("Double LMB", "Move brush"));
        lines.add(hint("Shift+LMB", shiftLeftAction(sortPriority, copyPasteBrush)));
        lines.add(hint("RMB", "Delete brush"));
        lines.add(hint("Shift+RMB", "Open Settings"));
        return lines;
    }

    /** Строка-подсказка второго абзаца: клавиша светлым, действие средним. */
    public static String hint(String key, String action) {
        return Palette.color(TONE_ACTION_KEY) + key + Palette.color(TONE_ACTION) + " - " + action;
    }

    private static String shiftLeftAction(int sortPriority, boolean copyPasteBrush) {
        if (sortPriority == 1) {
            return "Make permanent";
        }
        return copyPasteBrush ? "Create buffer" : "Make temporary";
    }

}
