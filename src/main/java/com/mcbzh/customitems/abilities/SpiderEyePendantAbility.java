package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SpiderEyePendantAbility implements Ability {

    private static final Map<UUID, BukkitTask> ACTIVE_TASKS = new ConcurrentHashMap<>();

    @Override
    public void execute(Player player, Event event) {
        UUID uuid = player.getUniqueId();

        // If already running, don't start another task
        if (ACTIVE_TASKS.containsKey(uuid)) {
            return;
        }

        // Start a continuous task that runs while pendant is in hotbar
        int range = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.spider_eye_pendant.health_bar_range", 20);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                // Check if player still has the pendant in hotbar
                if (!player.isOnline() || !hasSpiderEyePendantInHotbar(player)) {
                    // Clean up health bars when pendant is removed
                    cleanupHealthBars(player, range);
                    this.cancel();
                    ACTIVE_TASKS.remove(uuid);
                    return;
                }

                // Update health bars every tick
                player.getNearbyEntities(range, range, range).stream()
                        .filter(entity -> entity instanceof Monster)
                        .forEach(entity -> {
                            LivingEntity mob = (LivingEntity) entity;
                            double health = mob.getHealth();
                            double maxHealth = mob.getMaxHealth();
                            String healthBar = createHealthBar(health, maxHealth);

                            mob.setCustomName(healthBar);
                            mob.setCustomNameVisible(true);
                        });
            }
        }.runTaskTimer(CustomItemsPlugin.getInstance(), 0L, 20L); // Update every second

        ACTIVE_TASKS.put(uuid, task);
    }

    private boolean hasSpiderEyePendantInHotbar(Player player) {
        for (int i = 0; i < 9; i++) {
            if (CustomItemsPlugin.getInstance().getItemManager()
                    .isCustomItem(player.getInventory().getItem(i), "spider_eye_pendant")) {
                return true;
            }
        }
        return false;
    }

    private static void cleanupHealthBars(Player player, int range) {
        // Remove custom names from nearby monsters when pendant is removed
        player.getNearbyEntities(range, range, range).stream()
                .filter(entity -> entity instanceof Monster)
                .forEach(entity -> {
                    LivingEntity mob = (LivingEntity) entity;
                    mob.setCustomNameVisible(false);
                    mob.setCustomName(null);
                });
    }

    private String createHealthBar(double health, double maxHealth) {
        int barLength = 10;
        int filledBars = (int) ((health / maxHealth) * barLength);

        StringBuilder bar = new StringBuilder("§c❤ §f");
        for (int i = 0; i < barLength; i++) {
            if (i < filledBars) {
                bar.append("§a▮");
            } else {
                bar.append("§7▯");
            }
        }
        bar.append(" §f").append(String.format("%.1f", health)).append("/").append(String.format("%.1f", maxHealth));

        return bar.toString();
    }

    @Override
    public long getCooldown() {
        return 0;
    }

    // Call this method when plugin disables to cleanup all tasks
    public static void cleanupAllTasks() {
        ACTIVE_TASKS.values().forEach(BukkitTask::cancel);
        ACTIVE_TASKS.clear();
    }

    /**
     * Immediately cleanup health bars for a player if they no longer have the pendant
     * @param player The player to check
     */
    public static void cleanupIfRemoved(Player player) {
        UUID uuid = player.getUniqueId();
        
        // Check if player has pendant in hotbar
        boolean hasPendant = false;
        for (int i = 0; i < 9; i++) {
            if (CustomItemsPlugin.getInstance().getItemManager()
                    .isCustomItem(player.getInventory().getItem(i), "spider_eye_pendant")) {
                hasPendant = true;
                break;
            }
        }
        
        // If no pendant and task is running, cleanup immediately
        if (!hasPendant && ACTIVE_TASKS.containsKey(uuid)) {
            int range = CustomItemsPlugin.getInstance()
                    .getConfig().getInt("items.spider_eye_pendant.health_bar_range", 20);
            
            // Cancel the task
            BukkitTask task = ACTIVE_TASKS.remove(uuid);
            if (task != null) {
                task.cancel();
            }
            
            // Cleanup all health bars immediately
            cleanupHealthBars(player, range);
        }
    }
}
