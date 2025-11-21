package com.mcbzh.customitems.abilities;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class FrostSwordAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;

        EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
        if (damageEvent.getEntity() instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) damageEvent.getEntity();
            
            // Apply slowness effect
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1)); // 3 seconds, level 2
            
            // Deal extra damage (already done by sharpness, but we can add a bit more)
            damageEvent.setDamage(damageEvent.getDamage() + 1.0);
        }
    }

    @Override
    public long getCooldown() {
        return 0; // No cooldown, passive ability
    }
}

