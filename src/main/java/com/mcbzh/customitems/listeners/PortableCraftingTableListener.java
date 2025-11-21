package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class PortableCraftingTableListener implements Listener {

    private final CustomItemsPlugin plugin;

    public PortableCraftingTableListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) return;

        // Check if it's the portable crafting table
        if (!plugin.getItemManager().isCustomItem(item, "portable_crafting_table")) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);

            // Check permission
            if (!player.hasPermission("customitems.use.portable_crafting_table")) {
                String prefix = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.prefix", ""));
                String noPermMsg = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.no_permission", "&cYou don't have permission!"));
                player.sendMessage(prefix + noPermMsg);
                return;
            }

            // Open crafting table
            player.openWorkbench(null, true);

            String prefix = ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.prefix", ""));
            player.sendMessage(prefix + ChatColor.GREEN + "Opened portable crafting table!");
        }
    }
}