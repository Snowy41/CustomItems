package com.mcbzh.customitems.abilities;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.generator.structure.Structure;
import org.bukkit.util.StructureSearchResult;

public class SnifferEggTrackerAbility implements Ability {

    private final Structure[] RARE_STRUCTURES = {
            Structure.ANCIENT_CITY,
            Structure.STRONGHOLD,
            Structure.MANSION
    };

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        Action action = interactEvent.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        player.sendMessage("§d§lSniffer Egg Tracker §7scanning...");

        // Check for each structure type
        Bukkit.getScheduler().runTaskAsynchronously(Bukkit.getPluginManager().getPlugin("CustomItems"), () -> {
            Location closest = null;
            String structureName = "";
            double closestDistance = Double.MAX_VALUE;

            for (Structure structure : RARE_STRUCTURES) {
                try {
                    StructureSearchResult result = player.getWorld().locateNearestStructure(
                            player.getLocation(),
                            structure,
                            500,
                            false
                    );

                    if (result != null) {
                        double distance = result.getLocation().distance(player.getLocation());
                        if (distance < closestDistance) {
                            closestDistance = distance;
                            closest = result.getLocation();
                            structureName = formatStructureName(structure);
                        }
                    }
                } catch (Exception e) {
                    // Structure not available in this dimension
                }
            }

            final Location finalClosest = closest;
            final String finalName = structureName;
            final double finalDistance = closestDistance;

            // Run on main thread
            Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("CustomItems"), () -> {
                if (finalClosest == null) {
                    player.sendMessage("§c§lNo rare structures found within 500 blocks!");
                } else {
                    String direction = getDirection(player, finalClosest);
                    player.sendMessage("§d§l" + finalName + " §7detected!");
                    player.sendMessage("§7Direction: §e" + direction);
                    player.sendMessage("§7Distance: §e" + (int) finalDistance + " blocks");

                    player.getWorld().spawnParticle(org.bukkit.Particle.ENCHANT,
                            player.getLocation().add(0, 2, 0), 100, 0.5, 0.5, 0.5, 0.1);
                }
            });
        });
    }

    private String formatStructureName(Structure structure) {
        String name = structure.getKey().getKey().replace("_", " ");
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    private String getDirection(Player player, Location target) {
        double dx = target.getX() - player.getLocation().getX();
        double dz = target.getZ() - player.getLocation().getZ();
        double angle = Math.toDegrees(Math.atan2(dz, dx)) - 90;

        if (angle < 0) angle += 360;

        if (angle >= 337.5 || angle < 22.5) return "North";
        if (angle >= 22.5 && angle < 67.5) return "Northeast";
        if (angle >= 67.5 && angle < 112.5) return "East";
        if (angle >= 112.5 && angle < 157.5) return "Southeast";
        if (angle >= 157.5 && angle < 202.5) return "South";
        if (angle >= 202.5 && angle < 247.5) return "Southwest";
        if (angle >= 247.5 && angle < 292.5) return "West";
        return "Northwest";
    }

    @Override
    public long getCooldown() {
        return 300000; // 5 minutes
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}