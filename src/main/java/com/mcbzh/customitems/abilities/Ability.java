package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public interface Ability {

    /**
     * Called when the ability should be triggered
     * @param player The player using the ability
     * @param event The event that triggered the ability
     */
    void execute(Player player, Event event);

    /**
     * Get the cooldown time in milliseconds
     * @return Cooldown duration
     */
    default long getCooldown() {
        return 0;
    }

    /**
     * Check if the ability can be used
     * @param player The player trying to use the ability
     * @return true if usable
     */
    default boolean canUse(Player player) {
        return true;
    }
}
