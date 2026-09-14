package ru.inh.invisibilityblock.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Objects;
import java.util.UUID;

public record VirtualBlockPosition(String worldName, int x, int y, int z) {
    public VirtualBlockPosition {
        Objects.requireNonNull(worldName, "worldName");
    }

    public static VirtualBlockPosition of(Location location) {
        if (location.getWorld() == null) throw new IllegalArgumentException("Location has no world");
        return new VirtualBlockPosition(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public World world() {
        return Bukkit.getWorld(worldName);
    }

    public Location location() {
        World world = world();
        return world == null ? null : new Location(world, x, y, z);
    }

    public ChunkPosition chunk() {
        return new ChunkPosition(worldName, x >> 4, z >> 4);
    }

    public record ChunkPosition(String worldName, int x, int z) {
    }
}
