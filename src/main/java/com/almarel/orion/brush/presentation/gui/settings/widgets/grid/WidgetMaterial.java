package com.almarel.orion.brush.presentation.gui.settings.widgets.grid;

import com.almarel.orion.brush.data.capabilities.*;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.widgets.WidgetControls;
import org.bukkit.Material;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.brush.presentation.gui.settings.BrushSettingsText;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import org.bukkit.event.inventory.ClickType;
import java.util.Objects;


public class WidgetMaterial {

    public static void drawPatternWidget(OrionMenuHolder holder, int slot, Patternable state,
                                        int index, WidgetControls.ActionCallback callback) {
        var definition = state.getPatternSchema().slots().get(index);
        String expression = state.getPattern(definition.key());
        var builder = new ItemBuilder(Material.GRASS_BLOCK)
                .name(BrushSettingsText.ITEM_NAME)
                .lore(WidgetControls.widgetLore(
                    BrushSettingsText.patternLore(
                        index, definition, expression)));
        if (!Objects.equals(expression, definition.defaultExpression())) builder.glow();
        holder.addButton(slot, new GuiMenuButton(builder.build(), event -> {
            var click = event.getClick();
            if (click.isLeftClick() || click.isRightClick() || click == ClickType.MIDDLE) {
                callback.onAction(event);
            }
        }));
    }

    public static void drawMaskWidget(OrionMenuHolder holder, int slot, Maskable state,
                                     WidgetControls.ActionCallback callback) {
        WidgetControls.drawTextControl(holder, slot, Material.PAPER, state.getMask(), null,
                (val) -> GuiWidgetText.paramMask(val == null || val.isEmpty() ? GuiWidgetText.VALUE_NONE : val),
                callback);
    }

    public static void drawSourceMaskWidget(OrionMenuHolder holder, int slot, SourceMaskable state,
                                           WidgetControls.ActionCallback callback) {
        WidgetControls.drawTextControl(holder, slot, Material.MAP, state.getSourceMask(), null,
                (val) -> GuiWidgetText.paramSourceMask(
                        val == null || val.isEmpty() ? GuiWidgetText.VALUE_NONE : val),
                callback);
    }
}
