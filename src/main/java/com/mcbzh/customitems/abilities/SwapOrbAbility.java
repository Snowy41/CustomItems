package com.mcbzh.customitems.abilities;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.Event;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;
import com.mcbzh.customitems.CustomItemsPlugin;

public class SwapOrbAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        if (event instanceof PlayerInteractEvent) {
            // Throw the swap orb
            PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

            Snowball orb = player.launchProjectile(Snowball.class);
            orb.setMetadata("swap_orb", new FixedMetadataValue(CustomItemsPlugin.getInstance(), player.getUniqueId().toString()));
            orb.setItem(new org.bukkit.inventory.ItemStack(org.bukkit.Material.ENDER_PEARL));

            player.sendMessage("§d§lSwap Orb §7thrown!");
            interactEvent.setCancelled(true);

        } else if (event instanceof ProjectileHitEvent) {
            // Handle the hit
            ProjectileHitEvent hitEvent = (ProjectileHitEvent) event;

            if (!(hitEvent.getEntity() instanceof Snowball)) return;
            Snowball orb = (Snowball) hitEvent.getEntity();

            if (!orb.hasMetadata("swap_orb")) return;
            if (!(orb.getShooter() instanceof Player)) return;

            Player thrower = (Player) orb.getShooter();

            if (hitEvent.getHitEntity() instanceof Player) {
                Player target = (Player) hitEvent.getHitEntity();

                // Check distance
                if (thrower.getLocation().distance(target.getLocation()) > 32) {
                    thrower.sendMessage("§cTarget is too far away!");
                    return;
                }

                // Swap positions
                Location throwerLoc = thrower.getLocation().clone();
                Location targetLoc = target.getLocation().clone();

                // Visual and sound effects
                thrower.getWorld().spawnParticle(Particle.PORTAL, throwerLoc, 50, 0.5, 1, 0.5, 0.5);
                target.getWorld().spawnParticle(Particle.PORTAL, targetLoc, 50, 0.5, 1, 0.5, 0.5);

                thrower.getWorld().playSound(throwerLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                target.getWorld().playSound(targetLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);

                // Perform swap
                thrower.teleport(targetLoc);
                target.teleport(throwerLoc);

                thrower.sendMessage("§d§lSwap Orb §7swapped positions with §e" + target.getName() + "§7!");
                target.sendMessage("§d§lSwap Orb §7You were swapped by §e" + thrower.getName() + "§7!");
            } else {
                thrower.sendMessage("§cSwap Orb must hit a player!");
            }
        }
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 60000; // 60 seconds
    }
}
