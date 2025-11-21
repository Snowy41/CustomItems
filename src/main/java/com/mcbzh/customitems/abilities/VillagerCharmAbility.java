package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

/**
 * Passive ability - automatically applies discount when player has charm in inventory
 * The actual discount logic is in VillagerTradeListener
 */
public class VillagerCharmAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Passive ability - no action needed here
        // The discount is applied in VillagerTradeListener
    }

    @Override
    public long getCooldown() {
        return 0;
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}