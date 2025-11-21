package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class HoneyRegenerationAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        int duration = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.honey_regeneration_potion.duration", 120) * 20; // ticks
        int level = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.honey_regeneration_potion.regeneration_level", 1) - 1;

        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, duration, level));
        player.playSound(player.getLocation(), Sound.ITEM_HONEY_BOTTLE_DRINK, 1.0f, 1.0f);

        // Remove the honey bottle from inventory
        player.getInventory().getItemInMainHand().setAmount(
                player.getInventory().getItemInMainHand().getAmount() - 1);
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}