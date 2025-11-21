package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Speed Boots Ability
 * Grants Speed II while wearing the boots
 * Works in conjunction with SpeedBootsListener which removes the effect when unequipped
 */
public class SpeedBootsAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Check current speed effect
        PotionEffect currentEffect = player.getPotionEffect(PotionEffectType.SPEED);

        // Apply/refresh Speed II if:
        // 1. Player has no speed effect
        // 2. Current effect is expiring soon (under 3 seconds)
        // 3. Current effect is weaker than Speed II
        if (currentEffect == null ||
                currentEffect.getDuration() < 60 ||
                currentEffect.getAmplifier() < 1) {

            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SPEED,
                    120, // 6 seconds (120 ticks)
                    // Short enough to expire quickly when removed
                    // Long enough to prevent flickering
                    1,   // Speed II (amplifier 1)
                    false, // ambient - no additional visual effects
                    false, // particles - hide particles for cleaner look
                    false  // icon - hide from HUD (optional)
            ));
        }
    }
}