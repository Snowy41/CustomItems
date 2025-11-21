package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import com.mcbzh.customitems.managers.AbilityManager;
import com.mcbzh.customitems.managers.ItemManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

public class ProjectileListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final ItemManager itemManager;
    private final AbilityManager abilityManager;

    public ProjectileListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.itemManager = plugin.getItemManager();
        this.abilityManager = plugin.getAbilityManager();
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();

        if (!(projectile.getShooter() instanceof Player)) return;
        Player player = (Player) projectile.getShooter();

        // Check if it's a trident
        if (projectile instanceof Trident) {
            Trident trident = (Trident) projectile;
            ItemStack item = trident.getItem();

            String itemId = itemManager.getCustomItemId(item);
            if (itemId != null && itemId.equals("lightning_conductor_trident")) {
                // Check Minecraft's native cooldown
                if (player.hasCooldown(Material.TRIDENT)) {
                    event.setCancelled(true);
                    return;
                }

                // Tag the trident with metadata
                trident.setMetadata("lightning_conductor", new FixedMetadataValue(plugin, true));
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (!(projectile.getShooter() instanceof Player)) return;
        Player player = (Player) projectile.getShooter();

        // Handle Lightning Conductor Trident
        if (projectile instanceof Trident) {
            Trident trident = (Trident) projectile;

            if (trident.hasMetadata("lightning_conductor")) {
                ItemStack item = trident.getItem();
                String itemId = itemManager.getCustomItemId(item);

                if (itemId != null && itemId.equals("lightning_conductor_trident")) {
                    Ability ability = abilityManager.getAbility(itemId);
                    if (ability != null && ability.canUse(player)) {
                        ability.execute(player, event);

                        long cooldownMs = plugin.getConfig().getLong("items.lightning_conductor_trident.cooldown", 10) * 1000;
                        int cooldownTicks = (int) (cooldownMs / 50);
                        player.setCooldown(Material.TRIDENT, cooldownTicks);
                        abilityManager.setCooldown(player, itemId, cooldownMs);
                    }
                }
            }
            return;
        }

        // Handle Snowball projectiles (Swap Orb, Chorus Fruit Staff)
        if (projectile instanceof Snowball) {
            Snowball snowball = (Snowball) projectile;

            // Handle Swap Orb
            if (snowball.hasMetadata("swap_orb")) {
                Ability ability = abilityManager.getAbility("swap_orb");
                if (ability != null) {
                    ability.execute(player, event);
                }
                return;
            }

            // Handle Chorus Fruit Staff
            if (snowball.hasMetadata("chorus_staff")) {
                Ability ability = abilityManager.getAbility("chorus_fruit_staff");
                if (ability != null) {
                    ability.execute(player, event);
                }
                return;
            }
        }
    }
}
