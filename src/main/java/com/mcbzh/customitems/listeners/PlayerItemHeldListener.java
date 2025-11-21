package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import com.mcbzh.customitems.abilities.SpiderEyePendantAbility;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerItemHeldListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final Map<UUID, Integer> activeTasks;
    private final Map<String, Integer> armorTasks;

    public PlayerItemHeldListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.activeTasks = new HashMap<>();
        this.armorTasks = new HashMap<>();
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());

        // Cancel previous task if exists
        cancelTask(player.getUniqueId());

        if (newItem == null) return;

        String itemId = plugin.getItemManager().getCustomItemId(newItem);

        if (itemId == null) return;

        // Start periodic task for certain items
        if (itemId.equals("magnet_ring")) {
            startPeriodicAbility(player, itemId);
        }

        // Trigger spider eye pendant if it's now in hotbar
        checkForSpiderEyePendant(player);

        // Check if spider eye pendant was removed (cleanup health bars immediately)
        SpiderEyePendantAbility.cleanupIfRemoved(player);

        // Check for armor effects
        checkArmorEffects(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        cancelTask(uuid);

        armorTasks.entrySet().removeIf(entry -> {
            if (entry.getKey().startsWith(uuid.toString())) {
                Bukkit.getScheduler().cancelTask(entry.getValue());
                return true;
            }
            return false;
        });
    }

    private void cancelTask(UUID uuid) {
        if (activeTasks.containsKey(uuid)) {
            Bukkit.getScheduler().cancelTask(activeTasks.get(uuid));
            activeTasks.remove(uuid);
        }
    }

    private void checkForSpiderEyePendant(Player player) {
        // Check if spider eye pendant is in hotbar
        for (int i = 0; i < 9; i++) {
            if (plugin.getItemManager().isCustomItem(player.getInventory().getItem(i), "spider_eye_pendant")) {
                // Trigger the ability
                Ability ability = plugin.getAbilityManager().getAbility("spider_eye_pendant");
                if (ability != null) {
                    ability.execute(player, null);
                }
                return;
            }
        }
    }

    private void startPeriodicAbility(Player player, String itemId) {
        Ability ability = plugin.getAbilityManager().getAbility(itemId);

        if (ability == null) {
            return;
        }

        int taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    activeTasks.remove(player.getUniqueId());
                    return;
                }

                ItemStack heldItem = player.getInventory().getItemInMainHand();
                String currentId = plugin.getItemManager().getCustomItemId(heldItem);

                if (!itemId.equals(currentId)) {
                    cancel();
                    activeTasks.remove(player.getUniqueId());
                    return;
                }

                if (ability.canUse(player)) {
                    ability.execute(player, null);
                }
            }
        }.runTaskTimer(plugin, 0L, 10L).getTaskId();

        activeTasks.put(player.getUniqueId(), taskId);
    }

    private void checkArmorEffects(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null) {
            String helmetId = plugin.getItemManager().getCustomItemId(helmet);
            if (helmetId != null) {
                Ability ability = plugin.getAbilityManager().getAbility(helmetId);
                if (ability != null && ability.canUse(player)) {
                    startArmorEffectTask(player, helmetId, "helmet");
                }
            }
        }

        ItemStack boots = player.getInventory().getBoots();
        if (boots != null) {
            String bootsId = plugin.getItemManager().getCustomItemId(boots);
            if (bootsId != null) {
                Ability ability = plugin.getAbilityManager().getAbility(bootsId);
                if (ability != null && ability.canUse(player)) {
                    startArmorEffectTask(player, bootsId, "boots");
                }
            }
        }
    }

    private void startArmorEffectTask(Player player, String itemId, String slot) {
        String taskKey = player.getUniqueId() + ":" + slot;

        if (armorTasks.containsKey(taskKey)) {
            Bukkit.getScheduler().cancelTask(armorTasks.get(taskKey));
        }

        int taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    armorTasks.remove(taskKey);
                    return;
                }

                ItemStack armorPiece = slot.equals("helmet") ?
                        player.getInventory().getHelmet() :
                        player.getInventory().getBoots();

                if (armorPiece == null ||
                        !itemId.equals(plugin.getItemManager().getCustomItemId(armorPiece))) {
                    cancel();
                    armorTasks.remove(taskKey);
                    return;
                }

                Ability ability = plugin.getAbilityManager().getAbility(itemId);
                if (ability != null && ability.canUse(player)) {
                    ability.execute(player, null);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L).getTaskId();

        armorTasks.put(taskKey, taskId);
    }
}
