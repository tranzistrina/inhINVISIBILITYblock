package ru.inh.invisibilityblock.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.inh.invisibilityblock.api.InvisibilityBlockAPI;
import ru.inh.invisibilityblock.event.VirtualBlockBreakEvent;
import ru.inh.invisibilityblock.model.VirtualBlock;
import ru.inh.invisibilityblock.model.VirtualBlockPosition;
import ru.inh.invisibilityblock.packet.BlockPacketAdapter;
import ru.inh.invisibilityblock.packet.PlayerBlockViewUpdater;
import ru.inh.invisibilityblock.storage.VirtualBlockStorage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class VirtualBlockManager implements InvisibilityBlockAPI {
    private final JavaPlugin plugin;
    private final VirtualBlockStorage storage;
    private final PlayerBlockViewUpdater updater = new PlayerBlockViewUpdater(new BlockPacketAdapter());
    private final Map<UUID, Map<VirtualBlockPosition, VirtualBlock>> byViewer = new HashMap<>();
    private final Map<VirtualBlockPosition.ChunkPosition, Set<VirtualBlock>> byChunk = new HashMap<>();
    private final Map<UUID, Set<VirtualBlockPosition>> sent = new HashMap<>();
    private int viewDistance;
    private boolean debug;

    public VirtualBlockManager(JavaPlugin plugin, VirtualBlockStorage storage, int viewDistance, boolean debug) {
        this.plugin = plugin;
        this.storage = storage;
        this.viewDistance = Math.max(1, viewDistance);
        this.debug = debug;
    }

    public void setSettings(int viewDistance, boolean debug) {
        this.viewDistance = Math.max(1, viewDistance);
        this.debug = debug;
    }

    public void load() {
        for (VirtualBlock block : storage.load()) {
            if (block.position().world() == null) {
                plugin.getLogger().warning("Мир не найден для виртуального блока " + block.id());
                continue;
            }
            if (get(block.viewer(), block.position()) != null) {
                plugin.getLogger().warning("Дубликат виртуального блока " + block.id() + " пропущен.");
                continue;
            }
            put(block);
        }
    }

    public void save() {
        Collection<VirtualBlock> all = new ArrayList<>();
        byViewer.values().forEach(map -> all.addAll(map.values()));
        storage.save(all);
    }

    private void put(VirtualBlock block) {
        byViewer.computeIfAbsent(block.viewer(), ignored -> new HashMap<>()).put(block.position(), block);
        byChunk.computeIfAbsent(block.position().chunk(), ignored -> new HashSet<>()).add(block);
    }

    private VirtualBlock removeInternal(UUID viewer, VirtualBlockPosition position) {
        Map<VirtualBlockPosition, VirtualBlock> map = byViewer.get(viewer);
        if (map == null) return null;
        VirtualBlock block = map.remove(position);
        if (map.isEmpty()) byViewer.remove(viewer);
        if (block != null) {
            Set<VirtualBlock> chunk = byChunk.get(position.chunk());
            if (chunk != null) {
                chunk.remove(block);
                if (chunk.isEmpty()) byChunk.remove(position.chunk());
            }
        }
        return block;
    }

    @Override
    public VirtualBlock createBlock(Player player, Location location, BlockData blockData) {
        if (location.getWorld() == null) throw new IllegalArgumentException("Мир не указан");
        VirtualBlockPosition position = VirtualBlockPosition.of(location);
        if (get(player.getUniqueId(), position) != null) throw new IllegalArgumentException("В этой позиции уже есть виртуальный блок");
        VirtualBlock block = new VirtualBlock(UUID.randomUUID().toString(), player.getUniqueId(), position, blockData,
                plugin.getConfig().getBoolean("behavior.interactive", true),
                plugin.getConfig().getBoolean("behavior.persistent", true));
        put(block);
        sync(player);
        debug("создан " + block.id());
        return block;
    }

    @Override
    public void createBlocks(Player player, Collection<VirtualBlock> blocks) {
        for (VirtualBlock block : blocks) {
            if (!block.isFor(player)) throw new IllegalArgumentException("Блок принадлежит другому игроку");
            if (get(player.getUniqueId(), block.position()) == null) put(block);
        }
        sync(player);
    }

    @Override
    public boolean removeBlock(Player player, Location location) {
        VirtualBlockPosition position = VirtualBlockPosition.of(location);
        VirtualBlock block = removeInternal(player.getUniqueId(), position);
        if (block == null) return false;
        sendReal(player, position);
        sent.computeIfAbsent(player.getUniqueId(), ignored -> new HashSet<>()).remove(position);
        debug("удалён " + block.id());
        return true;
    }

    public boolean setBlock(Player player, Location location, BlockData data) {
        VirtualBlock block = getBlock(player, location);
        if (block == null) return false;
        block.setBlockData(data);
        sync(player);
        debug("изменён " + block.id());
        return true;
    }

    public boolean removeById(Player player, String id) {
        VirtualBlock block = getBlocks(player).stream().filter(candidate -> candidate.id().equals(id)).findFirst().orElse(null);
        return block != null && removeBlock(player, block.position().location());
    }

    @Override
    public boolean hasBlock(Player player, Location location) {
        return getBlock(player, location) != null;
    }

    @Override
    public VirtualBlock getBlock(Player player, Location location) {
        return location.getWorld() == null ? null : get(player.getUniqueId(), VirtualBlockPosition.of(location));
    }

    public VirtualBlock get(UUID viewer, VirtualBlockPosition position) {
        Map<VirtualBlockPosition, VirtualBlock> map = byViewer.get(viewer);
        return map == null ? null : map.get(position);
    }

    @Override
    public Collection<VirtualBlock> getBlocks(Player player) {
        Map<VirtualBlockPosition, VirtualBlock> map = byViewer.get(player.getUniqueId());
        return map == null ? Collections.emptyList() : ListCopy.copy(map.values());
    }

    @Override
    public int clear(Player player) {
        Collection<VirtualBlock> blocks = new ArrayList<>(getBlocks(player));
        for (VirtualBlock block : blocks) removeBlock(player, block.position().location());
        return blocks.size();
    }

    public boolean breakVirtual(Player player, Location location, org.bukkit.event.block.Action action) {
        VirtualBlock block = getBlock(player, location);
        if (block == null) return false;
        VirtualBlockBreakEvent custom = new VirtualBlockBreakEvent(player, block, action);
        Bukkit.getPluginManager().callEvent(custom);
        if (!custom.isCancelled()) removeBlock(player, location);
        return true;
    }

    @Override
    public void sync(Player player) {
        Set<VirtualBlockPosition> old = new HashSet<>(sent.getOrDefault(player.getUniqueId(), Collections.emptySet()));
        Set<VirtualBlockPosition> current = sent.computeIfAbsent(player.getUniqueId(), ignored -> new HashSet<>());
        for (VirtualBlockPosition position : old) {
            VirtualBlock block = get(player.getUniqueId(), position);
            if (block == null || !visible(player, position)) {
                sendReal(player, position);
                current.remove(position);
            }
        }
        for (VirtualBlock block : getBlocks(player)) {
            if (visible(player, block.position())) {
                sendFake(player, block);
                current.add(block.position());
            }
        }
        debug("синхронизация " + player.getName() + ", видимых=" + current.size());
    }

    public void syncAt(Location location) {
        if (location.getWorld() == null) return;
        for (Player player : Bukkit.getOnlinePlayers()) {
            VirtualBlock block = getBlock(player, location);
            if (block != null && visible(player, block.position())) sendFake(player, block);
        }
    }

    public boolean hasAnyAt(Location location) {
        if (location.getWorld() == null) return false;
        Set<VirtualBlock> values = byChunk.get(VirtualBlockPosition.of(location).chunk());
        if (values == null) return false;
        VirtualBlockPosition position = VirtualBlockPosition.of(location);
        return values.stream().anyMatch(block -> block.position().equals(position));
    }

    public int getBlocksForStorageCount() {
        return (int) byViewer.values().stream().flatMap(map -> map.values().stream()).filter(VirtualBlock::persistent).count();
    }

    public int count(Player player) { return getBlocks(player).size(); }
    public int visibleCount(Player player) { return sent.getOrDefault(player.getUniqueId(), Collections.emptySet()).size(); }
    public int loadedChunks(Player player) {
        return (int) getBlocks(player).stream().filter(block -> visible(player, block.position())).map(block -> block.position().chunk()).distinct().count();
    }

    public void forget(Player player) { sent.remove(player.getUniqueId()); }

    private boolean visible(Player player, VirtualBlockPosition position) {
        if (!player.getWorld().getName().equals(position.worldName())) return false;
        Location location = position.location();
        if (location == null) return false;
        return player.getLocation().distanceSquared(location) <= (double) viewDistance * viewDistance;
    }

    private void sendFake(Player player, VirtualBlock block) {
        updater.send(player, block.position(), block.blockData());
    }

    private void sendReal(Player player, VirtualBlockPosition position) {
        World world = position.world();
        if (world != null) updater.send(player, position, world.getBlockAt(position.x(), position.y(), position.z()).getBlockData());
    }

    private void debug(String message) {
        if (debug) plugin.getLogger().info(message);
    }

    private static final class ListCopy {
        private static <T> Collection<T> copy(Collection<T> source) { return Collections.unmodifiableList(new ArrayList<>(source)); }
    }
}
