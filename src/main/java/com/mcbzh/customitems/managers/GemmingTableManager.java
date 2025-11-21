// GemmingTableManager.java
package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GemmingTableManager {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey tableKey;
    private final Set<Location> gemmingTables;

    public GemmingTableManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.tableKey = new NamespacedKey(plugin, "gemming_table");
        this.gemmingTables = new HashSet<>();
    }

    /**
     * Create gemming table item
     */
    public ItemStack createGemmingTable() {
        ItemStack item = new ItemStack(Material.SMITHING_TABLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lGemming Table");
        meta.setLore(Arrays.asList(
                "§7A mystical crafting station",
                "§7for socketing and gemming items",
                "",
                "§6Right-click to place",
                "§6Right-click placed table to use",
                "",
                "§5§oInfuse your gear with power!"
        ));

        meta.getPersistentDataContainer().set(tableKey, PersistentDataType.STRING, "gemming_table");

        item.setItemMeta(meta);
        return item;
    }

    /**
     * Check if item is a gemming table
     */
    public boolean isGemmingTable(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(tableKey, PersistentDataType.STRING);
    }

    /**
     * Register placed gemming table
     */
    public void registerTable(Location location) {
        gemmingTables.add(location);
    }

    /**
     * Unregister gemming table
     */
    public void unregisterTable(Location location) {
        gemmingTables.remove(location);
    }

    /**
     * Check if block is a gemming table
     */
    public boolean isPlacedTable(Block block) {
        return gemmingTables.contains(block.getLocation());
    }
}