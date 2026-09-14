package ru.inh.invisibilityblock.model;

import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class VirtualBlock {
    private final String id;
    private final UUID viewer;
    private final VirtualBlockPosition position;
    private BlockData blockData;
    private boolean interactive;
    private final boolean persistent;
    private final Map<String, Object> metadata = new LinkedHashMap<>();

    public VirtualBlock(String id, UUID viewer, VirtualBlockPosition position, BlockData blockData,
                        boolean interactive, boolean persistent) {
        this.id = Objects.requireNonNull(id, "id");
        this.viewer = Objects.requireNonNull(viewer, "viewer");
        this.position = Objects.requireNonNull(position, "position");
        this.blockData = Objects.requireNonNull(blockData, "blockData").clone();
        this.interactive = interactive;
        this.persistent = persistent;
    }

    public String id() { return id; }
    public UUID viewer() { return viewer; }
    public VirtualBlockPosition position() { return position; }
    public BlockData blockData() { return blockData.clone(); }
    public void setBlockData(BlockData data) { this.blockData = Objects.requireNonNull(data, "data").clone(); }
    public boolean interactive() { return interactive; }
    public void setInteractive(boolean interactive) { this.interactive = interactive; }
    public boolean persistent() { return persistent; }
    public Map<String, Object> metadata() { return metadata; }

    public boolean isFor(Player player) {
        return player.getUniqueId().equals(viewer);
    }
}
