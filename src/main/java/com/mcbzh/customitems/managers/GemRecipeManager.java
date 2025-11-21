// GemRecipeManager.java - FIXED
package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

public class GemRecipeManager {

    private final CustomItemsPlugin plugin;
    private final GemManager gemManager;

    public GemRecipeManager(CustomItemsPlugin plugin, GemManager gemManager) {
        this.plugin = plugin;
        this.gemManager = gemManager;
        registerRecipes();
    }

    private void registerRecipes() {
        // Tier 1 Gems
        registerGemRecipe(GemType.RUBY, Material.REDSTONE, Material.DIAMOND);
        registerGemRecipe(GemType.SAPPHIRE, Material.LAPIS_LAZULI, Material.DIAMOND);
        registerGemRecipe(GemType.EMERALD, Material.EMERALD, Material.DIAMOND);
        registerGemRecipe(GemType.TOPAZ, Material.GOLD_NUGGET, Material.DIAMOND);

        // Tier 2 Gems
        registerGemRecipe(GemType.BLOOD_RUBY, Material.REDSTONE_BLOCK, Material.NETHERITE_INGOT);
        registerGemRecipe(GemType.OCEAN_SAPPHIRE, Material.LAPIS_BLOCK, Material.NETHERITE_INGOT);
        registerGemRecipe(GemType.FOREST_EMERALD, Material.EMERALD_BLOCK, Material.NETHERITE_INGOT);
        registerGemRecipe(GemType.SOLAR_TOPAZ, Material.GOLD_BLOCK, Material.NETHERITE_INGOT);

        // Tier 3 Gems
        registerAdvancedGemRecipe(GemType.DRAGON_HEART, Material.FIRE_CHARGE, Material.DRAGON_BREATH);
        registerAdvancedGemRecipe(GemType.WITHER_SOUL, Material.SOUL_SAND, Material.WITHER_SKELETON_SKULL);
        registerAdvancedGemRecipe(GemType.ENDER_CRYSTAL, Material.END_CRYSTAL, Material.DRAGON_HEAD);
        registerAdvancedGemRecipe(GemType.PRISM_SHARD, Material.PRISMARINE_CRYSTALS, Material.HEART_OF_THE_SEA);

        // Socket Scroll recipe
        registerSocketScrollRecipe();

        // Gemming Table recipe - REGISTER AFTER OTHER MANAGERS ARE LOADED
        // Schedule this to run after server is fully loaded
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            registerGemmingTableRecipe();
        }, 1L);
    }

    /**
     * Register a basic gem recipe (Tier 1-2)
     * Pattern:
     *   M M M
     *   M C M
     *   M M M
     */
    private void registerGemRecipe(GemType gemType, Material base, Material core) {
        ItemStack result = gemManager.getGem(gemType);
        NamespacedKey key = new NamespacedKey(plugin, "gem_" + gemType.name().toLowerCase());

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("MMM", "MCM", "MMM");
        recipe.setIngredient('M', base);
        recipe.setIngredient('C', core);

        Bukkit.addRecipe(recipe);
        plugin.getLogger().info("Registered recipe for " + gemType.name());
    }

    /**
     * Register an advanced gem recipe (Tier 3)
     * Pattern:
     *   N M N
     *   M C M
     *   N M N
     */
    private void registerAdvancedGemRecipe(GemType gemType, Material base, Material rare) {
        ItemStack result = gemManager.getGem(gemType);
        NamespacedKey key = new NamespacedKey(plugin, "gem_" + gemType.name().toLowerCase());

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("NMN", "MCM", "NMN");
        recipe.setIngredient('M', base);
        recipe.setIngredient('C', rare);
        recipe.setIngredient('N', Material.NETHER_STAR);

        Bukkit.addRecipe(recipe);
        plugin.getLogger().info("Registered recipe for " + gemType.name());
    }

    /**
     * Register socket scroll recipe
     */
    private void registerSocketScrollRecipe() {
        ItemStack result = plugin.getItemManager().getCustomItem("socket_scroll");
        if (result == null) {
            plugin.getLogger().warning("Socket scroll item not found!");
            return;
        }

        NamespacedKey key = new NamespacedKey(plugin, "socket_scroll");

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("DED", "EPE", "DED");
        recipe.setIngredient('D', Material.DIAMOND);
        recipe.setIngredient('E', Material.ENDER_PEARL);
        recipe.setIngredient('P', Material.PAPER);

        Bukkit.addRecipe(recipe);
        plugin.getLogger().info("Registered Socket Scroll recipe");
    }

    /**
     * Register gemming table recipe
     * FIXED: Now properly creates the custom item through ItemManager
     */
    private void registerGemmingTableRecipe() {
        // CRITICAL FIX: Try to get from ItemManager first (if it's registered as a custom item)
        ItemStack result = plugin.getItemManager().getCustomItem("gemming_table");

        // If not found in ItemManager, create it directly from GemmingTableManager
        if (result == null) {
            result = plugin.getGemmingTableManager().createGemmingTable();
            plugin.getLogger().info("Creating gemming table from GemmingTableManager");
        } else {
            plugin.getLogger().info("Using gemming table from ItemManager");
        }

        if (result == null) {
            plugin.getLogger().severe("FAILED TO CREATE GEMMING TABLE - Result is null!");
            return;
        }

        NamespacedKey key = new NamespacedKey(plugin, "gemming_table");

        // Remove old recipe if it exists
        try {
            Bukkit.removeRecipe(key);
        } catch (Exception e) {
            // Ignore - recipe might not exist yet
        }

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("DED", "NSN", "OOO");
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('E', Material.ENCHANTING_TABLE);
        recipe.setIngredient('N', Material.ENCHANTED_BOOK);
        recipe.setIngredient('S', Material.SMITHING_TABLE);
        recipe.setIngredient('O', Material.OBSIDIAN);

        boolean success = Bukkit.addRecipe(recipe);
        if (success) {
            plugin.getLogger().info("Successfully registered Gemming Table recipe");
        } else {
            plugin.getLogger().warning("Failed to register Gemming Table recipe - may already exist");
        }
    }
}