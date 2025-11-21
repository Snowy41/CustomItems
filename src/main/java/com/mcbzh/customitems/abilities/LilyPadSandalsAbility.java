package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;

public class LilyPadSandalsAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Passive ability - allows walking on water
        if (!isEquipped(player)) {
            return;
        }

        // Check if player is on/in water
        Location loc = player.getLocation();
        Block blockBelow = loc.clone().subtract(0, 0.5, 0).getBlock();
        Block blockAt = player.getLocation().getBlock();
        Block blockAbove = loc.clone().add(0, 1, 0).getBlock();

        boolean isInWater = blockBelow.getType() == Material.WATER ||
                blockAt.getType() == Material.WATER ||
                blockAbove.getType() == Material.WATER;

        if (isInWater) {
            // Don't interfere if player is intentionally swimming/sneaking
            if (player.isSwimming() || player.isSneaking()) {
                return;
            }

            Vector velocity = player.getVelocity();

            // Keep player on water surface - prevent sinking
            if (velocity.getY() < -0.08 || player.getLocation().getBlock().getType() == Material.WATER) {
                // Stop downward motion and add slight upward force
                velocity.setY(0.08);
                player.setVelocity(velocity);
            }

            // Slow down movement on water (can't sprint)
            double maxSpeed = CustomItemsPlugin.getInstance()
                    .getConfig().getDouble("items.lily_pad_sandals.water_walk_speed", 0.15);

            Vector horizontalVelocity = new Vector(velocity.getX(), 0, velocity.getZ());
            if (horizontalVelocity.length() > maxSpeed) {
                horizontalVelocity.normalize().multiply(maxSpeed);
                player.setVelocity(new Vector(horizontalVelocity.getX(), velocity.getY(), horizontalVelocity.getZ()));
            }
        }
    }

    private boolean isEquipped(Player player) {
        org.bukkit.inventory.ItemStack boots = player.getInventory().getBoots();
        return CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(boots, "lily_pad_sandals");
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}
