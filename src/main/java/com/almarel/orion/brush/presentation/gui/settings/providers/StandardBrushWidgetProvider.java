package com.almarel.orion.brush.presentation.gui.settings.providers;

import com.google.inject.Inject;
import com.almarel.orion.brush.curve.CurveWidthPreview;
import com.sk89q.worldedit.WorldEdit;
import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.capabilities.*;
import com.almarel.orion.brush.data.enums.ScrollAction;
import com.almarel.orion.brush.presentation.gui.settings.BrushSettingsText;
import com.almarel.orion.brush.presentation.gui.settings.UniversalBrushController;
import com.almarel.orion.brush.presentation.gui.settings.widgets.*;
import com.almarel.orion.brush.presentation.gui.settings.widgets.grid.*;
import com.almarel.orion.brush.presentation.gui.api.WidgetProvider;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

public class StandardBrushWidgetProvider implements WidgetProvider {

    private final CurveWidthPreview widths;

    @Inject
    public StandardBrushWidgetProvider(CurveWidthPreview widths) { this.widths = widths; }

    @Override
    public void inject(OrionMenuHolder holder, BrushState state, Player player, UniversalBrushController ubc,
                       DynamicGridBuilder grid, Runnable refreshCallback) {
        drawAxisWidgets(holder, state, ubc);
        drawRotationWidget(holder, state, player, ubc);
        drawAnchorWidget(holder, state, ubc);
        drawScrollCheckboxes(holder, state, refreshCallback);

        // [FIX] Передаем refreshCallback в метод
        injectStandardGrid(holder, state, player, ubc, grid, refreshCallback);
    }

    private void injectStandardGrid(OrionMenuHolder holder, BrushState state, Player player, UniversalBrushController ubc, DynamicGridBuilder grid, Runnable refreshCallback) {
        double maxRadius = WorldEdit.getInstance().getConfiguration().maxBrushRadius;

        if (state instanceof Patternable patterned) {
            for (int index = 0; index < patterned.getPatternSchema().slots().size(); index++) {
                final int patternIndex = index;
                grid.injectLeading(slot -> WidgetMaterial.drawPatternWidget(holder, slot, patterned, patternIndex,
                        event -> ubc.onPatternAction(event, patterned.getPatternSchema().slots().get(patternIndex).key())));
            }
        }
        grid.tryInject(15, Widthable.class, (slot, st) -> WidgetTransform.drawWidthWidget(holder, slot, st, widths.resolve(player, state, st), ubc::onWidthChange, ubc::onWidthReset))
                .tryInject(16, DepthPercentable.class, (slot, st) -> WidgetTransform.drawDepthPercentWidget(holder, slot, st, ubc::onDepthPercentChange))
                .tryInject(16, Sagable.class, (slot, st) -> WidgetTransform.drawSagWidget(holder, slot, st, ubc::onSagPercentChange))
                .tryInject(24, StemLengthable.class, (slot, st) -> WidgetTransform.drawStemLengthWidget(holder, slot, st, ubc::onStemLengthChange))
                .tryInject(25, LianaCountable.class, (slot, st) -> WidgetTransform.drawLianaCountWidget(holder, slot, st, ubc::onLianaCountChange))
                .tryInject(15, Sizeable.class, (slot, st) -> WidgetTransform.drawSizeWidget(holder, slot, st, maxRadius, ubc::onSizeChange))
                .tryInject(15, Scalable.class, (slot, st) -> WidgetTransform.drawGlobalScaleWidget(holder, slot, st, ubc::onGlobalScaleChange))
                .tryInject(16, RotationModeable.class, (slot, st) -> WidgetTransform.drawRotationModeWidget(holder, slot, st, ubc::onRotationModeAction))
                .tryInject(16, AngleModeable.class, (slot, st) -> WidgetTransform.drawAngleToggleWidget(holder, slot, st, ubc::onAngleToggle))
                .tryInject(23, Maskable.class, (slot, st) -> WidgetMaterial.drawMaskWidget(holder, slot, st, ubc::onMaskAction))
                .tryInject(23, SourceMaskable.class, (slot, st) -> WidgetMaterial.drawSourceMaskWidget(holder, slot, st, ubc::onSourceMaskAction))
                .tryInject(24, Hollowable.class, (slot, st) -> WidgetModifiers.drawHollowWidget(holder, slot, st, ubc::onHollowToggle))

                .tryInject(25, Gravityable.class, (slot, st) -> WidgetModifiers.drawGravityWidget(holder, slot, st, ubc::onGravityToggle))
                .tryInject(24, Smoothable.class, (slot, st) -> WidgetModifiers.drawSmoothWidget(holder, slot, st, ubc::onSmoothChange))
                .tryInject(25, Smearable.class, (slot, st) -> WidgetModifiers.drawSmearWidget(holder, slot, st, ubc::onSmearChange))
                .tryInject(32, Rangeable.class, (slot, st) -> WidgetTransform.drawRangeWidget(holder, slot, st, ubc::onRangeChange))
                .tryInject(33, Seedable.class, (slot, st) -> WidgetModifiers.drawSeedWidget(holder, slot, st, ubc::onSeedToggle))
                .tryInject(33, IgnoreListable.class, (slot, st) -> {
                    boolean hasIgnore = st.getIgnoreMaterials() != null && !st.getIgnoreMaterials().isEmpty() && !(st.getIgnoreMaterials().size() == 1 && st.getIgnoreMaterials().contains(Material.AIR));

                    WidgetSelection.drawIgnoreListWidget(holder, slot, st,
                            hasIgnore || st.isIgnoreWhitelist(), buildIgnoreLore(st, hasIgnore),
                            ubc::onIgnoreAddMaterial, ubc::onIgnoreClear, ubc::onIgnoreOpenEditor);
                })
                // [FIXED] Используем WidgetSelection вместо WidgetModifiers
                .tryInject(34, FloodFillable.class, (slot, st) -> WidgetSelection.drawFloodFillWidget(holder, slot, st, () -> refreshCallback.run()));
    }

