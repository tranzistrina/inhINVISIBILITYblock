package ru.inh.invisibilityblock.packet;

import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import ru.inh.invisibilityblock.model.VirtualBlockPosition;

public final class PlayerBlockViewUpdater {
    private final PacketAdapter adapter;

    public PlayerBlockViewUpdater(PacketAdapter adapter) {
        this.adapter = adapter;
    }

    public void send(Player player, VirtualBlockPosition position, BlockData data) {
        if (position.location() != null) adapter.sendBlock(player, position.location(), data);
    }
}
