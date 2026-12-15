package com.almarel.orion.brush.fawe.processors.fawe;

import com.google.inject.Inject;
import com.fastasyncworldedit.core.command.tool.brush.ScatterBrush;
import com.fastasyncworldedit.core.command.tool.brush.ScatterOverlayBrush;
import com.sk89q.worldedit.command.tool.brush.Brush;
import com.sk89q.worldedit.entity.Player;
import com.almarel.orion.brush.fawe.builtins.AbstractBrushProcessor;
import com.almarel.orion.brush.fawe.builtins.FaweParserService;
import com.almarel.orion.framework.data.OrionPermissions;

/**
 * Кисть FAWE {@code //brush scatter} — рассыпает паттерн случайными точками по поверхности.
 * Грамматика повторяет нативную команду FAWE (BrushCommands.scatterBrush, 2.16.0):
 * {@code scatter <pattern> [radius=5] [points=5] [distance=1] [-o]}.
 * Флаг {@code -o} переключает на {@link ScatterOverlayBrush} (вставка блока поверх поверхности).
 */
public class ScatterBrushProcessor extends AbstractBrushProcessor {

    @Inject
    public ScatterBrushProcessor(FaweParserService parserService) {
        super(OrionPermissions.FAWE_BRUSH_SCATTER, parserService);
    }

    @Override
    protected Brush createBrush(Player player, ParsingResult result) {
        int points = result.getIntArg(2, 5);
        int distance = result.getIntArg(3, 1);

        if (result.hasFlag("-o")) {
            return new ScatterOverlayBrush(points, distance);
        }
        return new ScatterBrush(points, distance);
    }
}
