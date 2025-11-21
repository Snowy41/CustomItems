package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RealityAnchorAbility implements Ability {

    private static final Map<UUID, Location> activeAnchors = new HashMap<>();
    private static final Map<UUID, Integer> anchorTasks = new HashMap<>();

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

        // Check if player already has an active anchor
        if (activeAnchors.containsKey(player.getUniqueId())) {
            player.sendMessage("§cYou already have an active Reality Anchor!");
            return;
        }

        Location anchorLoc = player.getLocation().clone();
        activeAnchors.put(player.getUniqueId(), anchorLoc);

        // Visual effect
        player.getWorld().spawnParticle(
                Particle.END_ROD,
                anchorLoc.clone().add(0, 1, 0),
                50,
                2, 2, 2,
                0.1
        );
        player.getWorld().playSound(anchorLoc, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 0.8f);

        player.sendMessage("§6§lReality Anchor §7deployed!");
        player.sendMessage("§7Teleportation blocked in 16 block radius for 60 seconds!");

        // Schedule periodic visual effects and duration
        int taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(CustomItemsPlugin.getInstance(), new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks += 20; // Increment by 1 second worth of ticks

                // Visual effects every second
                anchorLoc.getWorld().spawnParticle(
                        Particle.END_ROD,
                        anchorLoc.clone().add(0, 0.5, 0),
                        5,
                        0.5, 0.5, 0.5,
                        0.01
                );

                // After 60 seconds (1200 ticks), remove anchor
                if (ticks >= 1200) {
                    removeAnchor(player.getUniqueId());
                    player.sendMessage("§6§lReality Anchor §7has expired!");

                    // Final visual effect
                    anchorLoc.getWorld().spawnParticle(
                            Particle.SMOKE,
                            anchorLoc.clone().add(0, 1, 0),
                            30,
                            1, 1, 1,
                            0.1
                    );
                    anchorLoc.getWorld().playSound(anchorLoc, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 0.8f);
                }
            }
        }, 20L, 20L); // Run every second

        anchorTasks.put(player.getUniqueId(), taskId);

        interactEvent.setCancelled(true);
    }

    public static boolean isNearAnchor(Location location) {
        for (Location anchorLoc : activeAnchors.values()) {
            if (anchorLoc.getWorld().equals(location.getWorld())) {
                if (anchorLoc.distance(location) <= 16) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void removeAnchor(UUID playerUUID) {
        activeAnchors.remove(playerUUID);

        if (anchorTasks.containsKey(playerUUID)) {
            Bukkit.getScheduler().cancelTask(anchorTasks.get(playerUUID));
            anchorTasks.remove(playerUUID);
        }
    }

    public static void cleanup() {
        activeAnchors.clear();
        for (Integer taskId : anchorTasks.values()) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        anchorTasks.clear();
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 120000; // 2 minutes
    }
}
