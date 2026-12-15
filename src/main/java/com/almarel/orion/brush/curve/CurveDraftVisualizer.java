package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.state.BrushStateManager;
import com.almarel.orion.framework.concurrent.TaskRunner;
import com.almarel.orion.visualization.marker.PointMarker;
import com.almarel.orion.visualization.marker.MarkerStyle;
import com.almarel.orion.visualization.marker.PointMarkerRenderer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

/** Read-only adapter from the held brush's runtime draft to reusable point markers. */
@Singleton
public class CurveDraftVisualizer {
    private static final String CHANNEL = "curve-draft";
    private final CurveDraftStore drafts;
    private final BrushStateManager states;
    private final PointMarkerRenderer renderer;
    private final TaskRunner tasks;
    private final JavaPlugin plugin;
    private final Set<UUID> failed = new HashSet<>();
    private final Set<UUID> viewers = new HashSet<>();
    private BukkitTask task;

    @Inject public CurveDraftVisualizer(CurveDraftStore drafts, BrushStateManager states,
            PointMarkerRenderer renderer, TaskRunner tasks, JavaPlugin plugin) {
        this.drafts = drafts; this.states = states; this.renderer = renderer; this.tasks = tasks; this.plugin = plugin;
    }

    public void start() {
        if (task == null) task = tasks.runSyncTimer(this::refresh, 1, 4);
    }

    public void stop() {
        if (task != null) { task.cancel(); task = null; }
        renderer.clearChannel(CHANNEL);
        viewers.clear();
        failed.clear();
    }

    private void refresh() {
        Set<UUID> stale = new HashSet<>(viewers);
        var owners = drafts.players();
        failed.retainAll(owners);
        for (UUID uuid : owners) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline() || player.isDead()) continue;
            var state = states.resolveActiveState(player, player.getInventory().getItemInMainHand().getType());
            var draft = drafts.findExisting(player, state);
            if (draft == null) { failed.remove(uuid); continue; }
            var points = draft.points();
            if (points.isEmpty()) { failed.remove(uuid); continue; }
            if (failed.contains(uuid)) continue;
            var markers = IntStream.range(0, points.size()).mapToObj(index -> {
                var point = points.get(index);
                return new PointMarker(Integer.toString(index), point.x() + 0.5, point.y() + 0.5, point.z() + 0.5,
                        index == draft.selectedIndex() ? MarkerStyle.RED : MarkerStyle.CYAN);
            }).toList();
            try {
                renderer.show(player, CHANNEL, markers);
                viewers.add(uuid);
                stale.remove(uuid);
            } catch (RuntimeException failure) {
                failed.add(uuid); // Retry after switching away/clearing, not a spawn storm every four ticks.
                plugin.getLogger().log(java.util.logging.Level.WARNING,
                        "Curve point markers disabled for " + uuid + " until the draft is hidden", failure);
            }
        }
        for (UUID uuid : stale) { renderer.clear(uuid, CHANNEL); viewers.remove(uuid); }
    }
}
