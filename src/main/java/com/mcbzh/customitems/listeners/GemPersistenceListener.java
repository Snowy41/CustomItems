// GemPersistenceListener.java - Ensures gems persist through restarts/updates
package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.managers.SocketManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * This listener ensures that gem data persists through:
 * - Server restarts
 * - Plugin reloads
 * - Item transfers between players
 * - Crashes and unexpected shutdowns
 *
 * The gem data is stored in the item's PersistentDataContainer,
 * which is saved with the item NBT data automatically by Minecraft.
 * This listener validates and reapplies gem stats when needed.
 */
public class GemPersistenceListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final SocketManager socketManager;

    public GemPersistenceListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.socketManager = plugin.getSocketManager();
    }

    /**
     * When a player joins, validate all socketed items in their inventory
     * This ensures gem stats are properly applied after server restart
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Schedule validation for next tick (after player fully loads)
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            validatePlayerInventory(player);
        }, 20L); // 1 second delay
    }

    /**
     * Validate item when player switches held item
     * Ensures gem stats are active
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getNewSlot());

        if (item != null && socketManager.hasSocketData(item)) {
            validateAndRepairItem(item, player.getName());
        }
    }

    /**
     * Validate item when player picks it up
     * Ensures gem data persists through item drops/pickups
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        ItemStack item = event.getItem().getItemStack();

        if (socketManager.hasSocketData(item)) {
            // Schedule validation for next tick
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                validateAndRepairItem(item, player.getName());
            }, 1L);
        }
    }

    /**
     * Validate item when clicked in inventory
     * Catches items being moved around
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCurrentItem();

        if (item != null && socketManager.hasSocketData(item)) {
            // Schedule validation for next tick
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                validateAndRepairItem(item, player.getName());
            }, 1L);
        }
    }

    /**
     * Validate all items in a player's inventory
     */
    private void validatePlayerInventory(Player player) {
        int repairedCount = 0;

        // Check main inventory
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && socketManager.hasSocketData(item)) {
                if (validateAndRepairItem(item, player.getName())) {
                    repairedCount++;
                }
            }
        }

        // Check armor
        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null && socketManager.hasSocketData(item)) {
                if (validateAndRepairItem(item, player.getName())) {
                    repairedCount++;
                }
            }
        }

        // Check offhand
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (offhand != null && socketManager.hasSocketData(offhand)) {
            if (validateAndRepairItem(offhand, player.getName())) {
                repairedCount++;
            }
        }

        if (repairedCount > 0) {
            plugin.getLogger().info("Validated and repaired " + repairedCount +
                    " socketed items for player " + player.getName());
        }
    }

    /**
     * Validate and repair a single item's gem data
     * Returns true if item was repaired
     */
    private boolean validateAndRepairItem(ItemStack item, String playerName) {
        if (item == null || !socketManager.hasSocketData(item)) {
            return false;
        }

        try {
            List<GemType> installedGems = socketManager.getInstalledGems(item);

            // Check if item has gems but might be missing stats
            boolean hasGems = false;
            for (GemType gem : installedGems) {
                if (gem != null) {
                    hasGems = true;
                    break;
                }
            }

            if (hasGems) {
                // Force reapply gem stats to ensure they're correct
                // This is safe because SocketManager removes old stats before applying
                socketManager.reapplyAllGemStats(item);

                plugin.getLogger().info("Validated gem data for " + item.getType() +
                        " belonging to " + playerName + " - " + installedGems.size() + " sockets");
                return true;
            }

        } catch (Exception e) {
            plugin.getLogger().warning("Failed to validate item for " + playerName + ": " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
}