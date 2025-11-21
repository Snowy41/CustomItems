package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class DisguiseMaskAbility implements Ability {

    private static final Random random = new Random();
    private static final Map<UUID, Entity> activeDisguises = new HashMap<>();
    private static final Map<UUID, Integer> disguiseTasks = new HashMap<>();

    private static final List<EntityType> DISGUISE_MOBS = Arrays.asList(
            EntityType.ZOMBIE, EntityType.SKELETON, EntityType.CREEPER, EntityType.ENDERMAN,
            EntityType.SPIDER, EntityType.CHICKEN, EntityType.COW, EntityType.PIG,
            EntityType.SHEEP, EntityType.VILLAGER, EntityType.IRON_GOLEM
    );

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

        if (!player.isSneaking()) {
            player.sendMessage("§c§lDisguise Mask §7You must be sneaking to use this!");
            return;
        }

        // Remove existing disguise if active
        if (activeDisguises.containsKey(player.getUniqueId())) {
            removeDisguise(player);
        }

        // Random mob disguise
        EntityType disguiseType = DISGUISE_MOBS.get(random.nextInt(DISGUISE_MOBS.size()));

        // Apply invisibility effect for 60 seconds
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY,
                1200, // 60 seconds
                0,
                false,
                false,
                true
        ));

        // Spawn disguise mob at player location
        Location spawnLoc = player.getLocation();
        Entity disguiseMob = player.getWorld().spawnEntity(spawnLoc, disguiseType);

        // Configure the disguise mob
        disguiseMob.setInvulnerable(true);
        disguiseMob.setSilent(true);
        disguiseMob.setGravity(false);
        disguiseMob.setCustomNameVisible(false);

        // Make mob AI-less if it's a living entity
        if (disguiseMob instanceof Mob) {
            Mob mob = (Mob) disguiseMob;
            mob.setAware(false);
            mob.setAI(false);
        }

        // Store the disguise entity
        activeDisguises.put(player.getUniqueId(), disguiseMob);

        // Visual effects
        player.getWorld().spawnParticle(
                Particle.SMOKE,
                player.getLocation().add(0, 1, 0),
                50,
                0.5, 1, 0.5,
                0.1
        );
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1.0f, 1.0f);

        player.sendMessage("§8§lDisguise Mask §7activated! You appear as a §e" + formatMobName(disguiseType));
        player.sendMessage("§7Duration: §e60 seconds §7(breaks if you attack)");

        // Schedule task to update disguise position and monitor duration
        int taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(CustomItemsPlugin.getInstance(), new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;

                // Check if player is still online
                if (!player.isOnline()) {
                    removeDisguise(player);
                    Bukkit.getScheduler().cancelTask(disguiseTasks.get(player.getUniqueId()));
                    disguiseTasks.remove(player.getUniqueId());
                    return;
                }

                // Check if invisibility is still active
                if (!player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                    removeDisguise(player);
                    Bukkit.getScheduler().cancelTask(disguiseTasks.get(player.getUniqueId()));
                    disguiseTasks.remove(player.getUniqueId());
                    return;
                }

                // Update disguise mob position to follow player
                Entity disguise = activeDisguises.get(player.getUniqueId());
                if (disguise != null && disguise.isValid()) {
                    Location playerLoc = player.getLocation();
                    disguise.teleport(playerLoc);
                } else {
                    // Disguise mob was removed somehow, clean up
                    removeDisguise(player);
                    Bukkit.getScheduler().cancelTask(disguiseTasks.get(player.getUniqueId()));
                    disguiseTasks.remove(player.getUniqueId());
                    return;
                }

                // After 60 seconds (1200 ticks), end disguise
                if (ticks >= 1200) {
                    player.removePotionEffect(PotionEffectType.INVISIBILITY);
                    removeDisguise(player);
                    player.sendMessage("§8§lDisguise Mask §7effect ended!");

                    // Visual effect when disguise ends
                    player.getWorld().spawnParticle(
                            Particle.SMOKE,
                            player.getLocation().add(0, 1, 0),
                            30,
                            0.5, 1, 0.5,
                            0.1
                    );

                    Bukkit.getScheduler().cancelTask(disguiseTasks.get(player.getUniqueId()));
                    disguiseTasks.remove(player.getUniqueId());
                }
            }
        }, 1L, 1L); // Run every tick for smooth following

        disguiseTasks.put(player.getUniqueId(), taskId);

        interactEvent.setCancelled(true);
    }

    /**
     * Remove disguise for a player
     */
    public static void removeDisguise(Player player) {
        Entity disguise = activeDisguises.remove(player.getUniqueId());
        if (disguise != null && disguise.isValid()) {
            disguise.remove();
        }
    }

    /**
     * Clean up all active disguises (called on plugin disable)
     */
    public static void cleanup() {
        for (Entity disguise : activeDisguises.values()) {
            if (disguise != null && disguise.isValid()) {
                disguise.remove();
            }
        }
        activeDisguises.clear();

        for (Integer taskId : disguiseTasks.values()) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        disguiseTasks.clear();
    }

    private String formatMobName(EntityType type) {
        String[] words = type.name().toLowerCase().split("_");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 300000; // 5 minutes
    }
}