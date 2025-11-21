package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collection;

public class FireworkCrossbowAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public FireworkCrossbowAbility(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        // Shoot firework projectile
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        // Spawn the firework
        Firework firework = (Firework) player.getWorld().spawnEntity(
                eyeLocation.add(direction.multiply(0.5)),
                EntityType.FIREWORK_ROCKET
        );

        // Configure firework appearance
        FireworkMeta meta = firework.getFireworkMeta();
        FireworkEffect effect = FireworkEffect.builder()
                .withColor(Color.RED, Color.ORANGE, Color.YELLOW)
                .with(FireworkEffect.Type.BURST)
                .withTrail()
                .withFlicker()
                .build();
        meta.addEffect(effect);
        meta.setPower(0); // Don't let it fly up naturally
        firework.setFireworkMeta(meta);

        // Make it shoot forward instead of up
        firework.setVelocity(direction.multiply(1.5));
        firework.setShotAtAngle(true);

        // Visual/sound feedback
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);

        // Track the firework and handle explosion
        new BukkitRunnable() {
            int ticks = 0;
            final int maxTicks = 40; // 2 seconds max flight time

            @Override
            public void run() {
                ticks++;

                // Check if firework still exists
                if (firework.isDead() || !firework.isValid() || ticks >= maxTicks) {
                    explodeFirework(firework.getLocation(), player);
                    if (!firework.isDead()) {
                        firework.detonate();
                    }
                    this.cancel();
                    return;
                }

                // Check for nearby entities to hit
                Collection<Entity> nearby = firework.getWorld().getNearbyEntities(
                        firework.getLocation(), 1.5, 1.5, 1.5
                );

                for (Entity entity : nearby) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        explodeFirework(firework.getLocation(), player);
                        firework.detonate();
                        this.cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void explodeFirework(Location location, Player shooter) {
        World world = location.getWorld();

        // Visual explosion effect
        world.spawnParticle(Particle.EXPLOSION, location, 3, 0.5, 0.5, 0.5, 0);
        world.spawnParticle(Particle.FIREWORK, location, 50, 0.5, 0.5, 0.5, 0.2);
        world.spawnParticle(Particle.FLAME, location, 30, 0.5, 0.5, 0.5, 0.1);

        // Sound effect
        world.playSound(location, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.5f, 1.0f);
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.2f);

        // Damage and knockback nearby entities
        Collection<Entity> nearbyEntities = world.getNearbyEntities(location, 4.0, 4.0, 4.0);

        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof LivingEntity) || entity.equals(shooter)) {
                continue;
            }

            LivingEntity target = (LivingEntity) entity;
            double distance = target.getLocation().distance(location);

            // Calculate damage based on distance (4 damage at center, 0 at edge)
            double maxDamage = 8.0;
            double damage = maxDamage * (1.0 - (distance / 4.0));
            damage = Math.max(0, damage);

            // Apply damage
            if (damage > 0) {
                target.damage(damage, shooter);

                // Calculate knockback
                Vector knockback = target.getLocation().toVector()
                        .subtract(location.toVector())
                        .normalize();

                // Stronger knockback if closer
                double knockbackStrength = 1.5 * (1.0 - (distance / 4.0));
                knockback.multiply(knockbackStrength);

                // Add upward component based on height difference
                double heightDiff = target.getLocation().getY() - location.getY();
                if (heightDiff < 0.5) {
                    // If target is at same level or below, launch them up
                    knockback.setY(Math.max(knockback.getY(), 0.8));
                } else {
                    // If target is above, stronger upward push
                    knockback.setY(knockback.getY() + 0.3);
                }

                target.setVelocity(knockback);

                // Visual feedback for hit
                target.getWorld().spawnParticle(
                        Particle.CRIT,
                        target.getLocation().add(0, 1, 0),
                        10,
                        0.3, 0.5, 0.3,
                        0.1
                );
            }
        }
    }

    @Override
    public long getCooldown() {
        return 10000; // 10 seconds in milliseconds
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}