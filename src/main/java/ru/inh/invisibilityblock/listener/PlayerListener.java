package ru.inh.invisibilityblock.listener;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.inh.invisibilityblock.manager.VirtualBlockManager;

public final class PlayerListener implements Listener {
    private final VirtualBlockManager manager;

    public PlayerListener(VirtualBlockManager manager) { this.manager = manager; }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTask(managerPlugin(), () -> manager.sync(event.getPlayer()));
    }

    @EventHandler
    public void onWorld(PlayerChangedWorldEvent event) {
        Bukkit.getScheduler().runTask(managerPlugin(), () -> manager.sync(event.getPlayer()));
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        Bukkit.getScheduler().runTask(managerPlugin(), () -> manager.sync(event.getPlayer()));
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Bukkit.getScheduler().runTask(managerPlugin(), () -> manager.sync(event.getPlayer()));
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || event.getFrom().getWorld() == null || event.getTo().getWorld() == null) return;
        if (!event.getFrom().getWorld().equals(event.getTo().getWorld())
                || event.getFrom().getBlockX() >> 4 != event.getTo().getBlockX() >> 4
                || event.getFrom().getBlockZ() >> 4 != event.getTo().getBlockZ() >> 4) {
            manager.sync(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) { manager.forget(event.getPlayer()); }

    private org.bukkit.plugin.Plugin managerPlugin() {
        return Bukkit.getPluginManager().getPlugin("inhINVISIBILITYblock");
    }
}
