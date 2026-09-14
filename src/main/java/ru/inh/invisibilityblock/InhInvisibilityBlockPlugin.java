package ru.inh.invisibilityblock;

import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import ru.inh.invisibilityblock.api.InvisibilityBlockAPI;
import ru.inh.invisibilityblock.command.InvisibilityCommand;
import ru.inh.invisibilityblock.listener.BlockListener;
import ru.inh.invisibilityblock.listener.PlayerListener;
import ru.inh.invisibilityblock.manager.InteractionManager;
import ru.inh.invisibilityblock.manager.VirtualBlockManager;
import ru.inh.invisibilityblock.storage.YamlVirtualBlockStorage;

public final class InhInvisibilityBlockPlugin extends JavaPlugin {
    private static InvisibilityBlockAPI api;
    private VirtualBlockManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new VirtualBlockManager(this, new YamlVirtualBlockStorage(getDataFolder(), getLogger()),
                getConfig().getInt("view-distance", 64), getConfig().getBoolean("debug.enabled", false));
        manager.load();
        api = manager;

        getServer().getPluginManager().registerEvents(new PlayerListener(manager), this);
        getServer().getPluginManager().registerEvents(new BlockListener(manager), this);
        getServer().getPluginManager().registerEvents(new InteractionManager(manager), this);
        InvisibilityCommand command = new InvisibilityCommand(manager);
        if (getCommand("inhinvisibilityblock") != null) {
            getCommand("inhinvisibilityblock").setExecutor(command);
            getCommand("inhinvisibilityblock").setTabCompleter(command);
        }
        getServer().getServicesManager().register(InvisibilityBlockAPI.class, api, this, ServicePriority.Normal);
        getLogger().info("[inhINVISIBILITYblock] Plugin enabled");
        getLogger().info("[inhINVISIBILITYblock] Loaded " + manager.getBlocksForStorageCount() + " virtual blocks");
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.save();
        getServer().getServicesManager().unregister(InvisibilityBlockAPI.class, this);
        getLogger().info("[inhINVISIBILITYblock] Plugin disabled");
    }

    public static InvisibilityBlockAPI getAPI() {
        if (api == null) throw new IllegalStateException("inhINVISIBILITYblock is not enabled");
        return api;
    }

    public VirtualBlockManager manager() { return manager; }
}
