package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

public class BardsLuteAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public BardsLuteAbility(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        // Get TeamsPlugin via soft dependency
        Plugin teamsPlugin = Bukkit.getPluginManager().getPlugin("TeamsPlugin");

        if (teamsPlugin == null) {
            player.sendMessage("§c§lBard's Lute §7requires the Teams plugin!");
            return;
        }

        try {
            // Get TeamManager
            Method getTeamManagerMethod = teamsPlugin.getClass().getMethod("getTeamManager");
            Object teamManager = getTeamManagerMethod.invoke(teamsPlugin);

            // Get player's team
            Method getPlayerTeamMethod = teamManager.getClass().getMethod("getPlayerTeam", UUID.class);
            Object playerTeam = getPlayerTeamMethod.invoke(teamManager, player.getUniqueId());

            if (playerTeam == null) {
                player.sendMessage("§c§lBard's Lute §7You must be in a team to use this!");
                return;
            }

            // Play music sound
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 1.0f, 1.0f);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.2f);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 1.5f);

            // Visual effect
            player.getWorld().spawnParticle(
                    Particle.NOTE,
                    player.getLocation().add(0, 2, 0),
                    30,
                    1.5, 1.5, 1.5,
                    0.1
            );

            // FIXED: Use getNearbyEntities instead of getNearbyPlayers
            // Apply buffs ONLY to nearby TEAMMATES
            java.util.Collection<org.bukkit.entity.Entity> nearbyEntities = player.getWorld().getNearbyEntities(
                    player.getLocation(), 16.0, 16.0, 16.0);

            int buffedPlayers = 0;

            for (org.bukkit.entity.Entity entity : nearbyEntities) {
                if (!(entity instanceof Player)) continue;

                Player nearby = (Player) entity;

                // Check if nearby player is on the same team
                Object nearbyTeam = getPlayerTeamMethod.invoke(teamManager, nearby.getUniqueId());

                if (nearbyTeam == null || !nearbyTeam.equals(playerTeam)) {
                    continue; // Skip enemies and teamless players
                }

                // Apply buffs only to teammates
                // Resistance I for 15 seconds
                nearby.addPotionEffect(new PotionEffect(
                        PotionEffectType.RESISTANCE,
                        300, // 15 seconds
                        0, // Resistance I
                        false,
                        true,
                        true
                ));

                // Regeneration II for 5 seconds
                nearby.addPotionEffect(new PotionEffect(
                        PotionEffectType.REGENERATION,
                        100, // 5 seconds
                        1, // Regeneration II
                        false,
                        true,
                        true
                ));

                // Visual effect on buffed player
                nearby.getWorld().spawnParticle(
                        Particle.HAPPY_VILLAGER,
                        nearby.getLocation().add(0, 1, 0),
                        15,
                        0.5, 0.5, 0.5,
                        0.1
                );

                nearby.sendMessage("§e§l♪ §6Bard's Lute §7is playing! You feel invigorated!");
                buffedPlayers++;
            }

            if (buffedPlayers == 0) {
                player.sendMessage("§e§lBard's Lute §7No teammates in range!");
            } else {
                player.sendMessage("§e§lBard's Lute §7buffed §e" + buffedPlayers + " §7teammate" + (buffedPlayers == 1 ? "" : "s") + "!");
            }

        } catch (Exception e) {
            player.sendMessage("§c§lBard's Lute §7Error accessing team system!");
            plugin.getLogger().severe("Error accessing TeamsPlugin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public boolean canUse(Player player) {
        Plugin teamsPlugin = Bukkit.getPluginManager().getPlugin("TeamsPlugin");
        if (teamsPlugin == null) return false;

        try {
            Method getTeamManagerMethod = teamsPlugin.getClass().getMethod("getTeamManager");
            Object teamManager = getTeamManagerMethod.invoke(teamsPlugin);

            Method getPlayerTeamMethod = teamManager.getClass().getMethod("getPlayerTeam", UUID.class);
            Object team = getPlayerTeamMethod.invoke(teamManager, player.getUniqueId());

            return team != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public long getCooldown() {
        return 60000; // 60 seconds
    }
}