package com.almarel.orion.brush.fawe.data;

import com.almarel.orion.brush.data.BaseBrushState;
import com.almarel.orion.brush.data.enums.BrushProvider;
import com.almarel.orion.brush.data.enums.OrionBrushType;
import com.almarel.orion.brush.fawe.util.BrushFormatter;
import com.almarel.orion.brush.presentation.parsing.FaweCommandBuilder;
import org.bukkit.Material;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class FaweToolState extends BaseBrushState {

    private BrushProvider provider = BrushProvider.FAWE;
    private String toolType = "unknown";
    private String[] commandArgs;
    private String mainCommandLabel;

    // Sync-бухгалтерия: что было реально применено к живому FAWE-объекту в прошлый раз.
    // Не часть пользовательских настроек — поэтому transient и не экспонируется через Lombok-геттер/сеттер.
    @Getter(lombok.AccessLevel.NONE)
    @Setter(lombok.AccessLevel.NONE)
    private transient String lastAppliedCommandString;

    public FaweToolState(Material tool, String mainCommandLabel, String toolType, String[] args) {
        super(tool);
        this.mainCommandLabel = mainCommandLabel;
        this.toolType = toolType;
        this.commandArgs = args;
    }

    // ==========================================
    // MANUAL METHODS (Custom Logic & Overrides)
    // ==========================================

    public String getFullCommandString() {
        return new FaweCommandBuilder(mainCommandLabel)
                .withAlias(toolType)
                .withArgs(commandArgs)
                .build();
    }

    @Override
    public boolean needsRecreationOnDesync() {
        String current = getFullCommandString();
        boolean desynced = !java.util.Objects.equals(current, lastAppliedCommandString);
        if (desynced) {
            lastAppliedCommandString = current;
        }
        return desynced;
    }

    @Override
    public OrionBrushType getBrushType() {
        return OrionBrushType.FAWE;
    }

    /**
     * Имя инструмента без префикса и без запасного «FAWE Tool»: пустой или {@code unknown} тип
     * даёт {@code Unknown}, остальное — капитализированный тип.
     *
     * <p>Раньше у одного объекта было три имени: {@code getMenuTitle} → {@code Tool Tree},
     * {@code getGuiIdentifier} → {@code Tree} (или {@code FAWE Tool}), а окно настроек всё равно
     * показывало {@code Brush Tree}, потому что префикс знал только первый метод.</p>
     */
    @Override
    public String getGuiIdentifier() {
        return toolName();
    }

    /** Инструмент — не кисть: перед именем идёт слово {@code Tool}, а не {@code Brush}. */
    @Override
    public String getDisplayPrefix() {
        return "Tool ";
    }

    private String toolName() {
        if (toolType == null || toolType.isBlank() || toolType.equalsIgnoreCase("unknown")) {
            return "Unknown";
        }
        return BrushFormatter.capitalize(toolType);
    }
}