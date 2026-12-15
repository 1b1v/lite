package com.almarel.orion.framework.gui.configurationlegacy;

import java.util.ArrayList;
import java.util.List;

/**
 * Центральная палитра цветов для всего GUI.
 * Позволяет менять стиль плагина в одном месте.
 */
public final class Palette {

    // Заголовки
    /**
     * Активная вкладка: та же красная гамма, что у активной вкладки Clipboard
     * ({@code ClipboardBrowserText}). Раньше здесь был ванильный {@code §c§l} — единственный
     * живой сырой код в палитре; теперь вкладка красится градиентом, как остальные заголовки
     * (issue #37).
     */
    public static final String TAB_ACTIVE_START = "#E8322B";
    /** Конец градиента активной вкладки. */
    public static final String TAB_ACTIVE_END = "#FF5F4A";

    // Лор (Описание) — единственные ванильные коды, оставленные осознанно:
    // это базовые LORE_* тона, на которых построена вся лора (значение считается от них).
    public static final String LORE_TEXT = "§7";     // Обычный текст
    public static final String LORE_VAL = "§f";      // Значение переменной (White)
    public static final String LORE_META = "§8";     // Техническая инфа (флаги, id)

    // --- Состояния и предупреждения (hex, не ванильные §a/§c) ---
    // Ванильные §a/§c — самые «дефолтные» цвета Minecraft: на подобранной палитре они
    // выглядят как чужая вставка. Эти два тона — та же семантика (включено/выключено,
    // ошибка/успех), но в палитре плагина; hex, применять через color()/bold().
    //
    // VAL_ON/VAL_OFF остаются: это legacy-коды для старых веток, новое оформление берёт
    // STATE_ON/STATE_OFF. Разница видна глазом: §a ядовито-салатовый, #67C97A — спокойный
    // зелёный (тот же, что у метки [Permanent], поэтому «включено» читается одинаково везде).

    /** Включено/активно: спокойный зелёный вместо ванильного {@code §a}. */
    public static final String STATE_ON = "#67C97A";
    /** Выключено/недоступно: приглушённый кирпичный вместо ванильного {@code §c}. */
    public static final String STATE_OFF = "#E05A4E";
    /** Ошибка/отказ: тот же кирпичный, но отдельным именем — семантика важнее совпадения hex. */
    public static final String WARN = "#E05A4E";
    /** Успех/подтверждение: спокойный зелёный, парный к {@link #WARN}. */
    public static final String OK = "#67C97A";

    /** Включено/выключено готовой строкой: цвет берётся из {@link #STATE_ON}/{@link #STATE_OFF}. */
    public static String state(boolean on, String text) {
        return color(on ? STATE_ON : STATE_OFF) + text;
    }

    // --- Акценты (круг Иттена, четыре базовых цвета) — см. zdocs/code/framework/gui-style.md ---
    // Hex-формат (#RRGGBB): применять через color()/gradient()/bar*/paintBar().
    // *_LIGHT — светлые дубли: конец градиента заголовков и бара.

    public static final String ACCENT_ORANGE = "#FF7A1F";       // Красно-оранжевый: заголовки-содержимое (карточки макросов)
    public static final String ACCENT_YELLOW = "#FFEB4D";       // Чистый жёлтый: бар ▍, тег Shadow, «очень важно»
    public static final String ACCENT_CYAN = "#2FC3FF";         // Сине-голубой: акцент плагина — кнопки действий, тег Global
    public static final String ACCENT_TEAL = "#40E0C0";         // Между голубым и зелёным: команды
    public static final String ACCENT_BLUE = "#4C8DFF";         // Синий: тег Local (бирюзовый слипался с командами)
    public static final String ACCENT_ORANGE_LIGHT = "#FFAE7A"; // Светлый красно-оранжевый: конец градиента
    public static final String ACCENT_YELLOW_LIGHT = "#FFEEAB"; // Светлый жёлтый: конец градиента бара
    public static final String ACCENT_CYAN_LIGHT = "#71E1FF";   // Светлый сине-голубой: конец градиента
    public static final String ACCENT_TEAL_LIGHT = "#96EEDC";   // Светлый бирюзовый: конец градиента

