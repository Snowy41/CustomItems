package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.Event;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.Random;

public class ChorusFruitStaffAbility implements Ability {

    private static final Random random = new Random();

    @Override
    public void execute(Player player, Event event) {
        if (event instanceof PlayerInteractEvent) {
            // Shoot the projectile
            PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

            Snowball projectile = player.launchProjectile(Snowball.class);
            projectile.setVelocity(player.getLocation().getDirection().multiply(2.0));
            projectile.setMetadata("chorus_staff", new FixedMetadataValue(CustomItemsPlugin.getInstance(), true));
            projectile.setItem(new org.bukkit.inventory.ItemStack(org.bukkit.Material.CHORUS_FRUIT));

            // Visual effect
            player.getWorld().spawnParticle(
                    Particle.PORTAL,
                    player.getEyeLocation(),
                    20,
                    0.3, 0.3, 0.3,
                    0.5
            );
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.5f);

            player.sendMessage("§d§lChorus Fruit Staff §7fired!");
            interactEvent.setCancelled(true);

        } else if (event instanceof ProjectileHitEvent) {
            // Handle hit
            ProjectileHitEvent hitEvent = (ProjectileHitEvent) event;

            if (!(hitEvent.getEntity() instanceof Snowball)) return;
            Snowball projectile = (Snowball) hitEvent.getEntity();

            if (!projectile.hasMetadata("chorus_staff")) return;

            Entity hitEntity = hitEvent.getHitEntity();

            if (hitEntity instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) hitEntity;

                // Teleport target randomly
                Location currentLoc = target.getLocation();
                Location newLoc = getRandomNearbyLocation(currentLoc, 8);

                // Visual effects at both locations
                target.getWorld().spawnParticle(Particle.PORTAL, currentLoc, 50, 0.5, 1, 0.5, 0.5);
                target.getWorld().spawnParticle(Particle.PORTAL, newLoc, 50, 0.5, 1, 0.5, 0.5);

                target.getWorld().playSound(currentLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.8f);
                target.getWorld().playSound(newLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.8f);

                // Teleport
                target.teleport(newLoc);

                if (target instanceof Player) {
                    Player targetPlayer = (Player) target;
                    targetPlayer.sendMessage("§d§lChorus Fruit Staff §7teleported you randomly!");
                }

                if (projectile.getShooter() instanceof Player) {
                    Player shooter = (Player) projectile.getShooter();
                    shooter.sendMessage("§d§lChorus Fruit Staff §7hit §e" + target.getName() + "§7!");
                }
            }
        }
    }

    private Location getRandomNearbyLocation(Location origin, int radius) {
        for (int attempts = 0; attempts < 10; attempts++) {
            double x = origin.getX() + (random.nextDouble() * radius * 2 - radius);
            double z = origin.getZ() + (random.nextDouble() * radius * 2 - radius);
            double y = origin.getWorld().getHighestBlockYAt((int) x, (int) z) + 1;

            Location newLoc = new Location(origin.getWorld(), x, y, z);

            // Check if location is safe
            if (newLoc.getBlock().isPassable() && newLoc.clone().add(0, 1, 0).getBlock().isPassable()) {
                return newLoc;
            }
        }

        return origin; // Fallback to original location
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 10000; // 10 seconds
    }
}
