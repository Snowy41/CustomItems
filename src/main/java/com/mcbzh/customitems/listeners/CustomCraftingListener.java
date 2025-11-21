package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class CustomCraftingListener implements Listener {

    private final CustomItemsPlugin plugin;

    public CustomCraftingListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();

        // Check for Crimson Grappling Hook recipe
        if (matchesCrimsonGrapplingHookRecipe(matrix)) {
            inventory.setResult(plugin.getItemManager().getCustomItem("crimson_grappling_hook"));
            return;
        }

        // Add more custom item recipes here as needed
    }

    private boolean matchesCrimsonGrapplingHookRecipe(ItemStack[] matrix) {
        // Recipe pattern:
        // NNN
        //  G
        //  N
        // Where N = nether_essence_core component, G = grappling_hook custom item

        if (matrix.length != 9) return false;

        ItemStack netherCore = plugin.getComponentManager().getComponent("nether_essence_core");

        // Check pattern
        return isCustomComponent(matrix[0], "nether_essence_core") &&
                isCustomComponent(matrix[1], "nether_essence_core") &&
                isCustomComponent(matrix[2], "nether_essence_core") &&
                isEmpty(matrix[3]) &&
                isCustomItem(matrix[4], "grappling_hook") &&
                isEmpty(matrix[5]) &&
                isEmpty(matrix[6]) &&
                isCustomComponent(matrix[7], "nether_essence_core") &&
                isEmpty(matrix[8]);
    }

    private boolean isCustomItem(ItemStack item, String customItemId) {
        if (item == null || item.getType() == Material.AIR) return false;
        String itemId = plugin.getItemManager().getCustomItemId(item);
        return itemId != null && itemId.equals(customItemId);
    }

    private boolean isCustomComponent(ItemStack item, String componentId) {
        if (item == null || item.getType() == Material.AIR) return false;
        String compId = plugin.getComponentManager().getComponentId(item);
        return compId != null && compId.equals(componentId);
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}