    // Clipboard: управляющие действия отдельно от оранжевого содержимого.
    /**
     * Домен Clipboard, общий буфер: тёплый красный — тот же, что у активной вкладки
     * «FAWE Schems». Один тон на заголовок окна и на кнопку nav-bar, чтобы слот 48 выглядел
     * одинаково в Clipboard и в остальных меню (issue #37).
     */
    public static final String CLIPBOARD_GLOBAL = "#E8322B";
    /** Светлый дубль тона общего буфера — конец градиента заголовка окна. */
    public static final String CLIPBOARD_GLOBAL_LIGHT = "#FF5F4A";

    public static final String CLIPBOARD_ACTION = "#29935C";
    public static final String CLIPBOARD_ACTION_LIGHT = "#5ECB83";
    public static final String CLIPBOARD_DESTRUCTIVE = "#BD2853";
    public static final String CLIPBOARD_DESTRUCTIVE_LIGHT = "#EA5577";

    // --- Провайдеры (происхождение кисти) ---
    // Заголовок карточки красится по источнику кисти (ADR-0028). Тона не ванильные §c/§b/§d:
    // это подобранные hex-цвета того же семейства, насыщеннее и ярче ванильных, с коротким
    // градиентом к светлому дублю. Градиент идёт от насыщенного тона к светлому, но у светлого
    // дубля сохранена насыщенность (не «уходит в белый») — иначе хвост заголовка выцветает
    // и теряется на фоне меню. Не путать с ACCENT_*: это не акценты меню, а «паспорт» состояния.

    public static final String PROVIDER_FAWE = "#EA4A2F";          // FAWE — тёплый красный
    public static final String PROVIDER_FAWE_LIGHT = "#FF7451";    // его светлый дубль (насыщенный)
    public static final String PROVIDER_ARCEON = "#14B6A6";        // Arceon — бирюзово-голубой
    public static final String PROVIDER_ARCEON_LIGHT = "#45E4D0";  // его светлый дубль (насыщенный)
    public static final String PROVIDER_EZEDITS = "#D23FB8";       // EzEdits — пурпурно-розовый
    public static final String PROVIDER_EZEDITS_LIGHT = "#F273DE"; // его светлый дубль (насыщенный)
    public static final String PROVIDER_ORION = "#2E86E8";         // кисти 1b1v (Orion) — чистый голубой
    public static final String PROVIDER_ORION_LIGHT = "#5FB0FF";   // его светлый дубль (насыщенный)

    /** "#RRGGBB" → "§x§R§R§G§G§B§B" — hex-цвет для заголовков, имён и лоры. */
    public static String color(String hex) {
        String digits = hex.startsWith("#") ? hex.substring(1) : hex;
        StringBuilder out = new StringBuilder("§x");
        for (int i = 0; i < digits.length(); i++) {
            out.append('§').append(Character.toUpperCase(digits.charAt(i)));
        }
        return out.toString();
    }

    /**
     * Тёмные дубли акцентов: заголовок инвентаря идёт от акцента к тёмному дублю, а не к светлому.
     * Тёмный конец читается на светло-сером фоне MC-меню, светлый (#71E1FF) на нём сливается
     * (issue #43). Порядок шагов и их яркости — {@code zdocs/code/framework/gui-style.md}.
     */
    public static final String ACCENT_CYAN_DEEP = "#1177C4";      // конец градиента заголовка инвентаря

    // --- Тона заголовков блоков (не бара) ---
    // Бар ▍ везде один и тот же жёлтый (ACCENT_YELLOW → ACCENT_YELLOW_LIGHT). Жёлтый
    // заголовок блока, покрашенный тем же ACCENT_YELLOW, сливался с полоской в одну
    // непрерывную жёлтую линию: глаз не разделял «полоска» и «текст». HEADER_TEXT_YELLOW —
    // то же жёлтое семейство, но темнее и с уходом в золото, поэтому заголовок читается
    // отдельно от бара, оставаясь жёлтым.
    public static final String HEADER_TEXT_YELLOW = "#E8B92A";       // начало градиента общего заголовка
    public static final String HEADER_TEXT_YELLOW_LIGHT = "#FFE382"; // конец: светло-золотой

