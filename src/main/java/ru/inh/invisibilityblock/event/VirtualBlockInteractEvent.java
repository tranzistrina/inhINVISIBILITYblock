package ru.inh.invisibilityblock.event;

import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import ru.inh.invisibilityblock.model.VirtualBlock;

public final class VirtualBlockInteractEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final VirtualBlock block;
    private final Action action;
    private boolean cancelled;

    public VirtualBlockInteractEvent(Player player, VirtualBlock block, Action action) {
        this.player = player;
        this.block = block;
        this.action = action;
    }

    public Player getPlayer() { return player; }
    public VirtualBlock getBlock() { return block; }
    public Action getAction() { return action; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
