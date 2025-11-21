package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class WebSlingerGlovesAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public WebSlingerGlovesAbility(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        Action action = interactEvent.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        // Raycast to find target (block or entity)
        RayTraceResult blockResult = player.rayTraceBlocks(20);
        RayTraceResult entityResult = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                20,
                entity -> entity instanceof LivingEntity && entity != player
        );

        Location startLoc = player.getEyeLocation();
        Location targetLoc = null;
        boolean isEntity = false;
        LivingEntity targetEntity = null;

        // Priority: Entity over block
        if (entityResult != null && entityResult.getHitEntity() instanceof LivingEntity) {
            targetEntity = (LivingEntity) entityResult.getHitEntity();
            targetLoc = targetEntity.getEyeLocation();
            isEntity = true;
        } else if (blockResult != null && blockResult.getHitBlock() != null) {
            targetLoc = blockResult.getHitBlock().getLocation().add(0.5, 0.5, 0.5);
        } else {
            player.sendMessage("§c§lNo target in range!");
            return;
        }

        // Play shooting sound
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SPIDER_AMBIENT, 1.0f, 1.5f);

        // Animate the web shooting out
        final Location finalTarget = targetLoc;
        final boolean finalIsEntity = isEntity;
        final LivingEntity finalTargetEntity = targetEntity;

        new BukkitRunnable() {
            double distance = 0;
            final double maxDistance = startLoc.distance(finalTarget);
            final Vector direction = finalTarget.toVector().subtract(startLoc.toVector()).normalize();

            @Override
            public void run() {
                if (distance >= maxDistance) {
                    // Web reached target - apply effects
                    if (finalIsEntity && finalTargetEntity != null) {
                        pullPlayerTo(player, finalTargetEntity);
                        applyWeb(finalTargetEntity);
                    } else {
                        pullToBlock(player, finalTarget);
                    }

                    // Play impact sound
                    player.getWorld().playSound(finalTarget, Sound.BLOCK_WOOL_PLACE, 1.0f, 0.8f);

                    // Impact effect
                    player.getWorld().spawnParticle(Particle.SNOWFLAKE, finalTarget, 30, 0.3, 0.3, 0.3, 0.1);

                    this.cancel();
                    return;
                }

                // Calculate current position along the web
                Location currentLoc = startLoc.clone().add(direction.clone().multiply(distance));

                // Draw web strand particles using simple particles
                // White dust/ash particles for the web strand
                player.getWorld().spawnParticle(Particle.WHITE_ASH, currentLoc, 2, 0.05, 0.05, 0.05, 0);

                // Glowing strand effect
                player.getWorld().spawnParticle(Particle.END_ROD, currentLoc, 1, 0, 0, 0, 0);

                // Additional wispy web effect
                player.getWorld().spawnParticle(Particle.SNOWFLAKE, currentLoc, 1, 0.05, 0.05, 0.05, 0);

                // Optional: Add some cloud particles for thicker web look
                if (distance % 3 == 0) { // Every 3rd particle for performance
                    player.getWorld().spawnParticle(Particle.CLOUD, currentLoc, 1, 0, 0, 0, 0);
                }

                // Advance along the web path
                distance += 1.5; // Speed of web visual
            }
        }.runTaskTimer(plugin, 0L, 1L); // Run every tick
    }

    private void pullToBlock(Player player, Location target) {
        Vector direction = target.toVector().subtract(player.getLocation().toVector());
        direction.normalize().multiply(2.5); // Pull speed
        player.setVelocity(direction);

        player.sendMessage("§6§lWeb shot! §7Pulling to block...");

        // Trail effect while pulling
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 20 || player.isOnGround()) {
                    this.cancel();
                    return;
                }

                player.getWorld().spawnParticle(Particle.SNOWFLAKE,
                        player.getLocation().add(0, 1, 0), 3, 0.2, 0.2, 0.2, 0);
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void pullPlayerTo(Player player, LivingEntity target) {
        Vector direction = player.getLocation().toVector().subtract(target.getLocation().toVector());
        direction.normalize().multiply(1.5); // Pull target to you
        target.setVelocity(direction);

        player.sendMessage("§6§lWeb shot! §7Pulling target...");

        // Trail effect on target while pulling
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 20 || !target.isValid()) {
                    this.cancel();
                    return;
                }

                target.getWorld().spawnParticle(Particle.SNOWFLAKE,
                        target.getLocation().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0);
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void applyWeb(LivingEntity target) {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 3)); // 2 seconds, Slowness IV

        // Visual web effect on trapped entity
        target.getWorld().spawnParticle(Particle.ITEM_COBWEB,
                target.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.05);

        if (target instanceof Player) {
            ((Player) target).sendMessage("§7§lYou're caught in a web!");
        }
    }

    @Override
    public long getCooldown() {
        return 8000; // 8 seconds
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}