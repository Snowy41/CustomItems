package com.mcbzh.customitems.abilities;

import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.Event;
import org.bukkit.event.entity.ProjectileHitEvent;

public class LightningConductorAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof ProjectileHitEvent)) return;

        ProjectileHitEvent hitEvent = (ProjectileHitEvent) event;
        if (!(hitEvent.getEntity() instanceof Trident)) return;

        Trident trident = (Trident) hitEvent.getEntity();

        // Strike lightning at trident location
        trident.getWorld().strikeLightning(trident.getLocation());
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}