    /** Более яркий жёлтый заголовок кнопок сетки 3×3 в Brush Settings; бар остаётся ярче. */
    public static final String BRUSH_SETTINGS_HEADER_YELLOW = "#F5D742";
    public static final String BRUSH_SETTINGS_HEADER_YELLOW_LIGHT = "#FFE891";

    public static final String ACCENT_TEAL_DEEP = "#178C79";      // тёмный дубль бирюзового

    // --- Тона заголовков доменов (не бара) ---
    // Оба тона выбраны по тому же правилу, что HEADER_TEXT_YELLOW: заголовок не должен
    // читаться как продолжение жёлтой полоски ▍ и не должен совпадать с тоном действий.

    /**
     * Заголовок карточки каталога block ID — насыщенный зелёный.
     *
     * <p>До правки категории шли {@code HEADER_TEXT_YELLOW}: золотой текст рядом с жёлтым
     * баром сливался в одну линию (глаз не разделял «полоска» и «заголовок»), хотя тон уже
     * уходил в золото. Зелёный — это выбор (категория = «открыть»), он далеко от жёлтого
     * бара и не путается с {@code ACCENT_TEAL}: тот занят командами.</p>
     */
    public static final String HEADER_TEXT_GREEN = "#2E9E44";       // начало: насыщенный зелёный
    public static final String HEADER_TEXT_GREEN_LIGHT = "#5FD473"; // конец: светло-зелёный

    /**
     * Пара «было → станет» в Recolor: салатовый источник и розовая цель.
     *
     * <p>Лора живёт в тултипе — у него почти чёрный фон, поэтому тон выбирается по контрасту
     * <b>к тултипу</b>, а не к серому фону инвентаря: там «приглушённые» тона выцветают и
     * читаются как бледное пятно (владелец: «бледный цвет не подойдёт»).</p>
     *
     * <p>Оба тона яркие и далёкие от жёлтого бара {@code ▍} (#FFEB4D): у салатового 95,
     * у розового 167 (у прежнего золотого было 65 — сливался). Друг от друга — 204, поэтому
     * пара читается без подписи. Не сиреневый: этот тон занят меткой {@code [Buffered]}.</p>
     */
    public static final String HEADER_TEXT_LIME = "#A3E635";        // источник: салатовый
    public static final String HEADER_TEXT_LIME_LIGHT = "#C8FA72";
    public static final String HEADER_TEXT_PINK = "#FF7AC8";        // цель: розовый
    public static final String HEADER_TEXT_PINK_LIGHT = "#FFB3E0";

    // --- Статус карточки ---
    // Метка после имени: без §l и не в тоне заголовка. Цвет — смысл метки, чтобы тип кисти
    // читался не только по слову: жёлтый = временная, зелёный = постоянная, сиреневый = буфер,
    // серый = встроенный пресет. Насыщенность у них умеренная (S 40–73%), поэтому метка
    // не спорит с именем, но и не сливается с серым описанием.

    /** {@code [Default]} — встроенный пресет: нейтральный серый. */
    public static final String CARD_STATUS_DEFAULT = "#B8B8B8";
    /** {@code [Temporary]} — кисть живёт до выхода: жёлтый, тон ближе к «внимание». */
    public static final String CARD_STATUS_TEMP = "#E0AC3C";
    /** {@code [Permanent]} — кисть сохранена: зелёный. */
    public static final String CARD_STATUS_PERM = "#67C97A";
    /** {@code [Buffered]} — кисть привязана к буферу: сиреневый. */
    public static final String CARD_STATUS_BUFFERED = "#A98BF0";

