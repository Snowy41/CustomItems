package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import org.bukkit.Material;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerInteractEntityListener implements Listener {

    private final CustomItemsPlugin plugin;

    public PlayerInteractEntityListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType() == Material.AIR) return;

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        // Handle villager mover - PICKUP
        if ("villager_mover".equals(itemId)) {
            // Check if enabled
            if (!plugin.getConfig().getBoolean("items.villager_mover.enabled", true)) {
                return;
            }

            // Check if clicking a villager
            if (!(event.getRightClicked() instanceof Villager)) {
                return;
            }

            // Cancel event immediately
            event.setCancelled(true);

            // Check permission
            boolean hasPermission = player.hasPermission("customitems.use.villager_mover") ||
                    player.hasPermission("customitems.use.*");
            if (!hasPermission) {
                player.sendMessage("§c§lYou don't have permission to use the Villager Mover!");
                return;
            }

            // Execute ability
            Ability ability = plugin.getAbilityManager().getAbility("villager_mover");
            if (ability != null) {
                plugin.getLogger().info("[DEBUG] Executing villager_mover pickup for " + player.getName());
                ability.execute(player, event);
            } else {
                plugin.getLogger().warning("[ERROR] villager_mover ability not found!");
                player.sendMessage("§c§lError: Villager Mover ability not registered!");
            }
            return;
        }

        // Handle Rancher's Lasso
        if ("ranchers_lasso".equals(itemId)) {
            if (!plugin.getConfig().getBoolean("items.ranchers_lasso.enabled", true)) {
                return;
            }

            boolean hasPermission = player.hasPermission("customitems.use.ranchers_lasso") ||
                    player.hasPermission("customitems.use.*");
            if (!hasPermission) {
                event.setCancelled(true);
                player.sendMessage("§c§lYou don't have permission to use the Rancher's Lasso!");
                return;
            }

            // Only capture animals, not villagers or other entities
            if (event.getRightClicked() instanceof Animals || event.getRightClicked() instanceof Tameable) {
                Ability ability = plugin.getAbilityManager().getAbility("ranchers_lasso");
                if (ability != null && ability.canUse(player)) {
                    ability.execute(player, event);
                }
            } else {
                player.sendMessage("§c§lYou can only capture animals with the Rancher's Lasso!");
            }
        }
    }
}
