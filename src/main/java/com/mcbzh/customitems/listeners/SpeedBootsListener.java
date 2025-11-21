package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

/**
 * Listener to handle removing speed effect when speed boots are unequipped
 */
public class SpeedBootsListener implements Listener {

    private final CustomItemsPlugin plugin;

    public SpeedBootsListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Check if an item is speed boots
     */
    private boolean isSpeedBoots(ItemStack item) {
        if (item == null) return false;
        String customId = plugin.getItemManager().getCustomItemId(item);
        return "speed_boots".equals(customId);
    }

    /**
     * Check if player is wearing speed boots
     */
    private boolean isWearingSpeedBoots(Player player) {
        ItemStack boots = player.getInventory().getBoots();
        return isSpeedBoots(boots);
    }

    /**
     * Remove speed effect from player if they're no longer wearing speed boots
     */
    private void checkAndRemoveSpeed(Player player) {
        // Schedule for next tick to ensure inventory has updated
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!isWearingSpeedBoots(player)) {
                // Only remove Speed II effect (amplifier 1)
                // Don't remove if they have Speed I or Speed III+ from other sources
                if (player.hasPotionEffect(PotionEffectType.SPEED)) {
                    var effect = player.getPotionEffect(PotionEffectType.SPEED);
                    if (effect != null && effect.getAmplifier() == 1) {
                        player.removePotionEffect(PotionEffectType.SPEED);
                        plugin.getLogger().info("Removed Speed II effect from " + player.getName() + " (boots unequipped)");
                    }
                }
            }
        }, 1L);
    }

    /**
     * Handle inventory clicks (including armor slots)
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        // Check if the clicked slot is the boots slot (36 = boots in player inventory)
        if (event.getSlot() == 36 && event.getClickedInventory() == player.getInventory()) {
            ItemStack current = event.getCurrentItem();
            ItemStack cursor = event.getCursor();

            // Check if speed boots are being removed or replaced
            if (isSpeedBoots(current)) {
                checkAndRemoveSpeed(player);
            }
            // Check if speed boots are being equipped
            else if (isSpeedBoots(cursor)) {
                // Speed will be applied by the main ability system
                plugin.getLogger().info("Speed boots equipped by " + player.getName());
            }
        }
        // Also check for shift-clicks that might move boots
        else if (event.isShiftClick()) {
            ItemStack clicked = event.getCurrentItem();
            if (isSpeedBoots(clicked)) {
                // Might be equipping or unequipping
                checkAndRemoveSpeed(player);
            }
        }
    }

    /**
     * Handle dropping speed boots
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemDrop(PlayerDropItemEvent event) {
        if (isSpeedBoots(event.getItemDrop().getItemStack())) {
            checkAndRemoveSpeed(event.getPlayer());
        }
    }

    /**
     * Handle speed boots breaking
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemBreak(PlayerItemBreakEvent event) {
        if (isSpeedBoots(event.getBrokenItem())) {
            checkAndRemoveSpeed(event.getPlayer());
        }
    }

    /**
     * Clean up effects when player quits
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // Remove the speed effect to prevent it carrying over
        if (player.hasPotionEffect(PotionEffectType.SPEED)) {
            var effect = player.getPotionEffect(PotionEffectType.SPEED);
            if (effect != null && effect.getAmplifier() == 1) {
                player.removePotionEffect(PotionEffectType.SPEED);
            }
        }
    }
}