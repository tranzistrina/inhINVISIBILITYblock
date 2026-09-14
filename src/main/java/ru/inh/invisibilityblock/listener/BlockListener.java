package ru.inh.invisibilityblock.listener;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import ru.inh.invisibilityblock.manager.VirtualBlockManager;

public final class BlockListener implements Listener {
    private final VirtualBlockManager manager;

    public BlockListener(VirtualBlockManager manager) { this.manager = manager; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) { refresh(event.getBlock().getLocation()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) { refresh(event.getBlock().getLocation()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPhysics(BlockPhysicsEvent event) {
        if (manager.hasAnyAt(event.getBlock().getLocation())) refresh(event.getBlock().getLocation());
    }

    private void refresh(org.bukkit.Location location) {
        Bukkit.getScheduler().runTask(managerPlugin(), () -> manager.syncAt(location));
    }

    private org.bukkit.plugin.Plugin managerPlugin() {
        return Bukkit.getPluginManager().getPlugin("inhINVISIBILITYblock");
    }
}
