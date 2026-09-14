package ru.inh.invisibilityblock.packet;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

/** Bukkit/Paper implementation; no NMS is required for a client-side block update. */
public final class BlockPacketAdapter implements PacketAdapter {
    @Override
    public void sendBlock(Player player, Location location, BlockData blockData) {
        player.sendBlockChange(location, blockData);
    }
}
