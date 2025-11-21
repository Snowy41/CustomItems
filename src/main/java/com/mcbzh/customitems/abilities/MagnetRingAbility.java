package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;
import java.util.Collection;

public class MagnetRingAbility implements Ability {

    private static final double MAGNET_RADIUS = 10.0;
    private static final double PULL_SPEED = 0.3;

    @Override
    public void execute(Player player, Event event) {
        Collection<Item> nearbyItems = player.getWorld().getNearbyEntitiesByType(
                Item.class,
                player.getLocation(),
                MAGNET_RADIUS
        );

        int pulled = 0;
        for (Item item : nearbyItems) {
            if (item.getPickupDelay() > 0) continue;

            double distance = item.getLocation().distance(player.getLocation());
            if (distance < 1.5) continue;

            Vector direction = player.getLocation().toVector()
                    .subtract(item.getLocation().toVector())
                    .normalize()
                    .multiply(PULL_SPEED);

            item.setVelocity(direction);
            pulled++;
        }

        // Debug message every 5 seconds (100 ticks)
        if (pulled > 0 && System.currentTimeMillis() % 5000 < 500) {
            player.sendMessage("§e[DEBUG] Magnet pulling " + pulled + " items");
        }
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