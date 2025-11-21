package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class NautilusShellCharmAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Passive ability - grants water speed when in hotbar
        int speedLevel = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.nautilus_shell_charm.water_speed_boost", 1) - 1;

        // Check if player is in water
        if (player.isInWater()) {
            // Apply dolphin's grace for smooth water movement
            player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 60, 0, true, false));

            // Optional: Also add speed effect for extra boost
            if (speedLevel > 0) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, speedLevel - 1, true, false));
            }
        }
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}