    /**
     * Убирает все legacy-цветовые коды, включая hex-форму {@code §x§R§R§G§G§B§B}.
     *
     * <p>Нужен перед {@link #gradient}: тот красит символ за символом и на готовой строке с
     * кодами выдал бы мусор — коды стали бы «символами» градиента. Заголовки виджетов
     * собираются из подписей с цветом ({@code GuiWidgetText.param*}, {@code Palette.state}),
     * поэтому градиент получает уже очищенный текст, а тон значению задаёт сам градиент.</p>
     */
    public static String stripColor(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '§' && i + 1 < text.length()) {
                // hex-цвет — это §x плюс шесть пар «§R», всего 14 символов.
                i += (text.charAt(i + 1) == 'x' || text.charAt(i + 1) == 'X') ? 14 : 2;
                continue;
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    /**
     * Посимвольный градиент from → to: цвет интерполируется по длине строки,
     * каждый символ жирный ({@code §l} после каждого цвета — так делает пилот command-меню).
     * Заголовки инвентарей идут через {@link #title}, карточки — через
     * {@code BrushListText.cardTitle}.
     */
    public static String gradient(String text, String from, String to) {
        int length = text.length();
        if (length == 0) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < length; i++) {
            double t = (length == 1) ? 0 : (double) i / (length - 1);
            out.append(color(lerpHex(from, to, t))).append("§l").append(text.charAt(i));
        }
        return out.toString();
    }

    /**
     * Заголовок инвентаря: жирный градиент «акцент → тёмный дубль» из трёх шагов
     * ({@link #gradientSteps}). Темнеет, а не светлеет — так читается на фоне меню.
     * Заголовок карточки кисти идёт двухшаговым {@link #gradient} «тон провайдера → светлый дубль».
     */
    public static String title(String text, String accentHex, String deepHex) {
        return gradientSteps(text, accentHex, deepHex, deepHex);
    }

