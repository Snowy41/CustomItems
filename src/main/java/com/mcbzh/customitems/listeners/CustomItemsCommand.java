package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import com.mcbzh.customitems.gems.GemType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CustomItemsCommand implements CommandExecutor, TabCompleter {

    private final CustomItemsPlugin plugin;

    public CustomItemsCommand(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // If no arguments, show help
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        // Get the subcommand
        String subCommand = args[0].toLowerCase();

        // Route to appropriate handler
        switch (subCommand) {
            case "give":
                return handleGive(sender, args);

            case "list":
                return handleList(sender);

            case "reload":
                return handleReload(sender);

            case "debug":
                return handleDebug(sender);

            case "gui":
            case "menu":
            case "browse":
                return handleGUI(sender);

            case "gem":
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /customitems gem <player> <gem_type>");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found!");
                    return true;
                }
                try {
                    GemType gemType = GemType.valueOf(args[2].toUpperCase());
                    ItemStack gem = plugin.getGemManager().getGem(gemType);
                    target.getInventory().addItem(gem);
                    sender.sendMessage("§aGave " + gemType.getDisplayName() + " §7Gem to " + target.getName());
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("§cInvalid gem type! Available: " + Arrays.toString(GemType.values()));
                }
                return true;

            case "gemmingTable":
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /customitems gemmingTable <player>");
                    return true;
                }
                Player tableTarget = Bukkit.getPlayer(args[1]);
                if (tableTarget == null) {
                    sender.sendMessage("§cPlayer not found!");
                    return true;
                }
                ItemStack table = plugin.getGemmingTableManager().createGemmingTable();
                tableTarget.getInventory().addItem(table);
                sender.sendMessage("§aGave Gemming Table to " + tableTarget.getName());
                return true;

            default:
                sender.sendMessage("§c§lUnknown command: §e" + subCommand);
                sendHelp(sender);
                return true;
        }
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        // Check permission
        if (!sender.hasPermission("customitems.give")) {
            sender.sendMessage("§c§l✗ §7You don't have permission to use this command!");
            return true;
        }

        // Check arguments
        if (args.length < 3) {
            sender.sendMessage("§c§lUsage: §e/customitems give <player> <item>");
            return true;
        }

        // Get target player
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§c§l✗ §7Player '§e" + args[1] + "§7' not found!");
            return true;
        }

        // Get item ID
        String itemId = args[2].toLowerCase();

        // Try to get custom item
        ItemStack item = plugin.getItemManager().getCustomItem(itemId);

        // If not found, try component
        if (item == null) {
            item = plugin.getComponentManager().getComponent(itemId);
        }

        // If still not found, show error
        if (item == null) {
            sender.sendMessage("§c§l✗ §7Invalid item ID: §e" + itemId);
            sender.sendMessage("§7Use §e/customitems list §7to see all items.");
            return true;
        }

        // Give the item
        target.getInventory().addItem(item);

        // Get display name
        String displayName = item.hasItemMeta() && item.getItemMeta().hasDisplayName()
                ? item.getItemMeta().getDisplayName()
                : "§e" + itemId;

        // Send messages
        target.sendMessage("§a§l✓ §7You received " + displayName + "§a!");
        sender.sendMessage("§a§l✓ §7Gave " + displayName + " §7to §e" + target.getName());

        return true;
    }

    private boolean handleList(CommandSender sender) {
        sender.sendMessage("§6§l╔══════════════════════════╗");
        sender.sendMessage("§6§l║  §e§lCUSTOM ITEMS LIST  §6§l║");
        sender.sendMessage("§6§l╚══════════════════════════╝");
        sender.sendMessage("");

        // List custom items
        sender.sendMessage("§6§l▶ Custom Items:");
        int itemCount = 0;
        for (String itemId : plugin.getItemManager().getAllCustomItemIds()) {
            ItemStack item = plugin.getItemManager().getCustomItem(itemId);
            if (item != null && item.hasItemMeta()) {
                String displayName = item.getItemMeta().hasDisplayName()
                        ? item.getItemMeta().getDisplayName()
                        : "§e" + itemId;
                sender.sendMessage("  §7• §e" + itemId + " §7- " + displayName);
                itemCount++;
            }
        }
        sender.sendMessage("§7Total: §e" + itemCount + " §7items");

        sender.sendMessage("");

        // List components
        sender.sendMessage("§d§l▶ Components:");
        int componentCount = 0;
        for (String componentId : plugin.getComponentManager().getAllComponentIds()) {
            ItemStack component = plugin.getComponentManager().getComponent(componentId);
            if (component != null && component.hasItemMeta()) {
                String displayName = component.getItemMeta().hasDisplayName()
                        ? component.getItemMeta().getDisplayName()
                        : "§e" + componentId;
                sender.sendMessage("  §7• §e" + componentId + " §7- " + displayName);
                componentCount++;
            }
        }
        sender.sendMessage("§7Total: §e" + componentCount + " §7components");

        sender.sendMessage("");
        sender.sendMessage("§7Use §e/customitems give <player> <item> §7to get items");
        sender.sendMessage("§7Use §e/customitems gui §7to browse with a visual interface");

        return true;
    }

    private boolean handleReload(CommandSender sender) {
        // Check permission
        if (!sender.hasPermission("customitems.reload")) {
            sender.sendMessage("§c§l✗ §7You don't have permission to reload the plugin!");
            return true;
        }

        // Reload config
        plugin.reloadConfig();
        sender.sendMessage("§a§l✓ §7Configuration reloaded successfully!");

        return true;
    }

    private boolean handleDebug(CommandSender sender) {
        // Must be a player
        if (!(sender instanceof Player)) {
            sender.sendMessage("§c§lThis command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            player.sendMessage("§c§l✗ §7You must hold an item!");
            return true;
        }

        player.sendMessage("§e§l╔══════════════════════════╗");
        player.sendMessage("§e§l║     §6§lITEM DEBUG     §e§l║");
        player.sendMessage("§e§l╚══════════════════════════╝");
        player.sendMessage("§eMaterial: §7" + item.getType());
        player.sendMessage("§eAmount: §7" + item.getAmount());

        String itemId = plugin.getItemManager().getCustomItemId(item);
        String componentId = plugin.getComponentManager().getComponentId(item);

        if (itemId != null) {
            player.sendMessage("§aCustom Item ID: §7" + itemId);
            Ability ability = plugin.getAbilityManager().getAbility(itemId);
            player.sendMessage("§aHas Ability: §7" + (ability != null ? "YES - " + ability.getClass().getSimpleName() : "NO"));
        } else if (componentId != null) {
            player.sendMessage("§dComponent ID: §7" + componentId);
            int tier = plugin.getComponentManager().getComponentTier(componentId);
            player.sendMessage("§dTier: §7" + tier);
        } else {
            player.sendMessage("§cNot a custom item or component");
        }

        player.sendMessage("§e§l══════════════════════════");

        return true;
    }

    private boolean handleGUI(CommandSender sender) {
        // Must be a player
        if (!(sender instanceof Player)) {
            sender.sendMessage("§c§lThis command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;
        plugin.getGuiListener().openGUI(player);

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§l╔══════════════════════════════════╗");
        sender.sendMessage("§6§l║  §e§lCUSTOMITEMS COMMANDS  §6§l║");
        sender.sendMessage("§6§l╚══════════════════════════════════╝");
        sender.sendMessage("");
        sender.sendMessage("§e/customitems gui");
        sender.sendMessage("  §7→ Open the visual item browser");
        sender.sendMessage("");
        sender.sendMessage("§e/customitems list");
        sender.sendMessage("  §7→ List all custom items and components");
        sender.sendMessage("");
        sender.sendMessage("§e/customitems give <player> <item>");
        sender.sendMessage("  §7→ Give a custom item to a player");
        sender.sendMessage("  §7§oExample: /customitems give Steve auto_smelt_pickaxe");
        sender.sendMessage("");
        sender.sendMessage("§e/customitems reload");
        sender.sendMessage("  §7→ Reload the plugin configuration");
        sender.sendMessage("");
        sender.sendMessage("§e/customitems debug");
        sender.sendMessage("  §7→ Debug the item in your hand");
        sender.sendMessage("");
        sender.sendMessage("§7§oTip: Use §e/ci §7as a shortcut for /customitems");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // First argument - subcommands
            List<String> subcommands = Arrays.asList("give", "list", "reload", "gui", "menu", "debug");
            return subcommands.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());

        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            // Second argument for give - player names
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());

        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            // Third argument for give - item IDs
            completions.addAll(plugin.getItemManager().getAllCustomItemIds());
            completions.addAll(plugin.getComponentManager().getAllComponentIds());
            return completions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return completions;
    }
}