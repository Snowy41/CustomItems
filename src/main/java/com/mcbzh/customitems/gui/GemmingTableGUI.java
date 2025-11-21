// GemmingTableGUI.java - FIXED WITH PROPER INVENTORY VIEW UPDATES
package com.mcbzh.customitems.gui;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.managers.GemManager;
import com.mcbzh.customitems.managers.SocketManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GemmingTableGUI {

    private final CustomItemsPlugin plugin;
    private final GemManager gemManager;
    private final SocketManager socketManager;

    // Slot layout
    private static final int ITEM_SLOT = 13;
    private static final int[] GEM_SLOTS = {21, 22, 23};
    private static final int ADD_SOCKET_SLOT = 29;
    private static final int EXTRACT_GEM_SLOT = 31;
    private static final int INFO_SLOT = 33;

    public GemmingTableGUI(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.gemManager = plugin.getGemManager();
        this.socketManager = plugin.getSocketManager();
    }

    /**
     * Open the gemming table GUI for a player
     */
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "§5§lGemming Table");

        // Fill background
        ItemStack background = createBackground();
        for (int i = 0; i < 54; i++) {
            if (i != ITEM_SLOT && i != GEM_SLOTS[0] && i != GEM_SLOTS[1] && i != GEM_SLOTS[2] &&
                    i != ADD_SOCKET_SLOT && i != EXTRACT_GEM_SLOT && i != INFO_SLOT) {
                inv.setItem(i, background);
            }
        }

        // Add functional buttons
        inv.setItem(ADD_SOCKET_SLOT, createAddSocketButton());
        inv.setItem(EXTRACT_GEM_SLOT, createExtractGemButton());
        inv.setItem(INFO_SLOT, createInfoButton());

        // Initialize gem slots with "no socket" displays
        for (int i = 0; i < 3; i++) {
            inv.setItem(GEM_SLOTS[i], createNoSocketDisplay());
        }

        player.openInventory(inv);
    }

    /**
     * Handle clicking in the GUI
     */
    public void handleClick(Player player, Inventory inv, int slot, ItemStack clicked) {
        // Add socket button
        if (slot == ADD_SOCKET_SLOT) {
            handleAddSocket(player, inv);
            return;
        }

        // Extract gem button
        if (slot == EXTRACT_GEM_SLOT) {
            handleExtractGem(player, inv);
            return;
        }

        // Info button - just display info
        if (slot == INFO_SLOT) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 1.0f);
            return;
        }
    }

    /**
     * Handle item update in GUI
     * Properly checks socket count and installed gems
     */
    public void handleUpdate(Player player, Inventory inv) {
        ItemStack item = inv.getItem(ITEM_SLOT);

        plugin.getLogger().info("=== GUI UPDATE START ===");

        // Update gem slots based on item
        if (item != null && item.getType() != Material.AIR && socketManager.hasSocketData(item)) {
            int socketCount = socketManager.getSocketCount(item);
            List<GemType> installedGems = socketManager.getInstalledGems(item);

            plugin.getLogger().info("Item has socket data - Socket count: " + socketCount + ", Installed gems: " + installedGems.size());

            for (int i = 0; i < 3; i++) {
                if (i < socketCount) {
                    // This slot has a socket
                    if (i < installedGems.size() && installedGems.get(i) != null) {
                        // Socket is filled with a gem - show the gem
                        GemType gemType = installedGems.get(i);
                        plugin.getLogger().info("Slot " + i + " has gem: " + gemType.name());
                        ItemStack gemDisplay = createSocketDisplay(true, gemType);
                        inv.setItem(GEM_SLOTS[i], gemDisplay);
                    } else {
                        // Socket is empty - ready for gem
                        plugin.getLogger().info("Slot " + i + " is empty socket");
                        inv.setItem(GEM_SLOTS[i], createSocketDisplay(false, null));
                    }
                } else {
                    // No socket at this position
                    plugin.getLogger().info("Slot " + i + " has no socket");
                    inv.setItem(GEM_SLOTS[i], createNoSocketDisplay());
                }
            }
        } else {
            // No item or no sockets - show "no socket" for all slots
            plugin.getLogger().info("No item or no socket data - showing barriers");
            for (int i = 0; i < 3; i++) {
                inv.setItem(GEM_SLOTS[i], createNoSocketDisplay());
            }
        }

        // CRITICAL: Force the player's client to update
        player.updateInventory();

        plugin.getLogger().info("=== GUI UPDATE COMPLETE ===");
    }

    /**
     * Handle adding a socket to an item
     */
    private void handleAddSocket(Player player, Inventory inv) {
        ItemStack item = inv.getItem(ITEM_SLOT);

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage("§c§l✘ §7Place an item first!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        if (!socketManager.canHaveSockets(item)) {
            player.sendMessage("§c§l✘ §7This item cannot have sockets!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        if (socketManager.hasSocketData(item)) {
            player.sendMessage("§c§l✘ §7This item already has sockets!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        // Check for socket scroll in inventory
        ItemStack socketScroll = findSocketScroll(player);
        if (socketScroll == null) {
            player.sendMessage("§c§l✘ §7You need a §eSocket Scroll §7to add sockets!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        // FIXED: Socket Scroll now ALWAYS gives 1 socket only
        int socketCount = 1; // Changed from random (1-3) to fixed 1

        // Add sockets
        if (socketManager.addSockets(item, socketCount)) {
            socketScroll.setAmount(socketScroll.getAmount() - 1);
            player.sendMessage("§a§l✓ §7Added §61 socket §7to your item!");
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);

            // Update the item in the GUI slot
            inv.setItem(ITEM_SLOT, item);

            // Update display
            handleUpdate(player, inv);
        }
    }

    /**
     * Handle extracting a gem from an item
     * FIXED: Properly updates GUI and gives gem back to player
     */
    private void handleExtractGem(Player player, Inventory inv) {
        ItemStack item = inv.getItem(ITEM_SLOT);

        if (item == null || item.getType() == Material.AIR || !socketManager.hasSocketData(item)) {
            player.sendMessage("§c§l✘ §7No socketed item found!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        // Find first filled socket
        List<GemType> gems = socketManager.getInstalledGems(item);
        int socketSlot = -1;
        for (int i = 0; i < gems.size(); i++) {
            if (gems.get(i) != null) {
                socketSlot = i;
                break;
            }
        }

        if (socketSlot == -1) {
            player.sendMessage("§c§l✘ §7No gems to extract!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        // Extract gem
        GemType extractedGem = socketManager.removeGem(item, socketSlot);
        if (extractedGem != null) {
            // Give gem back to player
            ItemStack gemItem = gemManager.getGem(extractedGem);
            player.getInventory().addItem(gemItem);

            plugin.getLogger().info("=== EXTRACTION START ===");
            plugin.getLogger().info("Extracted gem: " + extractedGem.name() + " from slot " + socketSlot);

            // Update the item in the GUI slot
            inv.setItem(ITEM_SLOT, item);
            plugin.getLogger().info("Updated item in slot 13");

            // Update the specific socket slot to show it's now empty
            ItemStack emptySocket = createSocketDisplay(false, null);
            inv.setItem(GEM_SLOTS[socketSlot], emptySocket);
            plugin.getLogger().info("Updated socket slot " + socketSlot + " to empty");

            // Force client update
            player.updateInventory();
            plugin.getLogger().info("Forced inventory update");

            // Give feedback
            player.sendMessage("§a§l✓ §7Extracted " + extractedGem.getDisplayName() + " §7Gem!");
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);

            plugin.getLogger().info("=== EXTRACTION COMPLETE ===");
        }
    }

    /**
     * Handle inserting a gem into a socket
     * FULLY FIXED: Removes gem from cursor and updates GUI immediately
     */
    public void handleGemInsertion(Player player, Inventory inv, int slot) {
        ItemStack item = inv.getItem(ITEM_SLOT);

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage("§c§l✘ §7Place an item in the center slot first!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
            return;
        }

        if (!socketManager.hasSocketData(item)) {
            player.sendMessage("§c§l✘ §7This item has no sockets! Use Add Sockets button first.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
            return;
        }

        // Get the gem from the player's cursor
        ItemStack cursorGem = player.getItemOnCursor();
        if (cursorGem == null || cursorGem.getType() == Material.AIR || !gemManager.isGem(cursorGem)) {
            player.sendMessage("§c§l✘ §7You must be holding a gem!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
            return;
        }

        // Determine socket slot index
        int socketSlot = -1;
        for (int i = 0; i < GEM_SLOTS.length; i++) {
            if (GEM_SLOTS[i] == slot) {
                socketSlot = i;
                break;
            }
        }

        if (socketSlot == -1) {
            player.sendMessage("§c§l✘ §7Invalid socket slot!");
            return;
        }

        // Check if socket exists at this position
        int socketCount = socketManager.getSocketCount(item);
        if (socketSlot >= socketCount) {
            player.sendMessage("§c§l✘ §7This socket doesn't exist! This item only has " + socketCount + " socket(s).");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
            return;
        }

        // Check if socket is already filled
        List<GemType> installedGems = socketManager.getInstalledGems(item);
        if (socketSlot < installedGems.size() && installedGems.get(socketSlot) != null) {
            player.sendMessage("§c§l✘ §7This socket is already filled! Use Extract Gem button first.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
            return;
        }

        // Try to insert the gem
        GemType gemType = gemManager.getGemType(cursorGem);

        plugin.getLogger().info("=== GEM INSERTION START ===");
        plugin.getLogger().info("Attempting to insert " + gemType.name() + " into socket " + socketSlot);
        plugin.getLogger().info("Cursor has " + cursorGem.getAmount() + " gems");

        if (socketManager.insertGem(item, gemType, socketSlot)) {
            plugin.getLogger().info("Backend insertion successful!");

            // 1. Remove ONE gem from cursor
            if (cursorGem.getAmount() > 1) {
                cursorGem.setAmount(cursorGem.getAmount() - 1);
                player.setItemOnCursor(cursorGem);
                plugin.getLogger().info("Reduced cursor to " + cursorGem.getAmount() + " gems");
            } else {
                player.setItemOnCursor(null);
                plugin.getLogger().info("Cleared cursor (was last gem)");
            }

            // 2. Update the item in slot 13
            inv.setItem(ITEM_SLOT, item);
            plugin.getLogger().info("Updated item in slot 13");

            // 3. Update the socket slot to show the gem
            ItemStack gemDisplay = createSocketDisplay(true, gemType);
            inv.setItem(GEM_SLOTS[socketSlot], gemDisplay);
            plugin.getLogger().info("Updated socket slot " + socketSlot + " with gem display");

            // 4. CRITICAL: Force the client to see the changes
            player.updateInventory();
            plugin.getLogger().info("Forced inventory update to client");

            // 5. Give feedback
            player.sendMessage("§a§l✓ §7Inserted " + gemType.getDisplayName() + " §7Gem into socket " + (socketSlot + 1) + "!");
            player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.2f);
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);

            plugin.getLogger().info("=== GEM INSERTION COMPLETE ===");
        } else {
            plugin.getLogger().warning("Backend insertion FAILED");
            player.sendMessage("§c§l✘ §7Failed to insert gem! Socket may already be filled.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
        }
    }

    // ==================== HELPER METHODS ====================

    private ItemStack findSocketScroll(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.hasItemMeta()) {
                String customId = plugin.getItemManager().getCustomItemId(item);
                if ("socket_scroll".equals(customId)) {
                    return item;
                }
            }
        }
        return null;
    }

    private ItemStack createBackground() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§r");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAddSocketButton() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lAdd Sockets");
        meta.setLore(Arrays.asList(
                "§7Click to add sockets to your item",
                "§7Requires: §eSocket Scroll",
                "",
                "§7Sockets: §61 socket per scroll", // Changed from "1-3 (random)"
                "§7Items can only be socketed once!"
        ));

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createExtractGemButton() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lExtract Gem");
        meta.setLore(Arrays.asList(
                "§7Click to extract a gem",
                "§7from your socketed item",
                "",
                "§7Returns gem to inventory",
                "§cExtracts first gem only!"
        ));

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createInfoButton() {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lHow to Use");
        meta.setLore(Arrays.asList(
                "§71. Place an item in the center",
                "§72. Add sockets using a Socket Scroll",
                "§73. Hold a gem and click an empty socket",
                "§74. Use Extract to remove gems",
                "",
                "§6Gems provide powerful bonuses!",
                "§6Higher tier gems = better stats"
        ));

        item.setItemMeta(meta);
        return item;
    }

    /**
     * Create display for filled/empty socket
     * Shows the actual gem when filled, empty socket when not
     */
    private ItemStack createSocketDisplay(boolean filled, GemType gem) {
        if (filled && gem != null) {
            // Show what gem is installed (display only - not interactive)
            ItemStack item = gemManager.getGem(gem).clone();
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();

            lore.add("§8" + gem.getTierName() + " Gem");
            lore.add("");

            // Add gem stats
            for (String line : gem.getDescription().split("\n")) {
                lore.add(line);
            }

            lore.add("");
            lore.add("§a§l✓ INSTALLED");
            lore.add("§7This gem is socketed in your item");
            lore.add("§7Use §cExtract Gem §7button to remove");

            meta.setLore(lore);
            item.setItemMeta(meta);
            return item;
        } else {
            // Empty socket - ready for gem insertion
            ItemStack item = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName("§a§l[Empty Socket]");
            meta.setLore(Arrays.asList(
                    "§7This socket is ready!",
                    "",
                    "§eHold a gem and click here",
                    "§eto insert it into this socket"
            ));
            item.setItemMeta(meta);
            return item;
        }
    }

    /**
     * Create display for slot with no socket
     */
    private ItemStack createNoSocketDisplay() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§c§l[No Socket]");
        meta.setLore(Arrays.asList(
                "§7This slot has no socket",
                "",
                "§7Use §eAdd Sockets §7button",
                "§7to add sockets to your item"
        ));
        item.setItemMeta(meta);
        return item;
    }

    // ==================== STATIC METHODS ====================

    public static boolean isGemmingTableGUI(InventoryView view) {
        return view.getTitle() != null &&
                view.getTitle().equals("§5§lGemming Table") &&
                view.getTopInventory().getSize() == 54;
    }
}