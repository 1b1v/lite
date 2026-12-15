package com.almarel.orion.brush.curve;

import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.framework.session.QuitCleanupHook;
import com.google.inject.Singleton;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Main-thread-only store. State identity separates brushes; weak keys release replaced DTOs. */
@Singleton
public class CurveDraftStore implements QuitCleanupHook, Listener {
    private final Map<UUID, Map<BrushState, CurveDraft>> drafts = new HashMap<>();

    public CurveDraft get(Player player, BrushState state) {
        return get(player.getUniqueId(), player.getWorld().getUID(), state);
    }

    CurveDraft get(UUID player, UUID world, BrushState state) {
        Map<BrushState, CurveDraft> brushes = drafts.computeIfAbsent(player, k -> new WeakHashMap<>());
        CurveDraft draft = brushes.get(state);
        if (draft == null || !draft.world().equals(world)) {
            draft = new CurveDraft(world);
            brushes.put(state, draft);
        }
        return draft;
    }

    /** Read-only visualization lookup: never creates sessions, drafts or strong DTO references. */
    public CurveDraft findExisting(Player player, BrushState state) {
        return findExisting(player.getUniqueId(), player.getWorld().getUID(), state);
    }

    CurveDraft findExisting(UUID player, UUID world, BrushState state) {
        if (state == null) return null;
        var brushes = drafts.get(player);
        var draft = brushes == null ? null : brushes.get(state);
        return draft != null && draft.world().equals(world) ? draft : null;
    }

    public java.util.List<UUID> players() { return java.util.List.copyOf(drafts.keySet()); }

    void discard(UUID player) { drafts.remove(player); }
    @Override public void onQuit(Player player) { discard(player.getUniqueId()); }
    @EventHandler public void onWorldChange(PlayerChangedWorldEvent event) { onQuit(event.getPlayer()); }
}
