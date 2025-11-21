package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;

public class PrismarineShardSonarAbility implements Ability {

    private static final Set<Material> UNDERWATER_STRUCTURES = new HashSet<>();

    static {
        // Ocean monuments
        UNDERWATER_STRUCTURES.add(Material.PRISMARINE);
        UNDERWATER_STRUCTURES.add(Material.PRISMARINE_BRICKS);
        UNDERWATER_STRUCTURES.add(Material.DARK_PRISMARINE);
        UNDERWATER_STRUCTURES.add(Material.SEA_LANTERN);

        // Shipwrecks
        UNDERWATER_STRUCTURES.add(Material.OAK_PLANKS);
        UNDERWATER_STRUCTURES.add(Material.SPRUCE_PLANKS);
        UNDERWATER_STRUCTURES.add(Material.CHEST);

        // Ocean ruins
        UNDERWATER_STRUCTURES.add(Material.CHISELED_SANDSTONE);
        UNDERWATER_STRUCTURES.add(Material.CUT_SANDSTONE);
        UNDERWATER_STRUCTURES.add(Material.SANDSTONE);
        UNDERWATER_STRUCTURES.add(Material.MAGMA_BLOCK);
    }

    @Override
    public void execute(Player player, Event event) {
        int range = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.prismarine_shard_sonar.range", 100);
        int duration = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.prismarine_shard_sonar.duration", 30);

        // Play sonar sound
        player.playSound(player.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_CURSE, 0.5f, 1.5f);
        player.sendMessage("§3§l[Prismarine Sonar] §7Scanning underwater structures...");

        // Sonar wave effect
        new BukkitRunnable() {
            double radius = 0;

            @Override
            public void run() {
                if (radius > range) {
                    this.cancel();
                    return;
                }

                // Create expanding circle of particles
                for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 16) {
                    double x = player.getLocation().getX() + radius * Math.cos(angle);
                    double z = player.getLocation().getZ() + radius * Math.sin(angle);
                    double y = player.getLocation().getY();

                    Location particleLoc = new Location(player.getWorld(), x, y, z);
                    player.getWorld().spawnParticle(Particle.BUBBLE_POP, particleLoc, 1, 0, 0, 0, 0);
                }

                radius += 2;
            }
        }.runTaskTimer(CustomItemsPlugin.getInstance(), 0L, 2L);

        // Highlight underwater structures
        new BukkitRunnable() {
            int ticks = 0;
            Set<Location> structureBlocks = new HashSet<>();

            {
                // Find structure blocks
                Location center = player.getLocation();
                for (int x = -range; x <= range; x++) {
                    for (int y = -range; y <= range; y++) {
                        for (int z = -range; z <= range; z++) {
                            Location loc = center.clone().add(x, y, z);
                            Block block = loc.getBlock();

                            // Check if it's an underwater structure block
                            if (UNDERWATER_STRUCTURES.contains(block.getType())) {
                                // Check if it's actually underwater or near water
                                if (isNearWater(block)) {
                                    structureBlocks.add(loc);
                                }
                            }
                        }
                    }
                }

                player.sendMessage("§3§l[Prismarine Sonar] §7Found " + structureBlocks.size() + " structure blocks!");
            }

            @Override
            public void run() {
                if (ticks >= duration * 20) {
                    this.cancel();
                    player.sendMessage("§3§l[Prismarine Sonar] §7Scan complete.");
                    return;
                }

                // Show particles at structure locations every 10 ticks
                if (ticks % 10 == 0) {
                    for (Location loc : structureBlocks) {
                        // Only show particles for blocks within render distance
                        if (loc.distance(player.getLocation()) <= 64) {
                            player.getWorld().spawnParticle(Particle.WAX_ON,
                                    loc.clone().add(0.5, 0.5, 0.5), 2, 0.3, 0.3, 0.3, 0);
                        }
                    }
                }

                ticks++;
            }
        }.runTaskTimer(CustomItemsPlugin.getInstance(), 40L, 1L);
    }

    private boolean isNearWater(Block block) {
        // Check if block is in water or near water
        if (block.getType() == Material.WATER) return true;

        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    Block nearby = block.getRelative(x, y, z);
                    if (nearby.getType() == Material.WATER) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public long getCooldown() {
        return CustomItemsPlugin.getInstance()
                .getConfig().getLong("items.prismarine_shard_sonar.cooldown", 120) * 1000;
    }
}