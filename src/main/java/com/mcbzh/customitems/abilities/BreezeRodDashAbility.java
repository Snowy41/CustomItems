package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;

public class BreezeRodDashAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        double dashPower = CustomItemsPlugin.getInstance()
                .getConfig().getDouble("items.breeze_rod_dash.dash_power", 2.0);

        Vector direction = player.getLocation().getDirection().normalize();
        Vector velocity = direction.multiply(dashPower);
        velocity.setY(0.3); // Small upward boost

        player.setVelocity(velocity);
        player.playSound(player.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.0f);
    }

    @Override
    public long getCooldown() {
        return CustomItemsPlugin.getInstance()
                .getConfig().getLong("items.breeze_rod_dash.cooldown", 10) * 500;
    }
}