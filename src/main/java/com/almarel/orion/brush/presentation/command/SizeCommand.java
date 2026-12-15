package com.almarel.orion.brush.presentation.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.almarel.orion.framework.command.AbstractCommand;
import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.capabilities.Sizeable;
import com.almarel.orion.brush.fawe.data.FaweBrushState;
import com.almarel.orion.brush.state.BrushStateManager;
import com.almarel.orion.framework.command.infrastructure.FaweSuggestionProvider;
import com.almarel.orion.brush.fawe.FaweIntegrationService;
import com.almarel.orion.framework.message.MessageManager;
import com.almarel.orion.framework.message.OrionMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Singleton
public class SizeCommand extends AbstractCommand {

    private final BrushStateManager brushStateManager;
    private final FaweIntegrationService faweIntegrationService;
    private final MessageManager messageManager; // [NEW]

    private static final String FAWE_SIZE_PERMISSION = "worldedit.brush.options.size";
    private static final List<String> COMMANDS = List.of("/size", "/sz", "//sz", "/radius");

    @Inject
    public SizeCommand(BrushStateManager brushStateManager,
                       FaweSuggestionProvider faweSuggestionProvider,
                       FaweIntegrationService faweIntegrationService,
                       MessageManager messageManager) { // [NEW]
        super(faweSuggestionProvider);
        this.brushStateManager = brushStateManager;
        this.faweIntegrationService = faweIntegrationService;
        this.messageManager = messageManager; // [NEW]
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull Player player, @NotNull String label, @NotNull String[] args) {
        return delegateToFawe(player, args, "/size");
    }

    @Override
    public boolean process(@NotNull Player player, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1) {
            return false;
        }

        Double size = parseSize(args[0]);
        if (size == null || !Double.isFinite(size)) {
            return false;
        }

        Material tool = getValidToolMaterial(player);
        if (tool == null) {
            return false;
        }

        BrushState state = brushStateManager.resolveActiveState(player, tool);
        if (state == null) {
            return false;
        }

        return applyBrushSize(player, label, state, size);
    }

    private Double parseSize(String raw) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Material getValidToolMaterial(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR || item.getType().isBlock()) {
            return null;
        }
        return item.getType();
    }

    private boolean applyBrushSize(Player player, String label, BrushState state, double size) {
        if (state instanceof FaweBrushState faweState) {
            return applyFaweBrushSize(player, label, faweState, size);
        }

        boolean updated = updateSizeableState(state, size);
        notifySizeResult(player, updated, size);
        return true;
    }

    private boolean applyFaweBrushSize(Player player, String label, FaweBrushState state, double size) {
        if (!player.hasPermission(FAWE_SIZE_PERMISSION)) {
            // Нативный /size сам покажет FAWE-отказ; Orion-only алиасы не должны стать unknown.
            if ("/size".equalsIgnoreCase(label)) {
                return false;
            }
            messageManager.send(player, OrionMessage.CMD_NO_PERM);
            return true;
        }

        // FAWE принимает для /size целое число и проверяет индивидуальный лимит игрока.
        if (!Double.isFinite(size) || size != Math.rint(size)
                || size < Integer.MIN_VALUE || size > Integer.MAX_VALUE) {
            return false;
        }
        try {
            WorldEdit.getInstance().checkMaxBrushRadius(size, BukkitAdapter.adapt(player));
        } catch (RuntimeException rejectedByFawe) {
            return false;
        }

        int faweSize = (int) size;
        if (!faweIntegrationService.setBrushSize(player, state.getTool(), faweSize)) {
            return false;
        }

        state.setSize(faweSize);
        messageManager.send(player, OrionMessage.BRUSH_SIZE_SET, formatSize(faweSize));
        return true;
    }

    private boolean updateSizeableState(BrushState state, double size) {
        if (state instanceof Sizeable sizeable) {
            sizeable.setSize(size);
            return true;
        }
        return false;
    }

    private String formatSize(double size) {
        return BigDecimal.valueOf(size).stripTrailingZeros().toPlainString();
    }

    private void notifySizeResult(Player player, boolean updated, double size) {
        if (updated) {
            messageManager.send(player, OrionMessage.BRUSH_SIZE_SET, formatSize(size));
        } else {
            messageManager.send(player, OrionMessage.BRUSH_NO_SIZE);
        }
    }

    @Override
    public @NotNull Collection<String> getCommands() {
        return COMMANDS;
    }
}