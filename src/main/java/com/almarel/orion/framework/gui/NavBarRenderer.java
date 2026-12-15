package com.almarel.orion.framework.gui;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.state.BrushStateManager;
import com.almarel.orion.framework.data.OrionPermissions;
import com.almarel.orion.framework.gui.common.GuiItemService;
import com.almarel.orion.framework.gui.common.GuiWidgetText;
import com.almarel.orion.framework.gui.common.GuiItemService.ItemBuilder;
import com.almarel.orion.framework.gui.common.GuiMenuButton;
import com.almarel.orion.framework.gui.common.OrionMenuHolder;
import com.almarel.orion.framework.gui.data.GuiLayout;
import com.almarel.orion.framework.gui.data.enums.MenuType;
import com.almarel.orion.framework.gui.session.GuiStateManager;
import com.google.inject.Inject;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;


public class NavBarRenderer {

    private final GuiWindowManager guiWindowManager;
    private final BrushStateManager stateManager;
    private final GuiStateManager sessionManager;

    private final ItemStack glassPane;

    @Inject
    public NavBarRenderer(GuiStateManager sessionManager,
                          GuiWindowManager guiWindowManager,
                          BrushStateManager stateManager) {
        this.guiWindowManager = guiWindowManager;
        this.stateManager = stateManager;
        this.sessionManager = sessionManager;
        this.glassPane = new GuiItemService.ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build();
    }

    /**
     * Точка входа: оркестрация отрисовки панели навигации.
     */
    public void draw(Inventory menu, Player player, MenuType currentMenu) {
        draw(menu, player, currentMenu, false);
    }

    /**
     * То же, но левая кнопка (слот 48) принадлежит меню: рендерер её не трогает вовсе.
     *
     * <p>Нужно Clipboard: его левая кнопка — переключатель контекста буфера, и текст у неё
     * свой (какой буфер открыт). Раньше это было «здесь не нарисовали, нарисуем в другом
     * файле»: {@code ClipboardBrowserMenu} вызывал этот метод, а слот 48 заполнял
     * {@code ClipboardBufferView} ПОЗЖЕ — из кода не читалось, что слот принадлежит clipboard,
     * и порядок вызовов был единственной защитой (issue #37, замечание 1.3). Теперь это
     * часть контракта метода.</p>
     *
     * @param overridesLeftSlot true — слот 48 остаётся меню (сюда оно кладёт свою кнопку)
     */
    public void draw(Inventory menu, Player player, MenuType currentMenu, boolean overridesLeftSlot) {
        if (!(menu.getHolder() instanceof OrionMenuHolder holder)) return;

        if (currentMenu != MenuType.CLIPBOARD) {
            fillBackground(menu);

        }

        drawToolsButton(holder, player, currentMenu);

    }

    /**
     * То же с явным «куда ведёт центральная кнопка».
     *
     * <p>Без переопределения центральная кнопка выводится из {@code currentMenu}: в настройках
     * кисти она ведёт в список, и это верно для самого меню настроек. Но у него есть подменю —
     * макросы кисти, — которые рисуются тоже как {@code SETTINGS}: там кнопка «ведёт в список»
     * на деле возвращала в настройки, из которых игрок только что пришёл. Теперь меню говорит,
     * куда кнопка ведёт, и в подменю это {@link MenuType#LIST}.</p>
     *
     * @param centerTarget куда ведёт кнопка 49 вместо вывода из {@code currentMenu}
     */
    public void draw(Inventory menu, Player player, MenuType currentMenu, boolean overridesLeftSlot,
                     MenuType centerTarget) {
        if (centerTarget == null) {
            draw(menu, player, currentMenu, overridesLeftSlot);
            return;
        }
        if (!(menu.getHolder() instanceof OrionMenuHolder holder)) return;

        if (currentMenu != MenuType.CLIPBOARD) {
            fillBackground(menu);

        }

        drawToolsButton(holder, player, currentMenu, centerTarget);

    }

    private void fillBackground(Inventory menu) {
        for (int i = GuiLayout.NAV_BAR_START; i < GuiLayout.ROWS_6; i++) {
            menu.setItem(i, glassPane);
        }
    }

    // ========================================================================
    // COMMANDS BUTTON
    // ========================================================================

    private void drawCommandsButton(OrionMenuHolder holder, Player player, MenuType currentMenu) {
        boolean isActive = (currentMenu == MenuType.COMMANDS);
        ItemStack item = createCommandsItem(isActive);

        holder.addButton(GuiLayout.SLOT_NAV_NEXT, new GuiMenuButton(item, event -> {
            if (!isActive) {
                guiWindowManager.openCommandsMenu(player);
            }
        }));
    }

    /**
     * Кнопка команд: заголовок, описание — и в открытом меню, и вне его.
     *
     * <p>Раньше активное состояние дописывало строку {@code Current menu} — единственная из
     * трёх кнопок nav-bar становилась выше остальных, а подпись была только у неё
     * (issue #37, замечания 2–3). Теперь состояние показывает только glow.</p>
     */
    private ItemStack createCommandsItem(boolean isActive) {
        var builder = new ItemBuilder(Material.NAME_TAG)
                .name(GuiWidgetText.NAV_ITEM_NAME)
                .lore(GuiWidgetText.navLore(GuiWidgetText.NAV_COMMANDS_TITLE,
                        GuiWidgetText.NAV_COMMANDS_HINT));

        if (isActive) {
            builder.glow();
        }

        return buildSanitizedItem(builder);
    }

