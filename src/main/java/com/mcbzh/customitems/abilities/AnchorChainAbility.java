package com.mcbzh.customitems.abilities;

import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.RayTraceResult;

public class AnchorChainAbility implements Ability {

    private Plugin plugin;

    public AnchorChainAbility(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        Action action = interactEvent.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        // Raycast to find target entity
        RayTraceResult entityResult = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                20,
                entity -> entity instanceof Player && entity != player
        );

        if (entityResult == null || !(entityResult.getHitEntity() instanceof Player)) {
            player.sendMessage("§c§lNo player in range!");
            return;
        }

        Player target = (Player) entityResult.getHitEntity();
        applyAnchor(target);

        player.sendMessage("§6§lAnchor Chain! §7" + target.getName() + " is anchored!");
        target.sendMessage("§c§lYou've been ANCHORED! §7No abilities for 4 seconds!");

        target.getWorld().spawnParticle(org.bukkit.Particle.ENCHANT,
                target.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.1);
    }

    private void applyAnchor(Player target) {
        // Mark player as anchored
        target.setMetadata("anchored", new FixedMetadataValue(plugin, true));

        // Remove anchor after 4 seconds
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (target.isOnline()) {
                target.removeMetadata("anchored", plugin);
                target.sendMessage("§a§lAnchor expired! §7You can move freely again.");
            }
        }, 80L); // 4 seconds
    }

    @Override
    public long getCooldown() {
        return 15000; // 15 seconds
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}