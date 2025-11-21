package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.managers.DataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Handles edge cases when players disconnect or die with open backpacks
 */
public class PlayerStateListener implements Listener {

    private final CustomItemsPlugin plugin;

    public PlayerStateListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Save backpack if player disconnects with it open
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Check if player has a backpack open
        if (player.hasMetadata("current_backpack_id")) {
            String backpackId = player.getMetadata("current_backpack_id").get(0).asString();

            // Get the open inventory - FIXED: Use getView().getTitle() instead
            Inventory openInventory = player.getOpenInventory().getTopInventory();
            String title = player.getOpenInventory().getTitle();

            if (openInventory != null && title.equals("§e§lPortable Backpack")) {
                ItemStack[] contents = openInventory.getContents();

                // Validate and save
                boolean foundIllegalItem = false;
                for (int i = 0; i < contents.length; i++) {
                    if (isBackpack(contents[i])) {
                        contents[i] = null;
                        foundIllegalItem = true;
                    }
                }

                // Save the backpack
                DataManager dataManager = plugin.getDataManager();
                dataManager.saveBackpackData(player.getUniqueId(), backpackId, contents);

                plugin.getLogger().info("Auto-saved backpack " + backpackId + " for disconnecting player " + player.getName());
            }

            // Clean up metadata
            player.removeMetadata("current_backpack_id", plugin);
        }

        // Clean up any cooldowns older than 1 hour to prevent file bloat
        plugin.getDataManager().clearExpiredCooldowns(player.getUniqueId());
    }

    /**
     * FIXED: Handle player death with open backpack
     * Close backpack inventory and save contents
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        // Check if player has a backpack open
        if (player.hasMetadata("current_backpack_id")) {
            String backpackId = player.getMetadata("current_backpack_id").get(0).asString();

            // Get the open inventory
            Inventory openInventory = player.getOpenInventory().getTopInventory();
            String title = player.getOpenInventory().getTitle();
            if (openInventory != null && title.equals("§e§lPortable Backpack")) {
                ItemStack[] contents = openInventory.getContents();

                // Validate and save
                for (int i = 0; i < contents.length; i++) {
                    if (isBackpack(contents[i])) {
                        contents[i] = null;
                    }
                }

                // Save the backpack
                DataManager dataManager = plugin.getDataManager();
                dataManager.saveBackpackData(player.getUniqueId(), backpackId, contents);

                plugin.getLogger().info("Auto-saved backpack " + backpackId + " for dying player " + player.getName());

                // Close the inventory
                player.closeInventory();
            }

            // Clean up metadata
            player.removeMetadata("current_backpack_id", plugin);
        }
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