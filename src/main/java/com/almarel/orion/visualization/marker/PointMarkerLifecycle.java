package com.almarel.orion.visualization.marker;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/** Bukkit lifecycle adapter only; packet/client-chunk resets belong to the transport. */
@Singleton
public class PointMarkerLifecycle implements Listener {
    private final PointMarkerRenderer renderer;
    @Inject public PointMarkerLifecycle(PointMarkerRenderer renderer) { this.renderer = renderer; }
    @EventHandler public void onQuit(PlayerQuitEvent event) { renderer.clearViewer(event.getPlayer().getUniqueId()); }
    @EventHandler public void onWorldChange(PlayerChangedWorldEvent event) { renderer.clearViewer(event.getPlayer().getUniqueId()); }
    @EventHandler public void onRespawn(PlayerRespawnEvent event) { renderer.clearViewer(event.getPlayer().getUniqueId()); }
}
