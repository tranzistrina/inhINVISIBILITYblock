package ru.inh.invisibilityblock.storage;

import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.inh.invisibilityblock.model.VirtualBlock;
import ru.inh.invisibilityblock.model.VirtualBlockPosition;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import java.util.logging.Logger;

public final class YamlVirtualBlockStorage implements VirtualBlockStorage {
    private final File file;
    private final Logger logger;

    public YamlVirtualBlockStorage(File dataFolder, Logger logger) {
        this.file = new File(dataFolder, "blocks.yml");
        this.logger = logger;
    }

    @Override
    public Collection<VirtualBlock> load() {
        Collection<VirtualBlock> result = new ArrayList<>();
        if (!file.isFile()) return result;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection blocks = yaml.getConfigurationSection("blocks");
        if (blocks == null) return result;
        for (String id : blocks.getKeys(false)) {
            try {
                ConfigurationSection section = blocks.getConfigurationSection(id);
                UUID player = UUID.fromString(section.getString("player"));
                String world = section.getString("world");
                int x = section.getInt("x");
                int y = section.getInt("y");
                int z = section.getInt("z");
                BlockData data = Bukkit.createBlockData(section.getString("block"));
                result.add(new VirtualBlock(id, player, new VirtualBlockPosition(world, x, y, z), data,
                        section.getBoolean("interactive", true), section.getBoolean("persistent", true)));
            } catch (Exception exception) {
                logger.warning("Не удалось загрузить виртуальный блок " + id + ": " + exception.getMessage());
            }
        }
        return result;
    }

    @Override
    public void save(Collection<VirtualBlock> blocks) {
        YamlConfiguration yaml = new YamlConfiguration();
        int index = 0;
        for (VirtualBlock block : blocks) {
            if (!block.persistent()) continue;
            String path = "blocks." + block.id();
            VirtualBlockPosition position = block.position();
            yaml.set(path + ".player", block.viewer().toString());
            yaml.set(path + ".world", position.worldName());
            yaml.set(path + ".x", position.x());
            yaml.set(path + ".y", position.y());
            yaml.set(path + ".z", position.z());
            yaml.set(path + ".block", block.blockData().getAsString());
            yaml.set(path + ".interactive", block.interactive());
            yaml.set(path + ".persistent", true);
            index++;
        }
        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException exception) {
            logger.severe("Не удалось сохранить blocks.yml: " + exception.getMessage());
        }
    }
}
