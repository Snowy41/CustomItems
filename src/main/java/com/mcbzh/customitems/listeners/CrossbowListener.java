package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;

public class CrossbowListener implements Listener {

    private final CustomItemsPlugin plugin;

    public CrossbowListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Prevent the firework crossbow from shooting normally
     * This prevents the vanilla crossbow behavior
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCrossbowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        ItemStack bow = event.getBow();

        if (bow == null) return;

        String itemId = plugin.getItemManager().getCustomItemId(bow);

        // Cancel vanilla crossbow shooting for custom crossbow
        if ("firework_crossbow".equals(itemId)) {
            event.setCancelled(true);
            plugin.getLogger().info("Cancelled vanilla crossbow shoot for firework_crossbow");
        }
    }
}