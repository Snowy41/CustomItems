package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.metadata.FixedMetadataValue;

public class LightningBowAbility implements Ability {

    private static CustomItemsPlugin plugin;

    public LightningBowAbility(CustomItemsPlugin plugin) {
        LightningBowAbility.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (event instanceof EntityShootBowEvent) {
            EntityShootBowEvent shootEvent = (EntityShootBowEvent) event;
            // Store the arrow entity for later
            Entity arrow = shootEvent.getProjectile();
            if (arrow instanceof Arrow) {
                arrow.setMetadata("lightning_bow", new FixedMetadataValue(plugin, true));
            }
        } else if (event instanceof ProjectileHitEvent) {
            ProjectileHitEvent hitEvent = (ProjectileHitEvent) event;
            if (hitEvent.getEntity().hasMetadata("lightning_bow")) {
                Entity hitEntity = hitEvent.getHitEntity();
                if (hitEntity instanceof LivingEntity) {
                    // Strike lightning
                    hitEntity.getWorld().strikeLightningEffect(hitEntity.getLocation());
                    // Deal extra damage
                    ((LivingEntity) hitEntity).damage(5.0);
                } else if (hitEvent.getHitBlock() != null) {
                    // Strike lightning at block location
                    hitEvent.getHitBlock().getWorld().strikeLightningEffect(hitEvent.getHitBlock().getLocation());
                }
            }
        }
    }

    @Override
    public long getCooldown() {
        return 0; // No cooldown, passive ability
    }
}

