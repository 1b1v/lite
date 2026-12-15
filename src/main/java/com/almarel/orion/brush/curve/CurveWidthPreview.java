package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.capabilities.Widthable;
import com.google.inject.Inject;
import org.bukkit.entity.Player;
import java.util.List;

/** Read-only main-thread adapter: existing runtime path to a Width widget value, without creating drafts. */
public class CurveWidthPreview {
    private final CurveDraftStore drafts;
    @Inject public CurveWidthPreview(CurveDraftStore drafts) { this.drafts = drafts; }
    public double resolve(Player player, BrushState state, Widthable width) {
        var draft = drafts.findExisting(player, state);
        return width.resolveWidth(draft == null ? List.of() : draft.points().stream().map(p -> p.toVector3()).toList());
    }
}
