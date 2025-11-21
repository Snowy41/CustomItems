package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.SpiderEyePendantAbility;
import com.mcbzh.customitems.managers.DataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryListener implements Listener {

    private final CustomItemsPlugin plugin;

    public InventoryListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;

        Player player = (Player) event.getPlayer();
        String title = event.getView().getTitle();

        // Save backpack contents with persistent storage system
        if (title.equals("§e§lPortable Backpack")) {
            saveBackpackContents(player, event);
        }

        // Check if spider eye pendant was removed
        SpiderEyePendantAbility.cleanupIfRemoved(player);
    }

    /**
     * Saves backpack contents to persistent storage using DataManager
     */
    private void saveBackpackContents(Player player, InventoryCloseEvent event) {
        // Get the backpack ID from player metadata (set when backpack was opened)
        if (!player.hasMetadata("current_backpack_id")) {
            plugin.getLogger().warning("Player " + player.getName() + " closed backpack without metadata!");
            return;
        }

        // Get the unique backpack ID
        String backpackId = player.getMetadata("current_backpack_id").get(0).asString();

        // Get the inventory contents
        ItemStack[] contents = event.getInventory().getContents();

        // FIXED: Validate contents - remove any backpacks that somehow got in
        boolean foundIllegalItem = false;
        for (int i = 0; i < contents.length; i++) {
            if (isBackpack(contents[i])) {
                contents[i] = null; // Remove the backpack
                foundIllegalItem = true;
            }
        }

        if (foundIllegalItem) {
            player.sendMessage("§c§lBackpacks cannot be stored inside backpacks! They were removed.");
        }

        // Save to persistent storage using DataManager
        DataManager dataManager = plugin.getDataManager();
        dataManager.saveBackpackData(player.getUniqueId(), backpackId, contents);

        // Clean up metadata
        player.removeMetadata("current_backpack_id", plugin);

        plugin.getLogger().info("Saved backpack " + backpackId + " for player " + player.getName());
    }

    /**
     * FIXED: Prevent backpacks from being placed inside backpacks
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        // Check if player is interacting with a backpack inventory
        if (title.equals("§e§lPortable Backpack")) {
            ItemStack cursor = event.getCursor();
            ItemStack clicked = event.getCurrentItem();

            // Check if trying to place a backpack into a backpack
            if (isBackpack(cursor) || isBackpack(clicked)) {
                // Prevent if they're trying to put a backpack INTO the backpack
                if (event.getClickedInventory() != null &&
                        event.getClickedInventory().equals(event.getView().getTopInventory()) &&
                        isBackpack(cursor)) {
                    event.setCancelled(true);
                    player.sendMessage("§c§lYou cannot put a backpack inside another backpack!");
                    return;
                }

                // Also prevent shift-clicking backpacks into the backpack
                if (event.isShiftClick() && isBackpack(clicked) &&
                        event.getClickedInventory() != null &&
                        event.getClickedInventory().equals(player.getInventory())) {
                    event.setCancelled(true);
                    player.sendMessage("§c§lYou cannot put a backpack inside another backpack!");
                    return;
                }
            }
        }

        // Schedule cleanup check after the click is processed
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            SpiderEyePendantAbility.cleanupIfRemoved(player);
        });
    }

    /**
     * FIXED: Prevent backpacks from being dragged into backpacks
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        // Check if player is interacting with a backpack inventory
        if (title.equals("§e§lPortable Backpack")) {
            ItemStack draggedItem = event.getOldCursor();

            // Check if dragging a backpack
            if (isBackpack(draggedItem)) {
                // Check if any of the drag slots are in the backpack inventory
                for (int slot : event.getRawSlots()) {
                    if (slot < event.getView().getTopInventory().getSize()) {
                        event.setCancelled(true);
                        player.sendMessage("§c§lYou cannot put a backpack inside another backpack!");
                        return;
                    }
                }
            }
        }

        // Schedule cleanup check after the drag is processed
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            SpiderEyePendantAbility.cleanupIfRemoved(player);
        });
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        // Schedule cleanup check after the drop is processed
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            SpiderEyePendantAbility.cleanupIfRemoved(player);
        });
    }

    /**
     * Helper method to check if an ItemStack is a backpack
     */
    private boolean isBackpack(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        String itemId = plugin.getItemManager().getCustomItemId(item);
        return itemId != null && (itemId.equals("portable_backpack") || itemId.equals("ender_backpack"));
    }
}