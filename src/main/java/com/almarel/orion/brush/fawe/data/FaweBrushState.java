package com.almarel.orion.brush.fawe.data;

import com.almarel.orion.brush.data.pattern.BrushPatterns;
import com.almarel.orion.brush.data.pattern.PatternSchema;

import com.almarel.orion.brush.data.BaseBrushState;
import com.almarel.orion.brush.data.capabilities.*;
import com.almarel.orion.brush.data.enums.BrushProvider;
import com.almarel.orion.brush.data.enums.OrionBrushType;
import com.almarel.orion.brush.data.enums.ScrollAction;
import com.almarel.orion.brush.fawe.util.BrushFormatter;
import com.almarel.orion.brush.presentation.parsing.FaweCommandBuilder;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.*;

@Getter
@Setter
@NoArgsConstructor
public class FaweBrushState extends BaseBrushState implements Sizeable, Patternable, Maskable, SourceMaskable,
        Rangeable, ScrollActionable {

    public BrushProvider provider = BrushProvider.FAWE;
    public String[] commandArgs;
    public String mainCommandLabel;

    // --- Async Thread-Safety ---
    public transient float lastYaw = 0.0f;
    public transient float lastPitch = 0.0f;

    public String faweBrushName = "unknown";
    public double size = 5;
    @Setter(lombok.AccessLevel.NONE)
    private BrushPatterns patterns = new BrushPatterns();
    public String mask;
    public String sourceMask;
    public int range = -1;
    public Map<String, Object> flags = new HashMap<>();

    // --- Scroll Fields ---
    public ScrollAction currentScrollAction = ScrollAction.SIZE;
    public Set<ScrollAction> activeScrollActions = EnumSet.noneOf(ScrollAction.class);

    public FaweBrushState(Material tool, String mainCommandLabel, String[] args) {
        super(tool);
        this.mainCommandLabel = mainCommandLabel;
        this.commandArgs = args;
        this.size = 5;
    }

    // ==========================================
    // MANUAL METHODS (Custom Logic & Overrides)
    // ==========================================

    public void clearCommandArgs() {
        this.commandArgs = null;
    }

    public void addFlag(String key, Object value) {
        this.flags.put(key, value);
    }

    public String getFullCommandString() {
        return new FaweCommandBuilder(mainCommandLabel)
                .withAlias(faweBrushName != null ? faweBrushName : "sphere")
                .withArgs(commandArgs)
                .build();
    }

    @Override public PatternSchema getPatternSchema() {
        // Native brushes consuming fill must never receive null after a GUI reset.
        // Copypaste is different: no override means use the clipboard's own blocks.
        return "copypaste".equals(faweBrushName) || "cp".equals(faweBrushName) || "copypasta".equals(faweBrushName)
                ? PatternSchema.OPTIONAL_SINGLE : PatternSchema.SINGLE;
    }

    @Override
    public OrionBrushType getBrushType() {
        return OrionBrushType.FAWE;
    }

    public boolean isStateDesynced() {
        if (commandArgs == null || commandArgs.length == 0) return true;

        String newCommand = getFullCommandString();
        String oldCommand = new FaweCommandBuilder(mainCommandLabel)
                .withAlias(faweBrushName)
                .withArgs(commandArgs)
                .build();

        return !newCommand.equalsIgnoreCase(oldCommand);
    }

    public void markAsSynced() {
        String[] parts = getFullCommandString().split("\\s+");
        if (parts.length > 2) {
            this.commandArgs = java.util.Arrays.copyOfRange(parts, 2, parts.length);
        }
    }

    @Override
    public void cachePlayerOrientation(Player player) {
        Location loc = player.getLocation();
        this.lastYaw = loc.getYaw();
        this.lastPitch = loc.getPitch();
    }

    @Override
    public String getGuiIdentifier() {
        if (faweBrushName == null || faweBrushName.equalsIgnoreCase("unknown")) return "FAWE";
        return BrushFormatter.capitalize(faweBrushName);
    }

    @Override
    public boolean needsRecreationOnDesync() {
        if (isStateDesynced()) {
            markAsSynced();
            return true;
        }
        return false;
    }
}