package com.almarel.orion.visualization.marker;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Retained viewer/channel reconciliation and budgets only. All calls on Bukkit main thread. */
@Singleton
public class PointMarkerRenderer {
    public static final int MAX_MARKERS_PER_CHANNEL = 64;
    public static final int MAX_MARKERS_PER_VIEWER = 128;
    public static final double VIEW_DISTANCE = 256;
    private final PointMarkerBackend backend;
    private final Map<UUID, Map<String, Group>> viewers = new HashMap<>();
    private boolean started;

    @Inject public PointMarkerRenderer(PointMarkerBackend backend) { this.backend = backend; }

    public void start() {
        if (!started) { backend.start(); started = true; }
    }

    public void show(Player viewer, String channel, Collection<PointMarker> markers) {
        if (channel == null || channel.isBlank()) throw new IllegalArgumentException("Empty marker channel");
        if (markers.size() > MAX_MARKERS_PER_CHANNEL) throw new IllegalArgumentException("Too many markers");
        var ids = new HashSet<String>();
        for (var marker : markers) if (!ids.add(marker.id())) throw new IllegalArgumentException("Duplicate marker ID: " + marker.id());
        if (!started || !viewer.isOnline() || viewer.isDead() || markers.isEmpty()) {
            clear(viewer.getUniqueId(), channel); return;
        }
        var eye = viewer.getEyeLocation();
        Map<String, PointMarker> desired = new HashMap<>();
        for (var marker : markers) {
            double dx = marker.x() - eye.getX(), dy = marker.y() - eye.getY(), dz = marker.z() - eye.getZ();
            if (dx * dx + dy * dy + dz * dz <= VIEW_DISTANCE * VIEW_DISTANCE && backend.canRender(viewer, marker)) {
                var style = MarkerDistanceScale.apply(marker.style(), Math.sqrt(dx * dx + dy * dy + dz * dz));
                desired.put(marker.id(), new PointMarker(marker.id(), marker.x(), marker.y(), marker.z(), style));
            }
        }
        if (desired.isEmpty()) { clear(viewer.getUniqueId(), channel); return; }
        var uuid = viewer.getUniqueId();
        var channels = viewers.computeIfAbsent(uuid, ignored -> new HashMap<>());
        int others = channels.entrySet().stream().filter(entry -> !entry.getKey().equals(channel))
                .mapToInt(entry -> entry.getValue().markers.size()).sum();
        if (others + desired.size() > MAX_MARKERS_PER_VIEWER) throw new IllegalArgumentException("Viewer marker budget exceeded");
        Group group = channels.get(channel);
        var world = viewer.getWorld().getUID();
        if (group == null || !group.world.equals(world)) {
            clear(uuid, channel);
            channels = viewers.computeIfAbsent(uuid, ignored -> new HashMap<>());
            group = new Group(world);
            channels.put(channel, group);
        }
        try {
            var iterator = group.markers.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                if (!desired.containsKey(entry.getKey()) || !entry.getValue().handle.isValid()) {
                    iterator.remove(); entry.getValue().handle.remove();
                }
            }
            for (var marker : desired.values()) {
                var current = group.markers.get(marker.id());
                if (current == null) {
                    var created = backend.tryCreate(viewer, marker);
                    if (created.isPresent()) group.markers.put(marker.id(), new Retained(marker, created.get()));
                } else if (!current.marker.equals(marker)) {
                    if (current.handle.update(marker)) group.markers.put(marker.id(), new Retained(marker, current.handle));
                    else {
                        group.markers.remove(marker.id());
                        current.handle.remove();
                    }
                }
            }
            if (group.markers.isEmpty()) clear(uuid, channel);
        } catch (RuntimeException failure) {
            try { clear(uuid, channel); } catch (RuntimeException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    public void clear(UUID viewer, String channel) {
        var channels = viewers.get(viewer);
        if (channels == null) return;
        Group group = channels.remove(channel);
        if (channels.isEmpty()) viewers.remove(viewer);
        if (group != null) removeAll(group.markers.values().stream().map(Retained::handle).toList());
    }

    public void clearChannel(String channel) {
        RuntimeException failure = null;
        for (UUID viewer : List.copyOf(viewers.keySet())) {
            try { clear(viewer, channel); } catch (RuntimeException e) { failure = accumulate(failure, e); }
        }
        if (failure != null) throw failure;
    }

    public void clearViewer(UUID viewer) {
        var channels = viewers.remove(viewer);
        if (channels != null) removeAll(channels.values().stream().flatMap(group -> group.markers.values().stream()).map(Retained::handle).toList());
    }

    public void shutdown() {
        started = false;
        RuntimeException failure = null;
        for (UUID viewer : List.copyOf(viewers.keySet())) {
            try { clearViewer(viewer); } catch (RuntimeException e) { failure = accumulate(failure, e); }
        }
        try { backend.close(); } catch (RuntimeException e) { failure = accumulate(failure, e); }
        if (failure != null) throw failure;
    }

    private static void removeAll(Collection<PointMarkerBackend.Handle> handles) {
        RuntimeException failure = null;
        for (var handle : handles) {
            try { handle.remove(); } catch (RuntimeException e) { failure = accumulate(failure, e); }
        }
        if (failure != null) throw failure;
    }

    private static RuntimeException accumulate(RuntimeException previous, RuntimeException failure) {
        if (previous == null) return failure;
        if (previous != failure) previous.addSuppressed(failure);
        return previous;
    }

    private record Retained(PointMarker marker, PointMarkerBackend.Handle handle) { }
    private static final class Group {
        final UUID world;
        final Map<String, Retained> markers = new HashMap<>();
        Group(UUID world) { this.world = world; }
    }
}
