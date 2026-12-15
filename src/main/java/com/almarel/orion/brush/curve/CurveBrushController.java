package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.input.InteractionService;
import com.almarel.orion.brush.input.PointTargetingService;
import com.almarel.orion.brush.input.RepeatClickGuard;
import com.almarel.orion.framework.message.MessageManager;
import com.almarel.orion.framework.message.OrionMessage;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** Shared point interaction policy. Geometry and generators have no knowledge of these gestures. */
@Singleton
public class CurveBrushController {
    private final CurveDraftStore drafts;
    private final CurveBrushExecutor executor;
    private final InteractionService interaction;
    private final PointTargetingService targeting;
    private final MessageManager messages;
    private final LongSupplier nanoTime;
    // Values never retain their weak draft keys. Quit/world change/replaced states need no second cleanup registry.
    private final Map<CurveDraft, InputGuards> inputGuards = new WeakHashMap<>();

    @Inject public CurveBrushController(CurveDraftStore drafts, CurveBrushExecutor executor,
            InteractionService interaction, PointTargetingService targeting, MessageManager messages) {
        this(drafts, executor, interaction, targeting, messages, System::nanoTime);
    }

    CurveBrushController(CurveDraftStore drafts, CurveBrushExecutor executor,
            InteractionService interaction, PointTargetingService targeting, MessageManager messages, LongSupplier nanoTime) {
        this.drafts = drafts; this.executor = executor; this.interaction = interaction;
        this.targeting = targeting; this.messages = messages; this.nanoTime = nanoTime;
    }

    /** Caller checks the feature permission, even for reset. Always consumes an active brush click. */
    public boolean click(Player player, BrushState state, PlayerInteractEvent event,
                         boolean rightClick, Consumer<CurveDraft> build) {
        CurveDraft draft = drafts.get(player, state);
        var guards = inputGuards.computeIfAbsent(draft, ignored -> new InputGuards(new RepeatClickGuard(), new RepeatClickGuard()));
        if (!(rightClick ? guards.right() : guards.left()).tryAccept(nanoTime.getAsLong())) return true;
        if (executor.isBusy(player)) { status(player, OrionMessage.CURVE_BRUSH_BUSY); return true; }
        if (player.isSneaking()) { draft.clear(); status(player, OrionMessage.CURVE_BRUSH_CLEARED); return true; }
        double range = Math.min(512, interaction.getRayTraceDistance(player, 240));
        var points = draft.points();
        int hit = targeting.findPoint(player, points, range);
        if (hit >= 0) {
            if (!rightClick) {
                if (draft.selectedIndex() == hit) {
                    draft.clearSelection();
                    messages.send(player, OrionMessage.CURVE_BRUSH_POINT_DESELECTED, hit + 1);
                } else if (draft.select(hit)) messages.send(player, OrionMessage.CURVE_BRUSH_POINT_SELECTED, hit + 1);
            } else if (hit != points.size() - 1) status(player, OrionMessage.CURVE_BRUSH_LAST_POINT);
            else if (points.size() < 2) status(player, OrionMessage.CURVE_BRUSH_MIN_POINTS);
            else { draft.clearSelection(); build.accept(draft); }
            return true;
        }
        // An unselected LMB never adds points, ray-targets a destination, or starts a build.
        if (!rightClick && draft.selectedIndex() < 0) return true;
        var target = interaction.getTargetBlockPos(player, range, event);
        if (target == null) { status(player, OrionMessage.CURVE_BRUSH_NO_TARGET); return true; }
        // Direct block interactions may originate outside the configured ray distance.
        if (target.toVector3().add(0.5, 0.5, 0.5).distance(
                com.sk89q.worldedit.math.Vector3.at(player.getEyeLocation().getX(),
                        player.getEyeLocation().getY(), player.getEyeLocation().getZ())) > range + 1) {
            status(player, OrionMessage.CURVE_BRUSH_OUT_OF_RANGE); return true;
        }
        if (!rightClick) {
            if (draft.moveSelected(target)) messages.send(player, OrionMessage.CURVE_BRUSH_POINT_MOVED, draft.selectedIndex() + 1);
            else status(player, OrionMessage.CURVE_BRUSH_MOVE_REJECTED);
        } else if (!draft.add(target)) status(player, OrionMessage.CURVE_BRUSH_LIMIT);
        else if (points.isEmpty()) status(player, OrionMessage.CURVE_BRUSH_POINT_ADDED);
        return true;
    }
    private record InputGuards(RepeatClickGuard left, RepeatClickGuard right) { }

    private void status(Player player, OrionMessage message) { messages.send(player, message); }
}
