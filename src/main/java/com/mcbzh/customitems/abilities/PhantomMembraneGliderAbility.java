package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PhantomMembraneGliderAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // This is a passive ability - grants slow falling when jumping/falling
        // Check if item is in offhand OR mainhand
        if (!isInOffhand(player) && !isInMainhand(player)) {
            return;
        }

        int slowFallLevel = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.phantom_membrane_glider.slow_fall_level", 1) - 1;

        // Check if player is falling or jumping
        if (!player.isOnGround() && player.getVelocity().getY() < 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOW_FALLING, 40, slowFallLevel, true, false));
        }
    }

    private boolean isInOffhand(Player player) {
        return CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(player.getInventory().getItemInOffHand(), "phantom_membrane_glider");
    }

    private boolean isInMainhand(Player player) {
        return CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(player.getInventory().getItemInMainHand(), "phantom_membrane_glider");
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}