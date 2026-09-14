package ru.inh.invisibilityblock.command;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.inh.invisibilityblock.manager.VirtualBlockManager;
import ru.inh.invisibilityblock.model.VirtualBlock;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class InvisibilityCommand implements CommandExecutor, TabCompleter {
    private static final String PREFIX = ChatColor.DARK_AQUA + "[inhIIB] " + ChatColor.RESET;
    private final VirtualBlockManager manager;

    public InvisibilityCommand(VirtualBlockManager manager) { this.manager = manager; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) { help(sender, label); return true; }
        try {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "create" -> create(sender, args);
                case "createhere" -> createHere(sender, args);
                case "self" -> self(sender, args);
                case "remove" -> remove(sender, args);
                case "removeall" -> removeAll(sender, args);
                case "clear" -> clear(sender);
                case "set" -> set(sender, args);
                case "list" -> list(sender, args);
                case "info" -> info(sender, args);
                case "debug" -> debug(sender, args);
                default -> help(sender, label);
            }
        } catch (IllegalArgumentException exception) {
            sender.sendMessage(PREFIX + ChatColor.RED + exception.getMessage());
        } catch (Exception exception) {
            sender.sendMessage(PREFIX + ChatColor.RED + "Операция не выполнена: " + exception.getMessage());
        }
        return true;
    }

    private void create(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.create");
        if (args.length < 6) { sender.sendMessage(PREFIX + "/iib create <игрок> <x> <y> <z> <block>"); return; }
        Player player = player(args[1]);
        int x = number(args[2], "x"), y = number(args[3], "y"), z = number(args[4], "z");
        BlockData data = blockData(args[5]);
        VirtualBlock block = manager.createBlock(player, new org.bukkit.Location(player.getWorld(), x, y, z), data);
        sender.sendMessage(PREFIX + ChatColor.GREEN + "Создан виртуальный блок " + block.id() + " для " + player.getName());
    }

    private void createHere(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.create");
        if (args.length < 3) { sender.sendMessage(PREFIX + "/iib createhere <игрок> <block>"); return; }
        Player player = player(args[1]);
        VirtualBlock block = manager.createBlock(player, player.getLocation().getBlock().getLocation(), blockData(args[2]));
        sender.sendMessage(PREFIX + ChatColor.GREEN + "Создан виртуальный блок " + block.id() + " в текущей позиции " + player.getName());
    }

    private void self(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.create");
        if (!(sender instanceof Player player)) throw new IllegalArgumentException("Команда self доступна только игроку.");
        if (args.length < 2) { sender.sendMessage(PREFIX + "/iib self <block>"); return; }
        VirtualBlock block = manager.createBlock(player, player.getLocation().getBlock().getLocation(), blockData(args[1]));
        sender.sendMessage(PREFIX + ChatColor.GREEN + "Создан собственный виртуальный блок " + block.id());
    }

    private void remove(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.remove");
        if (args.length < 5) { sender.sendMessage(PREFIX + "/iib remove <игрок> <x> <y> <z>"); return; }
        Player player = player(args[1]);
        boolean removed = manager.removeBlock(player, new org.bukkit.Location(player.getWorld(), number(args[2], "x"), number(args[3], "y"), number(args[4], "z")));
        sender.sendMessage(PREFIX + (removed ? ChatColor.GREEN + "Блок удалён, реальное состояние восстановлено." : ChatColor.YELLOW + "Виртуальный блок не найден."));
    }

    private void removeAll(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.remove");
        if (args.length < 2) { sender.sendMessage(PREFIX + "/iib removeall <игрок>"); return; }
        Player player = player(args[1]);
        sender.sendMessage(PREFIX + ChatColor.GREEN + "Удалено блоков: " + manager.clear(player));
    }

    private void clear(CommandSender sender) {
        require(sender, "inhinvisibilityblock.remove");
        if (!(sender instanceof Player player)) throw new IllegalArgumentException("Команда clear доступна только игроку.");
        sender.sendMessage(PREFIX + ChatColor.GREEN + "Удалено собственных блоков: " + manager.clear(player));
    }

    private void set(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.modify");
        if (args.length < 6) { sender.sendMessage(PREFIX + "/iib set <игрок> <x> <y> <z> <block>"); return; }
        Player player = player(args[1]);
        org.bukkit.Location location = new org.bukkit.Location(player.getWorld(), number(args[2], "x"), number(args[3], "y"), number(args[4], "z"));
        sender.sendMessage(PREFIX + (manager.setBlock(player, location, blockData(args[5]))
                ? ChatColor.GREEN + "Виртуальный блок изменён."
                : ChatColor.YELLOW + "Виртуальный блок не найден; set не создаёт новый блок."));
    }

    private void list(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.list");
        if (args.length < 2) { sender.sendMessage(PREFIX + "/iib list <игрок>"); return; }
        Player player = player(args[1]);
        Collection<VirtualBlock> blocks = manager.getBlocks(player);
        sender.sendMessage(PREFIX + "Virtual blocks for " + player.getName() + ": " + blocks.size());
        for (VirtualBlock block : blocks) {
            var p = block.position();
            sender.sendMessage(ChatColor.GRAY + "- id=" + block.id() + " world=" + p.worldName() + " " + p.x() + " " + p.y() + " " + p.z()
                    + " block=" + block.blockData().getAsString() + " interactive=" + block.interactive() + " persistent=" + block.persistent());
        }
    }

    private void info(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.list");
        if (args.length < 5) { sender.sendMessage(PREFIX + "/iib info <игрок> <x> <y> <z>"); return; }
        Player player = player(args[1]);
        VirtualBlock block = manager.getBlock(player, new org.bukkit.Location(player.getWorld(), number(args[2], "x"), number(args[3], "y"), number(args[4], "z")));
        if (block == null) { sender.sendMessage(PREFIX + ChatColor.YELLOW + "Виртуальный блок не найден."); return; }
        var p = block.position();
        sender.sendMessage(PREFIX + "Virtual block: id=" + block.id() + " owner=" + player.getName() + " location=" + p.worldName() + " " + p.x() + " " + p.y() + " " + p.z()
                + " type=" + block.blockData().getAsString() + " interactive=" + block.interactive() + " persistent=" + block.persistent());
    }

    private void debug(CommandSender sender, String[] args) {
        require(sender, "inhinvisibilityblock.list");
        Player player = args.length >= 2 ? player(args[1]) : sender instanceof Player p ? p : null;
        if (player == null) throw new IllegalArgumentException("Укажи игрока: /iib debug <игрок>");
        sender.sendMessage(PREFIX + "Player: " + player.getName() + " Virtual blocks: " + manager.count(player)
                + " Visible blocks: " + manager.visibleCount(player) + " Loaded chunks: " + manager.loadedChunks(player));
    }

    private void help(CommandSender sender, String label) {
        sender.sendMessage(PREFIX + ChatColor.AQUA + "/" + label + " create|createhere|self|remove|removeall|clear|set|list|info|debug");
    }

    private Player player(String name) {
        Player player = Bukkit.getPlayerExact(name);
        if (player == null) throw new IllegalArgumentException("Игрок не найден или не в сети: " + name);
        return player;
    }

    private BlockData blockData(String value) {
        try { return Bukkit.createBlockData(value); }
        catch (IllegalArgumentException exception) { throw new IllegalArgumentException("Некорректный BlockData: " + value); }
    }

    private int number(String value, String name) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("Координата " + name + " должна быть целым числом."); }
    }

    private void require(CommandSender sender, String permission) {
        if (!sender.hasPermission("inhinvisibilityblock.admin") && !sender.hasPermission(permission)) throw new IllegalArgumentException("Недостаточно прав.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return partial(args[0], List.of("create", "createhere", "self", "remove", "removeall", "clear", "set", "list", "info", "debug"));
        if (args.length == 2 && List.of("create", "createhere", "remove", "removeall", "set", "list", "info", "debug").contains(args[0].toLowerCase(Locale.ROOT))) {
            return partial(args[1], Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
        }
        if (args.length >= 3 && List.of("createhere", "self", "create", "set").contains(args[0].toLowerCase(Locale.ROOT))) {
            return partial(args[args.length - 1], blockSuggestions());
        }
        return Collections.emptyList();
    }

    private List<String> blockSuggestions() {
        return Arrays.stream(Material.values()).filter(Material::isBlock).map(material -> "minecraft:" + material.name().toLowerCase(Locale.ROOT)).toList();
    }

    private List<String> partial(String input, List<String> values) {
        String lower = input.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower)).sorted().toList();
    }
}
