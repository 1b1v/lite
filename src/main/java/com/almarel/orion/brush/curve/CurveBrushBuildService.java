package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.api.CurveBrushGenerator;
import com.almarel.orion.brush.data.capabilities.Maskable;
import com.almarel.orion.framework.integration.worldedit.WorldEditSessionResolver;
import com.almarel.orion.framework.message.MessageManager;
import com.almarel.orion.framework.message.OrionMessage;
import com.google.inject.Inject;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.mask.MaskIntersection;
import org.bukkit.entity.Player;

/** Main-thread preparation shared by curve handlers; the executor owns the single worker/history stage. */
public class CurveBrushBuildService {
    private final WorldEditSessionResolver sessions;
    private final CurveBrushExecutor executor;
    private final MessageManager messages;

    @Inject public CurveBrushBuildService(WorldEditSessionResolver sessions, CurveBrushExecutor executor, MessageManager messages) {
        this.sessions = sessions; this.executor = executor; this.messages = messages;
    }

    @FunctionalInterface public interface ParameterParser<P> {
        P parse(ParserContext context) throws Exception;
    }

    /** Caller checks permission; parser validates numeric settings and captures patterns before opening a session. */
    public <P> void build(Player player, CurveDraft draft, Maskable settings,
                         ParameterParser<P> parser, CurveBrushGenerator<P> generator) {
        try {
            var resolved = sessions.resolve(player);
            if (resolved.isEmpty()) return;
            var we = resolved.get();
            ParserContext context = new ParserContext();
            context.setActor(we.wePlayer()); context.setWorld(we.wePlayer().getWorld()); context.setSession(we.session());
            P parameters = parser.parse(context);
            var mask = settings.getMask() == null || settings.getMask().isBlank() ? null
                    : WorldEdit.getInstance().getMaskFactory().parseFromInput(settings.getMask(), context);
            var edit = we.session().createEditSession(we.wePlayer());
            try {
                if (mask != null) edit.setMask(edit.getMask() == null ? mask : new MaskIntersection(edit.getMask(), mask));
            } catch (RuntimeException e) { edit.close(); throw e; }
            executor.execute(player, draft, we.session(), edit, generator, parameters);
            player.closeInventory();
        } catch (Exception e) {
            messages.send(player, OrionMessage.REGION_GEN_ERROR,
                    e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }
}
