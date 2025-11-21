package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages recipes for crafting components
 */
public class ComponentRecipeManager {

    private final CustomItemsPlugin plugin;
    private final ComponentManager componentManager;
    private final Map<String, ItemStack[]> recipeIngredients;

    public ComponentRecipeManager(CustomItemsPlugin plugin, ComponentManager componentManager) {
        this.plugin = plugin;
        this.componentManager = componentManager;
        this.recipeIngredients = new HashMap<>();

        if (plugin.getConfig().getBoolean("components.recipes.enabled", true)) {
            registerComponentRecipes();
        }
    }

    /**
     * Get the recipe ingredients for a component
     * @param componentId Component identifier
     * @return Array of 9 ItemStacks for 3x3 grid, or null if no recipe
     */
    public ItemStack[] getRecipeIngredients(String componentId) {
        return recipeIngredients.get(componentId);
    }

    private void registerComponentRecipes() {
        // Tier 1 Component Recipes
        registerRefinedIronCoreRecipe();
        registerArcaneCrystalShardRecipe();
        registerEnchantedSilkRecipe();

        // Tier 2 Component Recipes
        registerNetherEssenceCoreRecipe();
        registerEnderCrystalFragmentRecipe();
        registerAncientMechanismRecipe();
        registerSpiritCoreRecipe();
        registerTemporalShardRecipe();
        registerEnderFragmentRecipe();

        // Tier 3 Component Recipes
        registerDragonScaleShardRecipe();
        registerWitherEssenceRecipe();
        registerStormHeartRecipe();
        registerGolemCoreFragmentRecipe();
    }

    // ==================== TIER 1 RECIPES ====================

