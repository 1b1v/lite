package com.almarel.orion.curve.liana;

import com.almarel.orion.curve.CurveExecutionService;
import com.almarel.orion.curve.data.LianaCommandArgs;
import com.google.inject.Inject;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.math.Vector3;
import org.bukkit.entity.Player;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Command-only async adapter. Brushes call SupportedLianaGeometry synchronously instead. */
public class LianaGenerationService {
    private final CurveExecutionService executionService;
    private final SupportedLianaGeometry geometry;

    @Inject public LianaGenerationService(CurveExecutionService executionService, SupportedLianaGeometry geometry) {
        this.executionService = executionService;
        this.geometry = geometry;
    }

    public CompletableFuture<Boolean> generateLiana(Player player, List<Vector3> points,
                                                    LianaCommandArgs cmdArgs, EditSession session) {
        return executionService.executeAsync(player, "Liana", () -> geometry.generate(session, points, cmdArgs));
    }
}
