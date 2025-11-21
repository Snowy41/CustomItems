package com.mcbzh.customitems.abilities;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;

public class CrimsonGrapplingHookAbility implements Ability {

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

        // UPGRADE: Faster pull strength (was 0.4, now 0.55)
        // UPGRADE: Higher max velocity (was 3.0, now 4.2)
        double pullStrength = Math.min(distance * 0.55, 4.2);
        Vector velocity = direction.multiply(pullStrength);

        // UPGRADE: More upward boost (was 0.4, now 0.6)
        velocity.setY(velocity.getY() + 0.6);

        // Apply the velocity to the player
        player.setVelocity(velocity);

        // UPGRADE: Crimson/red particles instead of default
        player.getWorld().spawnParticle(
                Particle.CRIMSON_SPORE,
                playerLoc.add(0, 1, 0),
                25,
                0.3, 0.3, 0.3,
                0.15
        );

        player.getWorld().spawnParticle(
                Particle.LAVA,
                playerLoc.add(0, 0.5, 0),
                10,
                0.2, 0.2, 0.2,
                0.05
        );

        // UPGRADE: Better sound effects
        player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.5f);
        player.playSound(player.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 0.5f, 1.8f);
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 2000; // UPGRADE: 2 seconds (was 5 seconds for normal grappling hook)
    }
}