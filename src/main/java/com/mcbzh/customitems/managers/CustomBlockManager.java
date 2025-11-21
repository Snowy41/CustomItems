package com.mcbzh.customitems.managers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.logging.Level;

/**
 * Manages custom blocks in the world
 * Tracks which blocks are custom items and preserves them when mined
 */
public class CustomBlockManager {

    private final CustomItemsPlugin plugin;
    private final File dataFile;
    private final Gson gson;

    // Map of block locations to custom item IDs
    private final Map<String, String> customBlocks;

    // Set of custom items that can be placed as blocks
    private static final Set<String> PLACEABLE_CUSTOM_ITEMS = Set.of(
            "advanced_furnace",
            "super_furnace",
            "portable_crafting_table",
            "sleeping_bag",
            "eternal_torch",
            "gemming_table",
            "spawner_pickaxe_spawner" // Special case for spawners
    );

    public CustomBlockManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "custom_blocks.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.customBlocks = new HashMap<>();

        loadCustomBlocks();
    }

    /**
     * Register a block as a custom item
     */
    public void registerCustomBlock(Location location, String customItemId) {
        String key = locationToKey(location);
        customBlocks.put(key, customItemId);
        saveCustomBlocks();

        plugin.getLogger().fine("Registered custom block: " + customItemId + " at " +
                location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ());
    }

    /**
     * Unregister a custom block (when it's broken)
     */
    public void unregisterCustomBlock(Location location) {
        String key = locationToKey(location);
        String removed = customBlocks.remove(key);

        if (removed != null) {
            saveCustomBlocks();
            plugin.getLogger().fine("Unregistered custom block: " + removed + " at " +
                    location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ());
        }
    }

    /**
     * Check if a block is a custom item
     */
    public boolean isCustomBlock(Location location) {
        String key = locationToKey(location);
        return customBlocks.containsKey(key);
    }

    /**
     * Get the custom item ID for a block
     */
    public String getCustomItemId(Location location) {
        String key = locationToKey(location);
        return customBlocks.get(key);
    }

    /**
     * Check if a custom item can be placed as a block
     */
    public boolean isPlaceableCustomItem(String customItemId) {
        return PLACEABLE_CUSTOM_ITEMS.contains(customItemId);
    }

    /**
     * Get all placeable custom item IDs
     */
    public Set<String> getPlaceableCustomItems() {
        return new HashSet<>(PLACEABLE_CUSTOM_ITEMS);
    }

    /**
     * Convert location to storage key
     */
    private String locationToKey(Location loc) {
        if (loc.getWorld() == null) return "";
        return loc.getWorld().getName() + ":" +
                loc.getBlockX() + ":" +
                loc.getBlockY() + ":" +
                loc.getBlockZ();
    }

    /**
     * Convert storage key back to location
     */
    private Location keyToLocation(String key) {
        try {
            String[] parts = key.split(":");
            if (parts.length != 4) return null;

            String worldName = parts[0];
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            int z = Integer.parseInt(parts[3]);

            org.bukkit.World world = plugin.getServer().getWorld(worldName);
            if (world == null) return null;

            return new Location(world, x, y, z);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Load custom blocks from file
     */
    private void loadCustomBlocks() {
        if (!dataFile.exists()) {
            plugin.getLogger().info("No custom blocks data file found, starting fresh");
            return;
        }

        try (FileReader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<Map<String, String>>(){}.getType();
            Map<String, String> loaded = gson.fromJson(reader, type);

            if (loaded != null) {
                customBlocks.putAll(loaded);
                plugin.getLogger().info("Loaded " + customBlocks.size() + " custom block(s)");

                // Validate and clean up invalid blocks
                cleanupInvalidBlocks();
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load custom blocks", e);
        }
    }

    /**
     * Save custom blocks to file
     */
    private void saveCustomBlocks() {
        try {
            // Ensure parent directory exists
            if (!dataFile.getParentFile().exists()) {
                dataFile.getParentFile().mkdirs();
            }

            try (FileWriter writer = new FileWriter(dataFile)) {
                gson.toJson(customBlocks, writer);
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save custom blocks", e);
        }
    }

    /**
     * Clean up blocks that no longer exist in the world
     */
    private void cleanupInvalidBlocks() {
        List<String> toRemove = new ArrayList<>();

        for (String key : customBlocks.keySet()) {
            Location loc = keyToLocation(key);
            if (loc == null || loc.getWorld() == null) {
                toRemove.add(key);
                continue;
            }

            // Check if block still exists and is the correct type
            Block block = loc.getBlock();
            String customItemId = customBlocks.get(key);
            Material expectedMaterial = getExpectedMaterial(customItemId);

            if (expectedMaterial != null && block.getType() != expectedMaterial) {
                plugin.getLogger().warning("Custom block at " + key + " has wrong material, removing");
                toRemove.add(key);
            }
        }

        if (!toRemove.isEmpty()) {
            toRemove.forEach(customBlocks::remove);
            plugin.getLogger().info("Cleaned up " + toRemove.size() + " invalid custom block(s)");
            saveCustomBlocks();
        }
    }

    /**
     * Get the expected material type for a custom item
     */
    private Material getExpectedMaterial(String customItemId) {
        switch (customItemId) {
            case "advanced_furnace":
                return Material.FURNACE;
            case "super_furnace":
                return Material.BLAST_FURNACE;
            case "portable_crafting_table":
                return Material.CRAFTING_TABLE;
            case "sleeping_bag":
                return Material.RED_BED;
            case "eternal_torch":
                return Material.TORCH;
            case "gemming_table":
                return Material.SMITHING_TABLE;
            default:
                return null;
        }
    }

    /**
     * Get count of tracked custom blocks
     */
    public int getCustomBlockCount() {
        return customBlocks.size();
    }

    /**
     * Save all data (called on plugin disable)
     */
    public void saveAllData() {
        saveCustomBlocks();
        plugin.getLogger().info("Saved " + customBlocks.size() + " custom block(s)");
    }

    /**
     * Clear all data
     */
    public void clearAllData() {
        customBlocks.clear();
        saveCustomBlocks();
    }
}
