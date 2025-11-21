package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public class WindSpearAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // This is now handled in PlayerInteractListener
        // Minecraft's native riptide does the work
    }

    @Override
    public long getCooldown() {
        CustomItemsPlugin plugin = CustomItemsPlugin.getInstance();
        int cooldownSeconds = plugin.getConfig().getInt("items.wind_spear.cooldown", 5);
        return cooldownSeconds * 1000L;
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }
}