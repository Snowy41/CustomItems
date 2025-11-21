package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.persistence.PersistentDataType;

import java.util.Iterator;

public class CustomFurnaceHopperListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey furnaceTypeKey;

    public CustomFurnaceHopperListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.furnaceTypeKey = new NamespacedKey(plugin, "furnace_type");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onHopperMoveItem(InventoryMoveItemEvent event) {
        Inventory destination = event.getDestination();

        // Check if destination is a furnace
        if (!(destination instanceof FurnaceInventory)) {
            return;
        }

        FurnaceInventory furnaceInv = (FurnaceInventory) destination;

        // Get the furnace block
        InventoryHolder holder = furnaceInv.getHolder();
        if (!(holder instanceof Furnace)) {
            return;
        }

        Furnace furnace = (Furnace) holder;
        Block furnaceBlock = furnace.getBlock();

        // Check if it's a custom furnace
        if (!plugin.getCustomBlockManager().isCustomBlock(furnaceBlock.getLocation())) {
            return;
        }

        String furnaceType = furnace.getPersistentDataContainer().get(furnaceTypeKey, PersistentDataType.STRING);
        if (furnaceType == null || (!furnaceType.equals("advanced_furnace") && !furnaceType.equals("super_furnace"))) {
            return;
        }

        // Get the item being moved
        ItemStack item = event.getItem();

        // Cancel the default behavior - we'll handle it ourselves
        event.setCancelled(true);

        // Determine where the item should go using dynamic detection
        if (isFuel(item)) {
            // Try to add to fuel slot
            ItemStack fuelSlot = furnaceInv.getFuel();
            if (fuelSlot == null || fuelSlot.getType() == Material.AIR) {
                // Fuel slot is empty, place item there
                ItemStack toAdd = item.clone();
                toAdd.setAmount(1);
                furnaceInv.setFuel(toAdd);

                // Remove one item from source
                removeOneItemFromSource(event.getSource(), item);
            } else if (fuelSlot.isSimilar(item) && fuelSlot.getAmount() < fuelSlot.getMaxStackSize()) {
                // Fuel slot has same item and can stack
                fuelSlot.setAmount(fuelSlot.getAmount() + 1);

                // Remove one item from source
                removeOneItemFromSource(event.getSource(), item);
            }
            // NOTE: Empty buckets from lava bucket fuel will be pulled out by bottom hopper automatically
        } else if (isSmeltable(item)) {
            // Try to add to smelting slot
            ItemStack smeltSlot = furnaceInv.getSmelting();
            if (smeltSlot == null || smeltSlot.getType() == Material.AIR) {
                // Smelting slot is empty, place item there
                ItemStack toAdd = item.clone();
                toAdd.setAmount(1);
                furnaceInv.setSmelting(toAdd);

                // Remove one item from source
                removeOneItemFromSource(event.getSource(), item);
            } else if (smeltSlot.isSimilar(item) && smeltSlot.getAmount() < smeltSlot.getMaxStackSize()) {
                // Smelting slot has same item and can stack
                smeltSlot.setAmount(smeltSlot.getAmount() + 1);

                // Remove one item from source
                removeOneItemFromSource(event.getSource(), item);
            }
        }
    }

    /**
     * Handle hoppers picking up items dropped near custom furnaces
     * This prevents issues with item entities being picked up incorrectly
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onHopperPickupItem(InventoryPickupItemEvent event) {
        Inventory inventory = event.getInventory();

        // Check if this hopper is connected to a custom furnace
        if (inventory.getHolder() instanceof org.bukkit.block.Hopper) {
            org.bukkit.block.Hopper hopper = (org.bukkit.block.Hopper) inventory.getHolder();
            Block targetBlock = hopper.getBlock().getRelative(
                    ((org.bukkit.material.Hopper) hopper.getBlockData()).getFacing()
            );

            // If hopper is pointing at a custom furnace, let vanilla mechanics handle it
            if (plugin.getCustomBlockManager().isCustomBlock(targetBlock.getLocation())) {
                // Allow normal pickup - will be routed via InventoryMoveItemEvent
                return;
            }
        }
    }

    /**
     * Dynamically check if an item is valid fuel using Bukkit's fuel API
     */
    private boolean isFuel(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        // Special case: Empty buckets are NOT fuel (they're residue from lava buckets)
        if (item.getType() == Material.BUCKET) {
            return false;
        }

        // Use Bukkit's built-in fuel burn time check
        // If an item has a burn time > 0, it's fuel
        return item.getType().isFuel();
    }

    /**
     * Dynamically check if an item can be smelted by checking all furnace recipes
     */
    private boolean isSmeltable(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        // Check all registered furnace recipes to see if this item is smeltable
        Iterator<Recipe> recipeIterator = plugin.getServer().recipeIterator();

        while (recipeIterator.hasNext()) {
            Recipe recipe = recipeIterator.next();

            // Check if it's a furnace-type recipe (includes furnace, blast furnace, smoker, campfire)
            if (recipe instanceof FurnaceRecipe) {
                FurnaceRecipe furnaceRecipe = (FurnaceRecipe) recipe;

                // Check if the input matches this item
                ItemStack input = furnaceRecipe.getInput();
                if (input.getType() == item.getType()) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Remove one item from the source inventory
     */
    private void removeOneItemFromSource(Inventory source, ItemStack item) {
        for (int i = 0; i < source.getSize(); i++) {
            ItemStack slot = source.getItem(i);
            if (slot != null && slot.isSimilar(item)) {
                if (slot.getAmount() > 1) {
                    slot.setAmount(slot.getAmount() - 1);
                } else {
                    source.setItem(i, null);
                }
                break;
            }
        }
    }
}