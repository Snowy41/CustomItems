package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MiningSpeedListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey speedKey;
    private final Map<UUID, Integer> activeHaste = new HashMap<>();

    public MiningSpeedListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.speedKey = new NamespacedKey(plugin, "mining_speed_bonus");

        // Check every second for active mining speed bonuses
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::updateHasteEffects, 0L, 20L);
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();

        // Delay by 1 tick to ensure the item switch has completed
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            ItemStack newItem = player.getInventory().getItem(event.getNewSlot());
            updateMiningSpeed(player, newItem);
        }, 1L);
    }

    // ADDED: Clean up when player leaves
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        activeHaste.remove(event.getPlayer().getUniqueId());
    }

    private void updateMiningSpeed(Player player, ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            removeHaste(player);
            return;
        }

        if (!plugin.getSocketManager().hasSocketData(item)) {
            removeHaste(player);
            return;
        }

        Double speedBonus = item.getItemMeta()
                .getPersistentDataContainer()
                .get(speedKey, PersistentDataType.DOUBLE);

        if (speedBonus == null || speedBonus <= 0) {
            removeHaste(player);
            return;
        }

        // Convert speed bonus to Haste level
        // 10% = Haste I (level 0), 20% = Haste II (level 1), 30% = Haste III (level 2)
        int hasteLevel = (int) Math.ceil(speedBonus * 10) - 1;
        hasteLevel = Math.max(0, Math.min(hasteLevel, 2)); // Clamp to 0-2

        activeHaste.put(player.getUniqueId(), hasteLevel);
        applyHaste(player, hasteLevel);
    }

    private void updateHasteEffects() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();

            if (activeHaste.containsKey(uuid)) {
                ItemStack heldItem = player.getInventory().getItemInMainHand();

                // Verify they still have the item with mining speed
                if (heldItem != null && heldItem.hasItemMeta() &&
                        plugin.getSocketManager().hasSocketData(heldItem)) {

                    Double speedBonus = heldItem.getItemMeta()
                            .getPersistentDataContainer()
                            .get(speedKey, PersistentDataType.DOUBLE);

                    if (speedBonus != null && speedBonus > 0) {
                        applyHaste(player, activeHaste.get(uuid));
                        continue;
                    }
                }

                // Item changed or lost mining speed bonus
                removeHaste(player);
            }
        }
    }

    private void applyHaste(Player player, int level) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.HASTE,
                60, // 3 seconds duration (reapplied every second)
                level,
                true,  // ambient
                false, // show particles: false
                false  // show icon: false
        ));
    }

    private void removeHaste(Player player) {
        activeHaste.remove(player.getUniqueId());
        player.removePotionEffect(PotionEffectType.HASTE);
    }

    public void cleanup() {
        activeHaste.clear();
    }
}