    private void registerRefinedIronCoreRecipe() {
        ItemStack item = componentManager.getComponent("refined_iron_core");
        NamespacedKey key = new NamespacedKey(plugin, "refined_iron_core");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RIR", "IBI", "RIR");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('B', Material.IRON_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("refined_iron_core", new ItemStack[] {
                new ItemStack(Material.REDSTONE), new ItemStack(Material.IRON_INGOT), new ItemStack(Material.REDSTONE),
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.IRON_INGOT),
                new ItemStack(Material.REDSTONE), new ItemStack(Material.IRON_INGOT), new ItemStack(Material.REDSTONE)
        });
    }

    private void registerArcaneCrystalShardRecipe() {
        ItemStack item = componentManager.getComponent("arcane_crystal_shard");
        NamespacedKey key = new NamespacedKey(plugin, "arcane_crystal_shard");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" L ", "LDL", " L ");
        recipe.setIngredient('L', Material.LAPIS_LAZULI);
        recipe.setIngredient('D', Material.DIAMOND);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("arcane_crystal_shard", new ItemStack[] {
                null, new ItemStack(Material.LAPIS_LAZULI), null,
                new ItemStack(Material.LAPIS_LAZULI), new ItemStack(Material.DIAMOND), new ItemStack(Material.LAPIS_LAZULI),
                null, new ItemStack(Material.LAPIS_LAZULI), null
        });
    }

    private void registerEnchantedSilkRecipe() {
        ItemStack item = componentManager.getComponent("enchanted_silk");
        NamespacedKey key = new NamespacedKey(plugin, "enchanted_silk");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("SSS", "SES", "SSS");
        recipe.setIngredient('S', Material.STRING);
        recipe.setIngredient('E', Material.ENCHANTED_BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("enchanted_silk", new ItemStack[] {
                new ItemStack(Material.STRING), new ItemStack(Material.STRING), new ItemStack(Material.STRING),
                new ItemStack(Material.STRING), new ItemStack(Material.ENCHANTED_BOOK), new ItemStack(Material.STRING),
                new ItemStack(Material.STRING), new ItemStack(Material.STRING), new ItemStack(Material.STRING)
        });
    }

    // ==================== TIER 2 RECIPES ====================

    private void registerNetherEssenceCoreRecipe() {
        ItemStack item = componentManager.getComponent("nether_essence_core");
        NamespacedKey key = new NamespacedKey(plugin, "nether_essence_core");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("BBB", "BNB", "BBB");
        recipe.setIngredient('B', Material.BLAZE_POWDER);
        recipe.setIngredient('N', Material.NETHERITE_SCRAP);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("nether_essence_core", new ItemStack[] {
                new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.BLAZE_POWDER),
                new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.NETHERITE_SCRAP), new ItemStack(Material.BLAZE_POWDER),
                new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.BLAZE_POWDER)
        });
    }

    private void registerEnderCrystalFragmentRecipe() {
        ItemStack item = componentManager.getComponent("ender_crystal_fragment");
        NamespacedKey key = new NamespacedKey(plugin, "ender_crystal_fragment");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AEA", "EPE", "AEA");
        recipe.setIngredient('A', Material.AMETHYST_SHARD);
        recipe.setIngredient('E', Material.ENDER_PEARL);
        recipe.setIngredient('P', Material.ENDER_EYE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ender_crystal_fragment", new ItemStack[] {
                new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.AMETHYST_SHARD),
                new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.ENDER_EYE), new ItemStack(Material.ENDER_PEARL),
                new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.AMETHYST_SHARD)
        });
    }

    private void registerAncientMechanismRecipe() {
        ItemStack item = componentManager.getComponent("ancient_mechanism");
        NamespacedKey key = new NamespacedKey(plugin, "ancient_mechanism");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RCR", "CPC", "RCR");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('C', Material.CLOCK);
        recipe.setIngredient('P', Material.PISTON);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ancient_mechanism", new ItemStack[] {
                new ItemStack(Material.REDSTONE), new ItemStack(Material.CLOCK), new ItemStack(Material.REDSTONE),
                new ItemStack(Material.CLOCK), new ItemStack(Material.PISTON), new ItemStack(Material.CLOCK),
                new ItemStack(Material.REDSTONE), new ItemStack(Material.CLOCK), new ItemStack(Material.REDSTONE)
        });
    }

    private void registerSpiritCoreRecipe() {
        ItemStack item = componentManager.getComponent("spirit_core");
        NamespacedKey key = new NamespacedKey(plugin, "spirit_core");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("SGS", "GTG", "SGS");
        recipe.setIngredient('S', Material.SOUL_SAND);
        recipe.setIngredient('G', Material.GHAST_TEAR);
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("spirit_core", new ItemStack[] {
                new ItemStack(Material.SOUL_SAND), new ItemStack(Material.GHAST_TEAR), new ItemStack(Material.SOUL_SAND),
                new ItemStack(Material.GHAST_TEAR), new ItemStack(Material.TOTEM_OF_UNDYING), new ItemStack(Material.GHAST_TEAR),
                new ItemStack(Material.SOUL_SAND), new ItemStack(Material.GHAST_TEAR), new ItemStack(Material.SOUL_SAND)
        });
    }

    private void registerTemporalShardRecipe() {
        ItemStack item = componentManager.getComponent("temporal_shard");
        NamespacedKey key = new NamespacedKey(plugin, "temporal_shard");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RCR", "CDC", "RCR");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('C', Material.CLOCK);
        recipe.setIngredient('D', Material.DIAMOND);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("temporal_shard", new ItemStack[] {
                new ItemStack(Material.REDSTONE), new ItemStack(Material.CLOCK), new ItemStack(Material.REDSTONE),
                new ItemStack(Material.CLOCK), new ItemStack(Material.DIAMOND), new ItemStack(Material.CLOCK),
                new ItemStack(Material.REDSTONE), new ItemStack(Material.CLOCK), new ItemStack(Material.REDSTONE)
        });
    }

    private void registerEnderFragmentRecipe() {
        ItemStack item = componentManager.getComponent("ender_fragment");
        NamespacedKey key = new NamespacedKey(plugin, "ender_fragment");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("OEO", "EPE", "OEO");
        recipe.setIngredient('O', Material.OBSIDIAN);
        recipe.setIngredient('E', Material.ENDER_PEARL);
        recipe.setIngredient('P', Material.ENDER_EYE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ender_fragment", new ItemStack[] {
                new ItemStack(Material.OBSIDIAN), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.OBSIDIAN),
                new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.ENDER_EYE), new ItemStack(Material.ENDER_PEARL),
                new ItemStack(Material.OBSIDIAN), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.OBSIDIAN)
        });
    }

    // ==================== TIER 3 RECIPES ====================

    private void registerDragonScaleShardRecipe() {
        ItemStack item = componentManager.getComponent("dragon_scale_shard");
        NamespacedKey key = new NamespacedKey(plugin, "dragon_scale_shard");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("DED", "EHE", "DED");
        recipe.setIngredient('D', Material.DRAGON_BREATH);
        recipe.setIngredient('E', Material.END_CRYSTAL);
        recipe.setIngredient('H', Material.DRAGON_HEAD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("dragon_scale_shard", new ItemStack[] {
                new ItemStack(Material.DRAGON_BREATH), new ItemStack(Material.END_CRYSTAL), new ItemStack(Material.DRAGON_BREATH),
                new ItemStack(Material.END_CRYSTAL), new ItemStack(Material.DRAGON_HEAD), new ItemStack(Material.END_CRYSTAL),
                new ItemStack(Material.DRAGON_BREATH), new ItemStack(Material.END_CRYSTAL), new ItemStack(Material.DRAGON_BREATH)
        });
    }

    private void registerWitherEssenceRecipe() {
        ItemStack item = componentManager.getComponent("wither_essence");
        NamespacedKey key = new NamespacedKey(plugin, "wither_essence");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WSW", "SRS", "WSW");
        recipe.setIngredient('W', Material.WITHER_SKELETON_SKULL);
        recipe.setIngredient('S', Material.SOUL_SAND);
        recipe.setIngredient('R', Material.NETHER_STAR);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("wither_essence", new ItemStack[] {
                new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.SOUL_SAND), new ItemStack(Material.WITHER_SKELETON_SKULL),
                new ItemStack(Material.SOUL_SAND), new ItemStack(Material.NETHER_STAR), new ItemStack(Material.SOUL_SAND),
                new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.SOUL_SAND), new ItemStack(Material.WITHER_SKELETON_SKULL)
        });
    }

    private void registerStormHeartRecipe() {
        ItemStack item = componentManager.getComponent("storm_heart");
        NamespacedKey key = new NamespacedKey(plugin, "storm_heart");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("LTL", "THT", "LTL");
        recipe.setIngredient('L', Material.LIGHTNING_ROD);
        recipe.setIngredient('T', Material.TRIDENT);
        recipe.setIngredient('H', Material.HEART_OF_THE_SEA);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("storm_heart", new ItemStack[] {
                new ItemStack(Material.LIGHTNING_ROD), new ItemStack(Material.TRIDENT), new ItemStack(Material.LIGHTNING_ROD),
                new ItemStack(Material.TRIDENT), new ItemStack(Material.HEART_OF_THE_SEA), new ItemStack(Material.TRIDENT),
                new ItemStack(Material.LIGHTNING_ROD), new ItemStack(Material.TRIDENT), new ItemStack(Material.LIGHTNING_ROD)
        });
    }

    private void registerGolemCoreFragmentRecipe() {
        ItemStack item = componentManager.getComponent("golem_core_fragment");
        NamespacedKey key = new NamespacedKey(plugin, "golem_core_fragment");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("IEI", "EBE", "IEI");
        recipe.setIngredient('I', Material.IRON_BLOCK);
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('B', Material.BEACON);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("golem_core_fragment", new ItemStack[] {
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.IRON_BLOCK),
                new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.BEACON), new ItemStack(Material.EMERALD_BLOCK),
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.IRON_BLOCK)
        });
    }
}