    private void drawAxisWidgets(OrionMenuHolder holder, BrushState state, UniversalBrushController ubc) {
        if (state instanceof AxisScalable axisScalable) {
            WidgetAxisControl.drawScaleAxisWidget(holder, axisScalable, ubc::onAxisScaleChange);
        }
        if (state instanceof AxisSizeable axisSizeable) {
            WidgetAxisControl.drawSizeAxisWidget(holder, axisSizeable, ubc::onAxisSizeChange);
        }
    }

    private void drawRotationWidget(OrionMenuHolder holder, BrushState state, org.bukkit.entity.Player player, UniversalBrushController ubc) {
        if (state instanceof Rotatable r) {
            WidgetRotationControl.draw(holder, ubc::onAxisRotationChange);
        }
    }

    private void drawAnchorWidget(OrionMenuHolder holder, BrushState state, UniversalBrushController ubc) {
        if (state instanceof Anchorable anchorable) {
            String rawMode = anchorable.getAnchorMode();
            String modeDisplayName = BrushSettingsText.anchorModeName(rawMode);
            boolean isActive = BrushSettingsText.anchorActive(rawMode);

            WidgetAnchor.draw(holder, modeDisplayName, isActive, anchorable.getAnchorOffset(), new WidgetAnchor.AnchorCallback() {
                @Override public void onOffsetChange(int delta) { ubc.onAnchorOffsetChange(delta); }
                @Override public void onModeSwitch() { ubc.onAnchorModeSwitch(); }
            });
        }
    }

    private void drawScrollCheckboxes(OrionMenuHolder holder, BrushState state, Runnable refreshCallback) {
        if (!(state instanceof ScrollActionable scrollState)) return;

        if (state instanceof Sizeable) {
            WidgetScroll.drawCheckbox(holder, 38, GuiWidgetText.SCROLL_RADIUS, ScrollAction.SIZE, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        } else if (state instanceof Scalable) {
            WidgetScroll.drawCheckbox(holder, 38, GuiWidgetText.SCROLL_SCALE, ScrollAction.SCALE, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        }

        // Оси размера и масштаба — разные режимы, значит и подписи разные: раньше обе
        // назывались "Axis Scale", и включённая ось размера читалась как масштаб.
        if (state instanceof AxisScalable) {
            WidgetScroll.drawCheckbox(holder, 39, GuiWidgetText.SCROLL_SCALE_AXIS, ScrollAction.SCALE_AXIS, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        } else if (state instanceof AxisSizeable) {
            WidgetScroll.drawCheckbox(holder, 39, GuiWidgetText.SCROLL_SIZE_AXIS, ScrollAction.SIZE_AXIS, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        }

        if (state instanceof Rotatable) {
            WidgetScroll.drawCheckbox(holder, 40, GuiWidgetText.SCROLL_ROTATION, ScrollAction.ROTATION, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        }

        if (state instanceof Bufferable) {
            WidgetScroll.drawCheckbox(holder, 41, GuiWidgetText.SCROLL_BUFFER_SLOT, ScrollAction.BUFFER_SLOT, scrollState.getActiveScrollActions(), (action) -> toggleScrollAction(scrollState, action, refreshCallback));
        }
    }

    /**
     * Лора фильтра: режим, первые блоки списка и хвост «…и ещё N». Текст — в
     * {@code BrushSettingsText.ignoreLore}, здесь только выборка из состояния.
     */
    private List<String> buildIgnoreLore(IgnoreListable st, boolean hasIgnore) {
        if (!hasIgnore) {
            return BrushSettingsText.ignoreLore(st.isIgnoreWhitelist(), List.of(), 0);
        }
        List<String> materials = st.getIgnoreMaterials().stream()
                .filter(m -> m != Material.AIR)
                .map(m -> m.name().toLowerCase(Locale.ROOT))
                .toList();
        return BrushSettingsText.ignoreLore(st.isIgnoreWhitelist(), materials, st.getIgnoreMaterials().size());
    }

    private void toggleScrollAction(ScrollActionable state, ScrollAction action, Runnable refresh) {
        if (state.getActiveScrollActions() != null) {
            if (state.getActiveScrollActions().contains(action)) {
                state.getActiveScrollActions().remove(action);
            } else {
                state.getActiveScrollActions().add(action);
            }
            refresh.run();
        }
    }
}