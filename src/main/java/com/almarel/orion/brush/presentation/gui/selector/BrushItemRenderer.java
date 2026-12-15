package com.almarel.orion.brush.presentation.gui.selector;

import com.google.inject.Inject;
import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.enums.OrionBrushType;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.configurationlegacy.Palette;
import com.almarel.orion.framework.gui.session.GuiSession;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Собирает карточку кисти для Brush List: заголовок и лору.
 *
 * <p>Текст — {@link BrushListText} (ADR-0028: статичные строки в Java, не в yml), цвета —
 * {@link Palette}. Заголовок карточки красится по происхождению кисти, а не одним акцентом:
 * FAWE — красный, Arceon и 1b1v — голубой, EzEdits — розовый.</p>
 */
public class BrushItemRenderer {

    private final BrushDescriptionService descriptionService;

    @Inject
    public BrushItemRenderer(
            BrushDescriptionService descriptionService
    ) {
        this.descriptionService = descriptionService;
    }

    /**
     * @param session         общая GuiSession — нужна только ради isScrollModeEnabled() (домен Clipboard Preview).
     * @param selectorSession selector-специфичная сессия (selectedBrushKey, formulaExpanded).
     */
    public ItemBuilder render(BrushState state, Player player, GuiSession session, BrushSelectorSession selectorSession) {
        // Заголовок карточки живёт в лоре, а не в имени айтема: так работает пилот command-меню.
        // Имя всегда пустое, структура лоры собирается в finalizeBuilder.
        //
        // Отдельной ветки «состояние умеет заголовок» (Headerable) больше нет: заголовок у всех
        // один и тот же — BrushListText.cardText(state), то есть префикс вида плюс имя состояния.
        // Специализированные билдеры ниже остались по другой причине: им нужна своя лора
        // (буфер, формула, точки конструкта), а не свой заголовок.



        return buildUniversalItem(state, selectorSession);
    }

    /**
     * Собирает лору карточки в структуру пилота command-меню:
     * <ol>
     *   <li>строка 0 — заголовок: имя одним тоном провайдера с лёгким градиентом + статус серым;</li>
     *   <li>строки 1+ — первый абзац: параметры кисти из {@link BrushDescriptionService};</li>
     *   <li>{@code null} — разделитель между параметрами и функционалом;</li>
     *   <li>подсказки действий — второй абзац, единственное место их добавления.</li>
     * </ol>
     * Бар {@code ▍} и отступы расставляет {@link Palette#paintBar}; какие строки станут заголовком,
     * определяется позицией, а не типом строки.
     */
    private ItemBuilder finalizeBuilder(BrushState state, String title, List<String> descriptionLines,
                                        BrushSelectorSession selectorSession) {
        List<String> content = new ArrayList<>(descriptionLines.size() + 6);
        content.add(title);
        content.addAll(descriptionLines);
        content.add(null);
        // Подсказки добавляются РОВНО здесь и нигде больше. Когда их клали и билдеры, и этот
        // метод — у CopyPaste блок печатался дважды; когда убрали отсюда — обычные и
        // headerable кисти остались вообще без подсказок.
        content.addAll(BrushListText.controls(state.getSortPriority(), isCopyPasteBrush(state)));

        ItemBuilder builder = new ItemBuilder(state.getTool())
                .name(BrushListText.ITEM_NAME)
                .lore(Palette.paintBar(content, Palette.ACCENT_YELLOW, Palette.ACCENT_YELLOW_LIGHT));

        if (selectorSession.getSelectedBrushKey() != null && selectorSession.getSelectedBrushKey().equals(state.getStorageKey())) {
            builder.glow();
        } else if (state.isPersistent()) {
            builder.glow();
        }

        return builder;
    }

    private boolean isCopyPasteBrush(BrushState state) {
        return state.getBrushType() == OrionBrushType.CP;
    }

    private boolean isDefaultPreset(BrushState state) {
        boolean isDefault = false;
        return isDefault;
    }

    /**
     * Статус карточки: приоритет у пользователя (Вариант B) — как только кисть сделана
     * Permanent, метка Default скрывается, даже если это потомок глобального пресета.
     */
    private String statusLabel(BrushState state) {
        if (state.isPersistent()) {
            return BrushListText.statusPerm();
        }
        return isDefaultPreset(state) ? BrushListText.statusDefault() : BrushListText.statusTemp();
    }

    /**
     * Тон метки статуса — тот же выбор, что и у {@link #statusLabel}, но цветом: пара
     * «слово + тон» собирается в одном месте, чтобы метка не разъехалась с цветом.
     */
    private String statusTone(BrushState state) {
        if (state.isPersistent()) {
            return BrushListText.statusPermTone();
        }
        return isDefaultPreset(state)
                ? BrushListText.statusDefaultTone()
                : BrushListText.statusTempTone();
    }

    private ItemBuilder buildUniversalItem(BrushState state, BrushSelectorSession selectorSession) {
        List<String> lore = new ArrayList<>(descriptionService.getParameters(state, false));
        return finalizeBuilder(state, BrushListText.cardTitle(
                BrushListText.cardText(state),
                state, statusLabel(state), statusTone(state)), lore, selectorSession);
    }



}
