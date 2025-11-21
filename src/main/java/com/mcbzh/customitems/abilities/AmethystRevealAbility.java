package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class AmethystRevealAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        int range = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.amethyst_reveal.range", 30);
        int duration = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.amethyst_reveal.duration", 5);

        // Play sound effect
        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.5f);

        // Spawn particles around player
        player.getWorld().spawnParticle(Particle.ENCHANT,
                player.getLocation().add(0, 1, 0), 50, 1, 1, 1, 0.1);

        // Get nearby entities
        List<Entity> nearbyEntities = player.getNearbyEntities(range, range, range);

        // Apply glowing effect to all living entities
        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity && entity != player) {
                LivingEntity living = (LivingEntity) entity;
                living.addPotionEffect(new PotionEffect(
                        PotionEffectType.GLOWING, duration * 20, 0, false, false));
            }
        }

        player.sendMessage("§d§l[Amethyst Reveal] §7Revealed " +
                nearbyEntities.stream().filter(e -> e instanceof LivingEntity).count() +
                " entities!");

        // Visual feedback with particles
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration * 20) {
                    this.cancel();
                    return;
                }

                // Spawn particles at player location
                if (ticks % 10 == 0) {
                    player.getWorld().spawnParticle(Particle.END_ROD,
                            player.getLocation().add(0, 1, 0), 3, 0.5, 0.5, 0.5, 0);
                }

                ticks++;
            }
        }.runTaskTimer(CustomItemsPlugin.getInstance(), 0L, 1L);
    }

    @Override
    public long getCooldown() {
        return CustomItemsPlugin.getInstance()
                .getConfig().getLong("items.amethyst_reveal.cooldown", 60) * 1000;
    }
}