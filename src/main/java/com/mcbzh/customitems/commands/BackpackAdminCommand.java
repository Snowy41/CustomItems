package com.mcbzh.customitems.commands;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.UUID;

/**
 * Admin command to debug and fix backpack issues
 * Usage: /backpackadmin <subcommand> [args]
 */
public class BackpackAdminCommand implements CommandExecutor {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey backpackIdKey;

    public BackpackAdminCommand(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.backpackIdKey = new NamespacedKey(plugin, "backpack_id");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("customitems.admin")) {
            sender.sendMessage("§c§lYou don't have permission to use this command!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "info":
                if (!(sender instanceof Player)) {
                    sender.sendMessage("§cThis command must be run by a player!");
                    return true;
                }
                handleInfo((Player) sender);
                break;

            case "check":
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /backpackadmin check <player>");
                    return true;
                }
                handleCheck(sender, args[1]);
                break;

            case "list":
                handleList(sender);
                break;

            case "resetid":
                if (!(sender instanceof Player)) {
                    sender.sendMessage("§cThis command must be run by a player!");
                    return true;
                }
                handleResetId((Player) sender);
                break;

            case "cleanup":
                handleCleanup(sender);
                break;

            case "reload":
                handleReload(sender);
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleInfo(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || !item.hasItemMeta()) {
            player.sendMessage("§cHold a backpack in your hand!");
            return;
        }

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null || (!itemId.equals("portable_backpack") && !itemId.equals("ender_backpack"))) {
            player.sendMessage("§cThis is not a backpack!");
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(backpackIdKey, PersistentDataType.STRING)) {
            String backpackId = meta.getPersistentDataContainer().get(backpackIdKey, PersistentDataType.STRING);
            player.sendMessage("§a§lBackpack Info:");
            player.sendMessage("§7Type: §f" + itemId);
            player.sendMessage("§7ID: §f" + backpackId);

            // Check if file exists
            File file = new File(plugin.getDataFolder(), "playerdata/backpacks/" + backpackId + ".json");
            player.sendMessage("§7Data File: " + (file.exists() ? "§a✓ Exists" : "§c✗ Missing"));

            if (file.exists()) {
                player.sendMessage("§7File Size: §f" + file.length() + " bytes");
            }
        } else {
            player.sendMessage("§c§lThis backpack has no ID!");
            player.sendMessage("§7Use §f/backpackadmin resetid §7to assign a new ID");
        }
    }

    private void handleCheck(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage("§cPlayer not found!");
            return;
        }

        sender.sendMessage("§a§lBackpack Check for " + target.getName() + ":");

        // Check if they have a backpack open
        if (target.hasMetadata("current_backpack_id")) {
            String openId = target.getMetadata("current_backpack_id").get(0).asString();
            sender.sendMessage("§7Currently Open: §f" + openId);
        } else {
            sender.sendMessage("§7Currently Open: §fNone");
        }

        // Count backpacks in inventory
        int backpackCount = 0;
        for (ItemStack item : target.getInventory().getContents()) {
            if (item != null && item.hasItemMeta()) {
                String itemId = plugin.getItemManager().getCustomItemId(item);
                if (itemId != null && (itemId.equals("portable_backpack") || itemId.equals("ender_backpack"))) {
                    backpackCount++;
                }
            }
        }
        sender.sendMessage("§7Backpacks in Inventory: §f" + backpackCount);

        // Count data files
        File backpackFolder = new File(plugin.getDataFolder(), "playerdata/backpacks");
        if (backpackFolder.exists()) {
            File[] files = backpackFolder.listFiles((dir, name) -> name.endsWith(".json"));
            sender.sendMessage("§7Total Backpack Files: §f" + (files != null ? files.length : 0));
        }
    }

    private void handleList(CommandSender sender) {
        File backpackFolder = new File(plugin.getDataFolder(), "playerdata/backpacks");
        if (!backpackFolder.exists()) {
            sender.sendMessage("§cNo backpack data folder found!");
            return;
        }

        File[] files = backpackFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            sender.sendMessage("§cNo backpack data files found!");
            return;
        }

        sender.sendMessage("§a§lBackpack Data Files (" + files.length + "):");
        for (File file : files) {
            String id = file.getName().replace(".json", "");
            long size = file.length();
            sender.sendMessage("§7- §f" + id + " §7(" + size + " bytes)");
        }
    }

    private void handleResetId(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || !item.hasItemMeta()) {
            player.sendMessage("§cHold a backpack in your hand!");
            return;
        }

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null || (!itemId.equals("portable_backpack") && !itemId.equals("ender_backpack"))) {
            player.sendMessage("§cThis is not a backpack!");
            return;
        }

        ItemMeta meta = item.getItemMeta();
        String newId = UUID.randomUUID().toString();
        meta.getPersistentDataContainer().set(backpackIdKey, PersistentDataType.STRING, newId);
        item.setItemMeta(meta);

        player.sendMessage("§a§lBackpack ID reset!");
        player.sendMessage("§7New ID: §f" + newId);
        player.sendMessage("§c§lWarning: This will create a new empty backpack!");
    }

    private void handleCleanup(CommandSender sender) {
        File backpackFolder = new File(plugin.getDataFolder(), "playerdata/backpacks");
        if (!backpackFolder.exists()) {
            sender.sendMessage("§cNo backpack data folder found!");
            return;
        }

        sender.sendMessage("§e§lCleaning up old backpack data...");

        long cutoffTime = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000); // 30 days
        int deletedCount = 0;

        File[] files = backpackFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        deletedCount++;
                    }
                }
            }
        }

        sender.sendMessage("§a§lCleanup complete!");
        sender.sendMessage("§7Deleted " + deletedCount + " old backpack files (>30 days)");
    }

    private void handleReload(CommandSender sender) {
        sender.sendMessage("§e§lReloading backpack data...");

        // Save all current data
        plugin.getDataManager().saveAllData();

        sender.sendMessage("§a§lBackpack data reloaded!");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§a§lBackpack Admin Commands:");
        sender.sendMessage("§7/backpackadmin info §f- Show info about held backpack");
        sender.sendMessage("§7/backpackadmin check <player> §f- Check player's backpack status");
        sender.sendMessage("§7/backpackadmin list §f- List all backpack data files");
        sender.sendMessage("§7/backpackadmin resetid §f- Reset held backpack's ID (creates new empty backpack)");
        sender.sendMessage("§7/backpackadmin cleanup §f- Delete backpack files older than 30 days");
        sender.sendMessage("§7/backpackadmin reload §f- Reload backpack data");
    }
}