    /**
     * Трёхшаговый градиент: акцент → промежуточный тон → тёмный хвост, жирный.
     * Первая треть текста держит акцент, вторая уходит в промежуточный, последняя — в тёмный;
     * переход воспринимается как «светлый → средний → приглушённый», а не как ровная заливка.
     */
    public static String gradientSteps(String text, String fromHex, String midHex, String toHex) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            double t = (text.length() == 1) ? 0 : (double) i / (text.length() - 1);
            String hex = (t < 0.5)
                    ? lerpHex(fromHex, midHex, t / 0.5)
                    : lerpHex(midHex, toHex, (t - 0.5) / 0.5);
            // §l после каждого цвета: жирность не теряется на границе шагов и не уходит
            // вправо — каждый символ закодирован отдельно.
            out.append(color(hex)).append("§l").append(text.charAt(i));
        }
        return out.toString();
    }

    /**
     * Жирный фрагмент: сначала цвет, затем {@code §l}, затем текст — цвет не сбрасывает
     * жирность, потому что жирность идёт после него.
     *
     * <p>{@code colorCode} принимает три вида записи: готовый legacy-код ({@code §e}),
     * результат {@link #color} и <b>сырой hex</b> ({@code #E05A4E}) — hex прогоняется через
     * {@link #color} сам. Без этой ветки вызов вида {@code bold(WARN, "…")} печатал в игре
     * буквальный текст {@code #E05A4E} вместо цвета: так было в кнопке «Clear session»
     * редактора конструктов, и так же легко ошибиться с любой hex-константой.</p>
     */
    public static String bold(String colorCode, String text) {
        String prefix = colorCode == null ? "" : colorCode;
        if (prefix.startsWith("#")) {
            prefix = color(prefix);
        }
        return prefix + "§l" + text;
    }

    /**
     * Строка-заголовок лоры (визуальная строка 2 после пустой строки имени):
     * подчёркнутый бар ▍ (§n не идёт вправо — сбрасывается §r) + 3 пробела + текст.
     * Текст передаётся уже прокрашенным (см. `BrushListText.cardTitle`).
     */
    public static String barHeader(String accentHex, String text) {
        return color(accentHex) + "§n▍§r   " + ensureBold(text);
    }

    /**
     * Строка-описание лоры: тот же бар, но на 2 пробела правее заголовка —
     * весь текст ниже отступает относительно заголовка.
     */
    public static String barBody(String accentHex, String text) {
        // Внимание: текст без цветового кода клиент рисует дефолтным тёмно-фиолетовым (это
        // цвет лоры в Minecraft, а не наш). §r его не отменяет — строка описания обязана
        // нести §7 (или свой §-код); иначе она «фиолетовая» независимо от бара.
        return color(accentHex) + "§n▍§r     " + text;
    }

    /**
     * Страховка заголовка: {@code §l} после первого цветового кода, если его ещё нет.
     *
     * <p>Жирность задаёт сам текст (градиенты {@link #gradient}/{@link #gradientSteps} ставят
     * {@code §l} на каждый символ), но обычная строка её не несёт — и заголовок терял жирность,
     * как только лору начали собирать вручную, а не градиентом.</p>
     *
     * <p>Цвет заголовка не трогается: тон задаёт домен, а не полоска — заголовок в цвете бара
     * нарушил бы правило «бар и заголовки раздельны по тону». Поэтому заголовок без собственного
     * кода становится просто белым жирным (после {@code §r} цвет и так сброшен в белый).</p>
     */
    private static String ensureBold(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (!text.startsWith("§")) {
            return "§l" + text;
        }
        int reset = text.indexOf("§r");
        int bold = text.indexOf("§l");
        if (bold >= 0 && (reset < 0 || bold < reset)) {
            return text;  // уже жирный до сброса — ничего не делаем
        }
        // §x-цвет занимает 14 символов, обычный §-код — 2.
        int insertAt = text.startsWith("§x") ? 14 : 2;
        insertAt = Math.min(text.length(), insertAt);
        return text.substring(0, insertAt) + "§l" + text.substring(insertAt);
    }

    /** Строка-разделитель: только подчёркнутый бар — колонка не рвётся. */
    public static String bar(String accentHex) {
        return color(accentHex) + "§n▍§r";
    }

    /**
     * Подсказка «клавиша — действие» для command-меню: ключ белый, действие серое
     * (бар добавляет {@link #paintBar}). В Brush List свой двухтоновый вариант —
     * {@code BrushListText.hint}.
     */
    public static String hint(String key, String action) {
        return LORE_VAL + key + LORE_TEXT + " - " + action;
    }

    /**
     * Цвет бара для строки {@code index} из {@code total} — приём «слабый → резкий → слабый»
     * (ease-in → переход → ease-out): до 60% строки тон почти ровный (40% яркости перехода),
     * 60–80% — короткий участок, где проходит остальной переход, дальше снова мягкое доведение.
     * Кривая — кубический Hermite с ограничением наклона (Fritsch–Carlson): монотонная,
     * без выбросов, и плавно входит в резкий участок, поэтому стыков не видно; на концах
     * наклон нулевой — крайние строки получают ровно from и to.
     */
    public static String barTint(String fromHex, String toHex, int index, int total) {
        if (total <= 1) {
            return fromHex;
        }
        double t = Math.min(1.0, Math.max(0.0, index / (double) (total - 1)));
        return lerpHex(fromHex, toHex, BAR_CURVE.at(t));
    }

    /** Узлы кривой бара: доля длины предмета → доля яркости перехода. */
    private static final double[] BAR_KNOTS_T = {0.0, 0.60, 0.80, 1.0};
    private static final double[] BAR_KNOTS_V = {0.0, 0.22, 0.66, 1.0};

    /** Предрасчитанная монотонная кривая бара. */
    private static final HermiteCurve BAR_CURVE = new HermiteCurve(BAR_KNOTS_T, BAR_KNOTS_V);

    /**
     * Кубический Эрмит по узлам с наклонами по Фричу–Карлсону: кривая проходит через узлы,
     * наклоны ограничены так, чтобы не было перелётов и немонотонных участков.
     */
    private static final class HermiteCurve {
        private final double[] x;
        private final double[] y;
        private final double[] m;

        private HermiteCurve(double[] x, double[] y) {
            this.x = x.clone();
            this.y = y.clone();
            this.m = slopes(x, y);
        }

        private double at(double t) {
            if (t <= x[0]) {
                return y[0];
            }
            for (int i = 0; i < x.length - 1; i++) {
                if (t <= x[i + 1]) {
                    double h = x[i + 1] - x[i];
                    double u = (t - x[i]) / h;
                    double u2 = u * u;
                    double u3 = u2 * u;
                    return (2 * u3 - 3 * u2 + 1) * y[i]
                            + (u3 - 2 * u2 + u) * h * m[i]
                            + (-2 * u3 + 3 * u2) * y[i + 1]
                            + (u3 - u2) * h * m[i + 1];
                }
            }
            return y[y.length - 1];
        }

        private static double[] slopes(double[] x, double[] y) {
            int n = x.length;
            double[] d = new double[n - 1];
            for (int i = 0; i < n - 1; i++) {
                d[i] = (y[i + 1] - y[i]) / (x[i + 1] - x[i]);
            }
            double[] m = new double[n];
            m[0] = d[0];
            m[n - 1] = d[n - 2];
            for (int i = 1; i < n - 1; i++) {
                m[i] = (d[i - 1] * d[i] <= 0) ? 0.0 : (d[i - 1] + d[i]) / 2.0;
            }
            // Ограничение Фрича–Карлсона: |m| не больше 3·|d| на каждом отрезке.
            for (int i = 0; i < n - 1; i++) {
                if (d[i] == 0) {
                    m[i] = 0.0;
                    m[i + 1] = 0.0;
                    continue;
                }
                double a = m[i] / d[i];
                double b = m[i + 1] / d[i];
                double s = a * a + b * b;
                if (s > 9.0) {
                    double tau = 3.0 / Math.sqrt(s);
                    m[i] = tau * a * d[i];
                    m[i + 1] = tau * b * d[i];
                }
            }
            return m;
        }
    }

    /**
     * Собирает лору предмета с баром: строка 0 — заголовок (barHeader),
     * null — разделитель (только бар), остальные — описание (barBody).
     * Цвет бара идёт from → to сверху вниз по предмету неровным переходом (barTint).
     */
    public static List<String> paintBar(List<String> contentLines, String fromHex, String toHex) {
        int total = contentLines.size();
        List<String> out = new ArrayList<>(total);
        for (int i = 0; i < total; i++) {
            String line = contentLines.get(i);
            String accent = barTint(fromHex, toHex, i, total);
            if (line == null) {
                out.add(bar(accent));
            } else if (i == 0) {
                out.add(barHeader(accent, line));
            } else {
                out.add(barBody(accent, line));
            }
        }
        return out;
    }

    /**
     * Лора без заголовка: все строки — описание, бар {@code ▍} и отступы есть у каждой.
     *
     * <p>Для кнопок, у которых заголовок живёт в {@code name()}, а лора — только подсказки:
     * nav-bar, «назад», пагинация, контекстное меню, вкладки. Обычный {@link #paintBar}
     * здесь не годится — он считает первую строку заголовком, добавляет ей жирность и
     * заголовочный отступ, и первая подсказка читалась как название кнопки.</p>
     */
    public static List<String> paintBarBody(List<String> lines, String fromHex, String toHex) {
        int total = lines.size();
        List<String> out = new ArrayList<>(total);
        for (int i = 0; i < total; i++) {
            String line = lines.get(i);
            String accent = barTint(fromHex, toHex, i, total);
            out.add(line == null ? bar(accent) : barBody(accent, line));
        }
        return out;
    }

    private static String lerpHex(String fromHex, String toHex, double t) {
        int from = rgb(fromHex);
        int to = rgb(toHex);
        int r = lerp((from >> 16) & 0xFF, (to >> 16) & 0xFF, t);
        int g = lerp((from >> 8) & 0xFF, (to >> 8) & 0xFF, t);
        int b = lerp(from & 0xFF, to & 0xFF, t);
        return String.format("#%02X%02X%02X", r, g, b);
    }

    private static int rgb(String hex) {
        return Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
    }

    private static int lerp(int from, int to, double t) {
        return (int) Math.round(from + (to - from) * t);
    }

}