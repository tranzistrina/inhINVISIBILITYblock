package ru.inh.invisibilityblock.manager;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import ru.inh.invisibilityblock.event.VirtualBlockInteractEvent;
import ru.inh.invisibilityblock.model.VirtualBlock;

public final class InteractionManager implements Listener {
    private final VirtualBlockManager manager;

    public InteractionManager(VirtualBlockManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) return;
        VirtualBlock block = manager.getBlock(event.getPlayer(), event.getClickedBlock().getLocation());
        if (block == null) return;
        event.setCancelled(true);
        if (!block.interactive() || !event.getPlayer().hasPermission("inhinvisibilityblock.interact")) return;
        VirtualBlockInteractEvent custom = new VirtualBlockInteractEvent(event.getPlayer(), block, event.getAction());
        org.bukkit.Bukkit.getPluginManager().callEvent(custom);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onDamage(BlockDamageEvent event) {
        if (manager.getBlock(event.getPlayer(), event.getBlock().getLocation()) == null) return;
        event.setCancelled(true);
        if (event.getPlayer().hasPermission("inhinvisibilityblock.interact")) {
            manager.breakVirtual(event.getPlayer(), event.getBlock().getLocation(), Action.LEFT_CLICK_BLOCK);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBreak(BlockBreakEvent event) {
        if (manager.getBlock(event.getPlayer(), event.getBlock().getLocation()) == null) return;
        event.setCancelled(true);
        if (event.getPlayer().hasPermission("inhinvisibilityblock.interact")) {
            manager.breakVirtual(event.getPlayer(), event.getBlock().getLocation(), Action.LEFT_CLICK_BLOCK);
        }
    }
}
