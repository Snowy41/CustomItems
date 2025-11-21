package com.mcbzh.customitems.abilities;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class VampireSwordAbility implements Ability {

    private static final double HEAL_AMOUNT = 2.0; // 1 heart

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;

        EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
        if (damageEvent.getEntity() instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) damageEvent.getEntity();
            
            // Heal the player for a portion of damage dealt
            double damage = damageEvent.getFinalDamage();
            double healAmount = Math.min(HEAL_AMOUNT, damage * 0.3); // Heal 30% of damage, max 1 heart
            
            double newHealth = Math.min(player.getHealth() + healAmount, player.getMaxHealth());
            player.setHealth(newHealth);
        }
    }

    @Override
    public long getCooldown() {
        return 0; // No cooldown, passive ability
    }
}

