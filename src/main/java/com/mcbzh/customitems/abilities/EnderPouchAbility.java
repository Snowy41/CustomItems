package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.UUID;

public class EnderPouchAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public EnderPouchAbility(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        // Get TeamsPlugin via soft dependency
        Plugin teamsPlugin = Bukkit.getPluginManager().getPlugin("TeamsPlugin");

        if (teamsPlugin == null) {
            player.sendMessage("§c§lEnder Pouch §7requires the Teams plugin!");
            plugin.getLogger().warning("TeamsPlugin not found! Ender Pouch requires TeamsPlugin to function.");
            return;
        }

        try {
            // Get TeamManager via reflection
            Method getTeamManagerMethod = teamsPlugin.getClass().getMethod("getTeamManager");
            Object teamManager = getTeamManagerMethod.invoke(teamsPlugin);

            // Get player's team
            Method getPlayerTeamMethod = teamManager.getClass().getMethod("getPlayerTeam", UUID.class);
            Object team = getPlayerTeamMethod.invoke(teamManager, player.getUniqueId());

            if (team == null) {
                player.sendMessage("§c§lEnder Pouch §7You must be in a team to use this!");
                return;
            }

            // Get team ID
            Method getIdMethod = team.getClass().getMethod("getId");
            UUID teamId = (UUID) getIdMethod.invoke(team);

            // Get team name for display
            Method getColoredNameMethod = team.getClass().getMethod("getColoredName");
            String teamName = (String) getColoredNameMethod.invoke(team);

            // Get StashManager - FIXED METHOD NAME
            Method getStashManagerMethod = teamsPlugin.getClass().getMethod("getStashManager");
            Object stashManager = getStashManagerMethod.invoke(teamsPlugin);

            // FIXED: Use getOrCreateStash which is private, so we need to get the stash differently
            // We'll call the method that takes a Team object instead
            Method getOrCreateStashMethod = stashManager.getClass().getDeclaredMethod("getOrCreateStash", team.getClass());
            getOrCreateStashMethod.setAccessible(true);
            Inventory teamStash = (Inventory) getOrCreateStashMethod.invoke(stashManager, team);

            if (teamStash == null) {
                player.sendMessage("§c§lEnder Pouch §7Failed to load team stash!");
                plugin.getLogger().severe("Team stash returned null for team: " + teamId);
                return;
            }

            // Open the team stash
            player.openInventory(teamStash);
            player.sendMessage("§5§lEnder Pouch §7opened! §7(Team: " + teamName + "§7)");

            plugin.getLogger().info("Player " + player.getName() + " opened team stash for team: " + teamName);

        } catch (NoSuchMethodException e) {
            player.sendMessage("§c§lEnder Pouch §7Error: Incompatible Teams plugin version!");
            plugin.getLogger().severe("Method not found in TeamsPlugin: " + e.getMessage());
            plugin.getLogger().severe("Available methods in StashManager:");

            // Log available methods for debugging
            try {
                Method getStashManagerMethod = teamsPlugin.getClass().getMethod("getStashManager");
                Object stashManager = getStashManagerMethod.invoke(teamsPlugin);
                for (Method m : stashManager.getClass().getDeclaredMethods()) {
                    plugin.getLogger().severe("  - " + m.getName());
                }
            } catch (Exception ex) {
                // Ignore
            }
            e.printStackTrace();
        } catch (Exception e) {
            player.sendMessage("§c§lEnder Pouch §7Error accessing team system!");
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
        return 0; // No cooldown
    }
}