    // ========================================================================

    // ========================================================================
    // TOOLS BUTTON (DISPATCHER & MODES)
    // ========================================================================

    private void drawToolsButton(OrionMenuHolder holder, Player player, MenuType currentMenu) {
        drawToolsButton(holder, player, currentMenu, null);
    }

    private void drawToolsButton(OrionMenuHolder holder, Player player, MenuType currentMenu,
                                 MenuType centerTarget) {
        BrushVisualContext context = resolveBrushContext(player);

        if (centerTarget != null) {
            drawButtonForTarget(holder, player, context, centerTarget);
            return;
        }

        switch (currentMenu) {
            case LIST -> drawButtonForListMenu(holder, player, context);
            case SETTINGS -> drawButtonForSettingsMenu(holder, player, context);
            case CLIPBOARD, COMMANDS, RECOLOR -> drawButtonForOtherMenus(holder, player, context);
        }
    }

    private void drawButtonForListMenu(OrionMenuHolder holder, Player player, BrushVisualContext context) {
        // Имя кисти уже в заголовке («Brush Tree»), поэтому второй строки с ним больше нет:
        // первая кнопка списка всегда той же высоты, что остальные две.
        String hint = context.hasBrush()
                ? GuiWidgetText.NAV_SETTINGS_HINT
                : GuiWidgetText.NAV_LIST_HINT;
        var builder = new ItemBuilder(Material.NAME_TAG)
                .name(GuiWidgetText.NAV_ITEM_NAME)
                .lore(GuiWidgetText.navLore(GuiWidgetText.navListName(), hint))
                .glow();

        holder.addButton(GuiLayout.SLOT_NAV_CENTER, new GuiMenuButton(buildSanitizedItem(builder), event -> {
            if (context.hasBrush()) {
                guiWindowManager.openBrushSettings(player);
            } else {
                guiWindowManager.openBrushSelector(player);
            }
        }));
    }

    private void drawButtonForSettingsMenu(OrionMenuHolder holder, Player player, BrushVisualContext context) {
        var builder = new ItemBuilder(context.icon())
                .name(GuiWidgetText.NAV_ITEM_NAME)
                .lore(GuiWidgetText.navLore(context.title(), GuiWidgetText.NAV_LIST_HINT))
                .glow();

        holder.addButton(GuiLayout.SLOT_NAV_CENTER, new GuiMenuButton(buildSanitizedItem(builder), event -> {
            guiWindowManager.openBrushSelector(player);
        }));
    }

    private void drawButtonForOtherMenus(OrionMenuHolder holder, Player player, BrushVisualContext context) {
        MenuType target = sessionManager.getSession(player).getLastToolsMenuType();
        drawButtonForTarget(holder, player, context, target);
    }

    /** Центральная кнопка по явной цели: {@code SETTINGS} — настройки, иначе список кистей. */
    private void drawButtonForTarget(OrionMenuHolder holder, Player player,
                                     BrushVisualContext context, MenuType target) {
        if (target == MenuType.SETTINGS && !context.hasBrush()) {
            target = MenuType.LIST;
        }

        boolean toSettings = target == MenuType.SETTINGS;
        String title = toSettings ? context.title() : GuiWidgetText.navListName();
        String hint = toSettings ? GuiWidgetText.NAV_SETTINGS_HINT : GuiWidgetText.NAV_LIST_HINT;
        var builder = new ItemBuilder(toSettings ? context.icon() : Material.NAME_TAG)
                .name(GuiWidgetText.NAV_ITEM_NAME)
                .lore(GuiWidgetText.navLore(title, hint));

        holder.addButton(GuiLayout.SLOT_NAV_CENTER, new GuiMenuButton(buildSanitizedItem(builder), event -> {
            if (toSettings) {
                guiWindowManager.openBrushSettings(player);
            } else {
                guiWindowManager.openBrushSelector(player);
            }
        }));
    }

    // ========================================================================
    // CONTEXT & ITEM FACTORY HELPERS
    // ========================================================================

    private BrushVisualContext resolveBrushContext(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) {
            return new BrushVisualContext(false, Material.BARRIER, GuiWidgetText.navSettingsName(null));
        }

        // [REFACTOR] Получаем активный стейт одним вызовом (O(1))
        BrushState state = stateManager.resolveActiveState(player, hand.getType());
        if (state == null) {
            return new BrushVisualContext(false, Material.BARRIER, GuiWidgetText.navSettingsName(null));
        }

        // Имя кисти решает состояние, строку «<имя> Settings» — GuiWidgetText: захардкоженного
        // «Unknown» здесь больше нет, пустое имя обрабатывается в одном месте.
        return new BrushVisualContext(true, hand.getType(), GuiWidgetText.navSettingsName(state));
    }

    private ItemStack buildSanitizedItem(ItemBuilder builder) {
        ItemStack item = builder.build();
        GuiItemService.hideAttributes(item);
        return item;
    }

    /**
     * DTO для изоляции визуальных свойств активной кисти в руке игрока.
     */
    private record BrushVisualContext(boolean hasBrush, Material icon, String title) {}
}