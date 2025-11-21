package com.mcbzh.customitems.abilities;

import org.bukkit.Location;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;

public class GrapplingHookAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerFishEvent)) {
            return;
        }

        PlayerFishEvent fishEvent = (PlayerFishEvent) event;
        FishHook hook = fishEvent.getHook();

        // Check if hook still exists
        if (hook == null || !hook.isValid()) {
            return;
        }

        Location hookLoc = hook.getLocation();
        Location playerLoc = player.getLocation();

        // Calculate distance
        double distance = hookLoc.distance(playerLoc);

        // Minimum distance to activate
        if (distance < 2.0) {
            return;
        }

        // Calculate direction vector from player to hook
        Vector direction = hookLoc.toVector()
                .subtract(playerLoc.toVector())
                .normalize();

        // Scale velocity based on distance
        double pullStrength = Math.min(distance * 0.4, 3.0);
        Vector velocity = direction.multiply(pullStrength);

        // Add upward boost
        velocity.setY(velocity.getY() + 0.4);

        // Apply the velocity to the player
        player.setVelocity(velocity);

        // Play sound effect
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_BAT_TAKEOFF, 1.0f, 1.5f);
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 5000; // 5 seconds
    }
}