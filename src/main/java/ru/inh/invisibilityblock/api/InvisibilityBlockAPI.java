package ru.inh.invisibilityblock.api;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import ru.inh.invisibilityblock.model.VirtualBlock;

import java.util.Collection;

public interface InvisibilityBlockAPI {
    VirtualBlock createBlock(Player player, Location location, BlockData blockData);
    void createBlocks(Player player, Collection<VirtualBlock> blocks);
    boolean removeBlock(Player player, Location location);
    boolean hasBlock(Player player, Location location);
    VirtualBlock getBlock(Player player, Location location);
    Collection<VirtualBlock> getBlocks(Player player);
    int clear(Player player);
    void sync(Player player);
}
