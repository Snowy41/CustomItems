// GemmingTableListener.java - FIXED TO ONLY HANDLE TOP INVENTORY
package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gui.GemmingTableGUI;
import com.mcbzh.customitems.managers.GemManager;
import com.mcbzh.customitems.managers.GemmingTableManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class GemmingTableListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final GemmingTableManager tableManager;
    private final GemManager gemManager;
    private final GemmingTableGUI gui;

    public GemmingTableListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.tableManager = plugin.getGemmingTableManager();
        this.gemManager = plugin.getGemManager();
        this.gui = new GemmingTableGUI(plugin);
    }

    /**
     * Handle clicking in the gemming table GUI
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onGUIClick(InventoryClickEvent event) {
        // Check if this is a gemming table GUI
        if (!GemmingTableGUI.isGemmingTableGUI(event.getView())) {
            return; // Not our GUI, ignore
        }

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();
        ItemStack clicked = event.getCurrentItem();
        ItemStack cursor = event.getCursor();
        Inventory topInv = event.getView().getTopInventory();
        ClickType clickType = event.getClick();

        plugin.getLogger().info("GUI Click - Slot: " + slot + ", Click Type: " + clickType +
                ", Top Inv Size: " + topInv.getSize() + ", Has Cursor: " + (cursor != null && cursor.getType() != Material.AIR));

        // ========== ALLOW PLAYER INVENTORY CLICKS (bottom inventory) ==========
        if (slot >= topInv.getSize()) {
            // Player is clicking in their own inventory
            if (clickType.isShiftClick()) {
                // Allow shift-clicking socketable items into slot 13
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                    // Check if it's a socketable item
                    if (plugin.getSocketManager().canHaveSockets(clickedItem)) {
                        // Check if slot 13 is empty
                        ItemStack slot13Item = topInv.getItem(13);
                        if (slot13Item == null || slot13Item.getType() == Material.AIR) {
                            // Allow the shift-click to proceed
                            plugin.getLogger().info("Allowing shift-click of socketable item to slot 13");

                            // Schedule update after the item moves
                            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                                if (player.getOpenInventory() != null &&
                                        GemmingTableGUI.isGemmingTableGUI(player.getOpenInventory())) {
                                    gui.handleUpdate(player, topInv);
                                }
                            }, 1L);
                            return; // Let vanilla handle the shift-click
                        }
                    }
                }

                // Block all other shift-clicks
                event.setCancelled(true);
                plugin.getLogger().info("Blocked shift-click from player inventory");
            }
            return; // Don't handle anything else in player inventory
        }

        // From this point on, we're ONLY dealing with top inventory (the GUI itself)

        // ========== ITEM SLOT (13) - Allow normal placement/removal ==========
        if (slot == 13) {
            // Allow placing items into slot 13
            // Allow taking items out of slot 13
            // Schedule an update for next tick to refresh gem slot displays
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.getOpenInventory() != null &&
                        GemmingTableGUI.isGemmingTableGUI(player.getOpenInventory())) {

                    plugin.getLogger().info("Scheduled update triggered for item slot change");
                    gui.handleUpdate(player, topInv);
                }
            }, 1L);
            return; // Let vanilla handle the click
        }

        // ========== GEM SLOTS (21, 22, 23) - Special handling for gem insertion ==========
        if (slot == 21 || slot == 22 || slot == 23) {
            event.setCancelled(true); // Cancel ALL clicks on gem slots by default
            plugin.getLogger().info("Gem slot clicked: " + slot);

            // Get current slot content
            ItemStack slotItem = topInv.getItem(slot);

            // Only allow placing gems from cursor
            if (cursor != null && cursor.getType() != Material.AIR && gemManager.isGem(cursor)) {
                plugin.getLogger().info("Player trying to insert gem into slot " + slot);

                // Check if this is an empty socket (lime glass pane) or no socket (barrier)
                if (slotItem != null) {
                    if (slotItem.getType() == Material.BARRIER) {
                        // No socket exists
                        player.sendMessage("§c§l✘ §7This slot has no socket! Use Add Sockets button first.");
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
                        return;
                    } else if (slotItem.getType() == Material.LIME_STAINED_GLASS_PANE) {
                        // Empty socket - allow insertion
                        plugin.getLogger().info("Empty socket detected, calling handleGemInsertion");
                        gui.handleGemInsertion(player, topInv, slot);
                        return;
                    } else if (gemManager.isGem(slotItem)) {
                        // Already has a gem
                        player.sendMessage("§c§l✘ §7This socket already has a gem! Use Extract Gem button first.");
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
                        return;
                    }
                }

                // Try insertion anyway (will validate in handleGemInsertion)
                plugin.getLogger().info("Attempting gem insertion anyway");
                gui.handleGemInsertion(player, topInv, slot);
                return;
            }

            // Trying to take items out - not allowed
            if (clicked != null && clicked.getType() != Material.AIR) {
                // Check if it's a display item or actual gem
                if (gemManager.isGem(clicked) && clicked.getType() != Material.LIME_STAINED_GLASS_PANE && clicked.getType() != Material.BARRIER) {
                    player.sendMessage("§c§l✘ §7Use the Extract Gem button to remove gems!");
                } else {
                    player.sendMessage("§c§l✘ §7You cannot take this item!");
                }
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.5f, 1.0f);
                return;
            }

            // All other interactions - cancel them
            return;
        }

        // ========== FUNCTIONAL BUTTONS - Handle clicks ==========
        if (slot == 29 || slot == 31 || slot == 33) {
            event.setCancelled(true);
            if (clicked != null && clicked.getType() != Material.AIR) {
                plugin.getLogger().info("Functional button clicked: " + slot);
                gui.handleClick(player, topInv, slot, clicked);
            }
            return;
        }

        // ========== ALL OTHER SLOTS - Cancel completely (background glass panes) ==========
        event.setCancelled(true);
        plugin.getLogger().info("Other slot clicked (cancelled): " + slot);
    }

    /**
     * Prevent dragging items into GUI slots
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onGUIDrag(InventoryDragEvent event) {
        if (!GemmingTableGUI.isGemmingTableGUI(event.getView())) {
            return;
        }

        // Check if any dragged slots are in the top inventory
        Inventory topInv = event.getView().getTopInventory();
        for (int slot : event.getRawSlots()) {
            if (slot < topInv.getSize()) {
                // Dragging into GUI - cancel it completely
                event.setCancelled(true);
                plugin.getLogger().info("Blocked drag into GUI slot " + slot);
                return;
            }
        }
    }

    /**
     * Handle closing the GUI - return items to player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onGUIClose(InventoryCloseEvent event) {
        if (!GemmingTableGUI.isGemmingTableGUI(event.getView())) {
            return;
        }

        Player player = (Player) event.getPlayer();
        Inventory inv = event.getInventory();

        plugin.getLogger().info("Player " + player.getName() + " closing gemming table GUI");

        // Return item from slot 13
        ItemStack item = inv.getItem(13);
        if (item != null && item.getType() != Material.AIR) {
            // Give item back to player
            player.getInventory().addItem(item);
            inv.setItem(13, null); // Clear the slot
            plugin.getLogger().info("Returned item from slot 13");
        }

        // Return any loose gems in gem slots (21, 22, 23)
        // These would be gems that were placed but not yet inserted
        for (int slot : new int[]{21, 22, 23}) {
            ItemStack gemItem = inv.getItem(slot);

            // Only return actual gem items, not display items (barrier, glass pane)
            if (gemItem != null &&
                    gemItem.getType() != Material.AIR &&
                    gemItem.getType() != Material.BARRIER &&
                    gemItem.getType() != Material.LIME_STAINED_GLASS_PANE &&
                    gemItem.getType() != Material.LIGHT_GRAY_STAINED_GLASS_PANE &&
                    gemManager.isGem(gemItem)) {

                player.getInventory().addItem(gemItem);
                inv.setItem(slot, null); // Clear the slot
                plugin.getLogger().info("Returned gem from slot " + slot);
            }
        }

        plugin.getLogger().info("Gemming table GUI closed successfully");
    }
}