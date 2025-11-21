package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;

public class WindSailAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Check if player is gliding
        if (!player.isGliding()) return;

        // Apply slight upward lift
        Vector velocity = player.getVelocity();
        velocity.setY(velocity.getY() + 0.05); // Small upward boost
        player.setVelocity(velocity);
    }

    @Override
    public boolean canUse(Player player) {
        return player.isGliding();
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}
