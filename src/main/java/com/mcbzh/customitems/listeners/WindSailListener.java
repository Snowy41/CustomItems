package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WindSailListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final Set<UUID> activeGliders = new HashSet<>();

    public WindSailListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerToggleGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        ItemStack chestplate = player.getInventory().getChestplate();

        if (chestplate == null) return;

        String itemId = plugin.getItemManager().getCustomItemId(chestplate);
        if (itemId == null || !itemId.equals("wind_sail")) return;

        // Check if item is enabled
        if (!plugin.getConfig().getBoolean("items.wind_sail.enabled", true)) {
            return;
        }

        // Check permission
        if (!player.hasPermission("customitems.use.wind_sail")) {
            return;
        }

        // Player started gliding
        if (event.isGliding()) {
            activeGliders.add(player.getUniqueId());
            startGlideBoost(player);
            player.sendMessage("§b§lWind Sail §7activated! Enhanced gliding enabled!");
        } else {
            // Player stopped gliding
            activeGliders.remove(player.getUniqueId());
        }
    }

    private void startGlideBoost(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Stop if player is no longer gliding or no longer has Wind Sail equipped
                if (!player.isGliding() || !activeGliders.contains(player.getUniqueId())) {
                    activeGliders.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                // Check if still wearing Wind Sail
                ItemStack chestplate = player.getInventory().getChestplate();
                if (chestplate == null) {
                    activeGliders.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                String itemId = plugin.getItemManager().getCustomItemId(chestplate);
                if (itemId == null || !itemId.equals("wind_sail")) {
                    activeGliders.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                // Apply upward lift and forward boost
                Vector velocity = player.getVelocity();

                // Small upward lift to counteract gravity
                velocity.setY(velocity.getY() + 0.04);

                // Small forward boost in the direction player is looking
                Vector direction = player.getLocation().getDirection();
                velocity.add(direction.multiply(0.02));

                // Cap the velocity to prevent it from getting too fast
                double maxSpeed = 2.0;
                if (velocity.length() > maxSpeed) {
                    velocity.normalize().multiply(maxSpeed);
                }

                player.setVelocity(velocity);

                // Spawn wind particles occasionally
                if (Math.random() < 0.3) {
                    player.getWorld().spawnParticle(
                            org.bukkit.Particle.CLOUD,
                            player.getLocation(),
                            3,
                            0.3, 0.3, 0.3,
                            0.02
                    );
                }
            }
        }.runTaskTimer(plugin, 0L, 2L); // Run every 2 ticks (0.1 seconds)
    }

    // Clean up when plugin disables
    public void cleanup() {
        activeGliders.clear();
    }
}