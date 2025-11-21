package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.DisguiseMaskAbility;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;

public class DisguiseBreakListener implements Listener {

    private final CustomItemsPlugin plugin;

    public DisguiseBreakListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();

        // Check if player has invisibility (disguise is active)
        if (!player.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;

        // Break the disguise
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        DisguiseMaskAbility.removeDisguise(player);

        player.sendMessage("§c§lDisguise Mask §7Your disguise broke from attacking!");

        // Smoke effect
        player.getWorld().spawnParticle(
                org.bukkit.Particle.SMOKE,
                player.getLocation().add(0, 1, 0),
                30,
                0.5, 1, 0.5,
                0.1
        );
    }
}