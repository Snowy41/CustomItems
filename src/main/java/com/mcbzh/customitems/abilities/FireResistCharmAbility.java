package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class FireResistCharmAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Passive ability - grants fire resistance when in offhand
        if (!isInOffhand(player)) {
            return;
        }

        // Apply fire resistance
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.FIRE_RESISTANCE, 100, 0, true, false));
    }

    private boolean isInOffhand(Player player) {
        return CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(player.getInventory().getItemInOffHand(), "fire_resist_charm");
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}