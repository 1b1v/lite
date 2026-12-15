package com.almarel.orion.brush.fawe.processors.fawe;

import com.google.inject.Inject;
import com.fastasyncworldedit.core.command.tool.brush.CopyPastaBrush;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.command.tool.BrushTool;
import com.sk89q.worldedit.command.tool.brush.Brush;
import com.sk89q.worldedit.entity.Player;
import com.almarel.orion.brush.fawe.builtins.AbstractBrushProcessor;
import com.almarel.orion.brush.fawe.builtins.FaweParserService;
import com.almarel.orion.framework.data.OrionPermissions;

/**
 * Кисть FAWE {@code //brush copypaste} — ЛКМ копирует объект, ПКМ вставляет.
 * Грамматика повторяет нативную команду FAWE (BrushCommands.copy, 2.16.0):
 * {@code copypaste [radius=5] [-r] [-a]}. Флаги: {@code -r} — случайный поворот
 * при вставке, {@code -a} — поворот по взгляду. Паттерна у кисти нет: первый
 * аргумент — радиус (precedent — {@code ExtinguishBrushProcessor}).
 * <p>
 * В Pro алиасы {@code copypaste|cp|copypasta} заслоняет своя кисть CopyPaste
 * (CopyPasteBrushCommand), в Lite этот процессор — единственный бэкенд кисти
 * (ADR-0030).
 */
public class CopyPastaBrushProcessor extends AbstractBrushProcessor {

    @Inject
    public CopyPastaBrushProcessor(FaweParserService parserService) {
        super(OrionPermissions.FAWE_BRUSH_COPY, parserService);
    }

    @Override
    protected Brush createBrush(Player player, ParsingResult result) {
        LocalSession session = WorldEdit.getInstance().getSessionManager().get(player);
        return new CopyPastaBrush(player, session, result.hasFlag("-r"), result.hasFlag("-a"));
    }

    @Override
    protected void applySettings(BrushTool tool, ParsingResult result) {
        // У кисти нет паттерна: args[0] — радиус (дефолт 5, как в FAWE).
        tool.setSize(parserService.parseRadius(result.getArg(0), 5));
    }
}
