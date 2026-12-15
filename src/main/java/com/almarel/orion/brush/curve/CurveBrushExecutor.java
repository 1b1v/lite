package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.api.CurveBrushGenerator;
import com.almarel.orion.curve.path.CurveBudgetExceededException;
import com.almarel.orion.curve.CurvePreflightException;
import com.almarel.orion.framework.concurrent.TaskRunner;
import com.almarel.orion.framework.message.MessageManager;
import com.almarel.orion.framework.message.OrionMessage;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;

/** Main-thread admission/presentation; each operation owns its FAWE cleanup on the worker. */
@Singleton
public class CurveBrushExecutor {
    private final TaskRunner tasks;
    private final MessageManager messages;
    private final JavaPlugin plugin;
    private final Map<UUID, Build> active = new HashMap<>(); // main-thread only
    private volatile boolean stopping;
    private record Build(UUID player, CurveDraft draft, CurveBuildOperation operation) {}

    @Inject public CurveBrushExecutor(TaskRunner tasks, MessageManager messages, JavaPlugin plugin) {
        this.tasks = tasks; this.messages = messages; this.plugin = plugin;
    }
    public boolean isBusy(Player player) { return active.containsKey(player.getUniqueId()); }

    /** All parser work and permission checks must have succeeded before calling this main-thread method. */
    public <P> void execute(Player player, CurveDraft draft, LocalSession local, EditSession session,
                            CurveBrushGenerator<P> generator, P parameters) {
        UUID uuid = player.getUniqueId();
        if (stopping || active.containsKey(uuid)) { session.close(); return; }
        var points = draft.points().stream().map(p -> p.toVector3()).toList();
        var operation = new CurveBuildOperation(session, local);
        var build = new Build(uuid, draft, operation);
        active.put(uuid, build);
        draft.setBuilding(true);
        operation.finished().thenAccept(result -> completed(build, result));
        try {
            tasks.supplyAsync(() -> {
                operation.run(() -> generator.generate(session, points, parameters));
                return null;
            }).whenComplete((ignored, error) -> {
                if (error != null) operation.cancelBeforeStart(error);
            });
        } catch (RuntimeException error) {
            active.remove(uuid, build);
            draft.setBuilding(false);
            operation.cancelBeforeStart(error);
            throw error;
        }
    }

    /** Runs on whichever thread completed ownership; logging must not depend on scheduler delivery. */
    private void completed(Build build, CurveBuildOperation.Result result) {
        Throwable failure = result.failure();
        if (failure != null && !expected(failure)) {
            plugin.getLogger().log(Level.SEVERE, "Curve brush generation failed", failure);
        }
        if (stopping) return;
        try { tasks.runSync(() -> finishMain(build, result)); }
        catch (RuntimeException rejected) {
            // Keep the operation registered for shutdown's main-thread detach/drain.
            plugin.getLogger().log(Level.WARNING, "Curve completion delivery rejected; resources already finalized", rejected);
        }
    }

    private void finishMain(Build build, CurveBuildOperation.Result result) {
        if (stopping || !active.remove(build.player(), build)) return;
        build.draft().setBuilding(false);
        if (result.failure() == null && !result.cancelled()) build.draft().clear();
        if (result.cancelled()) return;
        try {
            tasks.runSyncIfOnline(build.player(), player -> {
                if (stopping) return; // Also gate already-accepted notifications when disable begins.
                var failure = result.failure();
                if (failure == null) messages.send(player, OrionMessage.REGION_COMPLETE, result.count());
                else if (expected(failure) && failure instanceof CurvePreflightException) {
                    messages.send(player, OrionMessage.CURVE_BRUSH_PREFLIGHT_REJECTED, failure.getMessage());
                } else if (expected(failure) && failure instanceof CurveBudgetExceededException) {
                    messages.send(player, OrionMessage.CURVE_BRUSH_TOO_LARGE);
                } else messages.send(player, OrionMessage.CURVE_BRUSH_FAILED);
            });
        } catch (RuntimeException rejected) {
            plugin.getLogger().log(Level.WARNING, "Curve notification delivery rejected", rejected);
        }
    }

    private static boolean expected(Throwable failure) {
        return failure.getSuppressed().length == 0
                && (failure instanceof CurvePreflightException || failure instanceof CurveBudgetExceededException);
    }

    /** Main-thread phase-1 hook, before persistence/I/O teardown and scheduler cancellation. */
    public void shutdown() { shutdown(Duration.ofSeconds(5)); }

    void shutdown(Duration timeout) {
        stopping = true;
        var builds = java.util.List.copyOf(active.values());
        active.clear();
        // Never mutate a main-thread-only draft from a late worker/callback.
        for (var build : builds) {
            build.draft().setBuilding(false);
            build.operation().cancelBeforeStart(null);
        }
        var finished = builds.stream().map(build -> build.operation().finished()).toArray(CompletableFuture<?>[]::new);
        try { CompletableFuture.allOf(finished).get(timeout.toNanos(), TimeUnit.NANOSECONDS); }
        catch (TimeoutException timeoutReached) {
            plugin.getLogger().warning("Curve shutdown drain timed out; running operations retain sole ownership of FAWE cleanup");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            plugin.getLogger().log(Level.WARNING, "Curve shutdown drain interrupted; worker cleanup remains owned", interrupted);
        } catch (ExecutionException failure) {
            plugin.getLogger().log(Level.SEVERE, "Curve shutdown drain failed", failure);
        }
    }
}
