package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class RabbitsFootTalismanAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // This is a passive ability - luck effect applied when in hotbar
        // Check in PlayerItemHeldListener or InventoryListener
        player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, 100, 0, true, false));
    }

    @Override
    public long getCooldown() {
        return 0; // No cooldown for passive
    }
}