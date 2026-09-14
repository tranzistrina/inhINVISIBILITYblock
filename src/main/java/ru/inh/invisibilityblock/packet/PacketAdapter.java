package ru.inh.invisibilityblock.packet;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

public interface PacketAdapter {
    void sendBlock(Player player, Location location, BlockData blockData);
}
