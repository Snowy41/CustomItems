package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.inventory.ItemStack;

public class RiptideListener implements Listener {

    private final CustomItemsPlugin plugin;

    public RiptideListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRiptide(PlayerRiptideEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        plugin.getLogger().info("PlayerRiptideEvent fired for " + player.getName());
        plugin.getLogger().info("Item type: " + item.getType());

        String itemId = plugin.getItemManager().getCustomItemId(item);
        plugin.getLogger().info("Custom item ID: " + itemId);

        if ("wind_spear".equals(itemId)) {
            plugin.getLogger().info("Wind Spear riptide confirmed!");

            // Riptide just fired! Now apply cooldown
            player.sendMessage("§f§l⚡ Wind Riptide!");

            // Get cooldown from config
            int cooldownSeconds = plugin.getConfig().getInt("items.wind_spear.cooldown", 5);
            long cooldownMs = cooldownSeconds * 1000L;

            // Set BOTH cooldowns (visual + tracking)
            int cooldownTicks = (int) (cooldownMs / 50);
            player.setCooldown(item.getType(), cooldownTicks);
            plugin.getAbilityManager().setCooldown(player, "wind_spear", cooldownMs);

            plugin.getLogger().info("Applied " + cooldownSeconds + "s cooldown to wind_spear");

            // Reset swimming state after riptide animation
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isValid()) {
                    player.setSwimming(false);
                    plugin.getLogger().info("Swimming state reset for " + player.getName());
                }
            }, 20L);
        }
    }
}