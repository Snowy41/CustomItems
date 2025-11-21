package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class NightVisionAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Applied continuously by PlayerItemHeldListener
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.NIGHT_VISION,
                400, // 20 seconds (renewed every tick)
                0,
                false,
                false,
                false
        ));
    }
}
