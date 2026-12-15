package com.almarel.orion.brush.fawe.processors.fawe;

import com.google.inject.Inject;
import com.fastasyncworldedit.core.command.tool.brush.SplatterBrush;
import com.sk89q.worldedit.command.tool.brush.Brush;
import com.sk89q.worldedit.entity.Player;
import com.almarel.orion.brush.fawe.builtins.AbstractBrushProcessor;
import com.almarel.orion.brush.fawe.builtins.FaweParserService;
import com.almarel.orion.framework.data.OrionPermissions;

/**
 * Кисть FAWE {@code //brush splatter} — «кляксы» паттерна на поверхности.
 * Грамматика повторяет нативную команду FAWE (BrushCommands.splatterBrush, 2.16.0):
 * {@code splatter <pattern> [radius=5] [points=1] [recursion=5] [solid=true]}.
 * Четвёртый аргумент — позиционный булев флаг {@code solid}: {@code true} применяет
 * паттерн на каждое зерно целиком, иначе — на каждый блок; иное значение даёт
 * дефолт {@code true}. В конструкторе {@link SplatterBrush} {@code recursion}
 * передаётся вторым параметром (в FAWE он хранится в поле {@code recursion}).
 */
public class SplatterBrushProcessor extends AbstractBrushProcessor {

    @Inject
    public SplatterBrushProcessor(FaweParserService parserService) {
        super(OrionPermissions.FAWE_BRUSH_SPLATTER, parserService);
    }

    @Override
    protected Brush createBrush(Player player, ParsingResult result) {
        int points = result.getIntArg(2, 1);
        int recursion = result.getIntArg(3, 5);
        boolean solid = !"false".equalsIgnoreCase(result.getArg(4));
        return new SplatterBrush(points, recursion, solid);
    }
}
