package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.RecipeChoice;

import java.util.HashMap;
import java.util.Map;

public class RecipeManager {

    private final CustomItemsPlugin plugin;
    private final Map<String, ItemStack[]> recipeIngredients;

    public RecipeManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.recipeIngredients = new HashMap<>();

        if (plugin.getConfig().getBoolean("recipes.enabled", true)) {
            registerRecipes();
        }
    }

    /**
     * Helper method to get a component
     */
    private ItemStack getComponent(String componentId) {
        return plugin.getComponentManager().getComponent(componentId);
    }

    /**
     * Get the recipe ingredients for a custom item
     * @param itemId The custom item ID
     * @return Array of 9 ItemStacks representing the 3x3 crafting grid, or null if no recipe exists
     */
    public ItemStack[] getRecipeIngredients(String itemId) {
        return recipeIngredients.get(itemId);
    }

    private void registerRecipes() {
        // Original items (updated with components)
        registerAutoSmeltPickaxeRecipe();
        registerTreeCutterAxeRecipe();
        registerVeinMinerPickaxeRecipe();
        registerPortableBackpackRecipe();
        registerEnderBackpackRecipe();
        registerMagnetRingRecipe();
        registerTeleportPearlRecipe();
        registerNightVisionGogglesRecipe();
        registerSpeedBootsRecipe();
        registerGrapplingHookRecipe();
        registerAutoReplantHoeRecipe();
        registerUnbreakableBookRecipe();
        registerPortableCraftingTableRecipe();
        registerSleepingBagRecipe();
        registerAdvancedFurnaceRecipe();
        registerSuperFurnaceRecipe();
        registerRabbitsFootTalismanRecipe();
        registerSpiderEyePendantRecipe();
        registerNautilusShellCharmRecipe();
        registerPhantomMembraneGliderRecipe();
        registerFireResistCharmRecipe();
        registerBreezeRodDashRecipe();
        registerAmethystRevealRecipe();
        registerPrismarineShardSonarRecipe();
        registerHoneyRegenerationPotionRecipe();
        registerTrialKeyRingRecipe();
        registerWitherBoneMaceRecipe();
        registerLightningConductorTridentRecipe();
        registerBeeSaddleRecipe();
        registerGuardianGolemCoreRecipe();
        registerVillagerMoverRecipe();
        registerSpawnerPickaxeRecipe();
        registerWebSlingerGlovesRecipe();
        registerAnchorChainRecipe();
        registerSnifferEggTrackerRecipe();
        // New items with components
        registerFireworkCrossbowRecipe();
        storeGemmingTableRecipeDisplay();
        storeSocketScrollRecipeDisplay();

        registerEnderPouchRecipe();
        registerHarvesterScytheRecipe();
        registerRanchersLassoRecipe();
        registerMiningGauntletsRecipe();
        registerLumberCharmRecipe();
        registerFortuneCharmRecipe();
        registerBiomeCompassRecipe();
        registerNeptunesRodRecipe();
        registerWindSailRecipe();
        registerMedicKitRecipe();
        registerBardsLuteRecipe();
        registerSwapOrbRecipe();
        registerGamblersCoinRecipe();
        registerDisguiseMaskRecipe();
        registerCrimsonGrapplingHookRecipe();
        registerChorusFruitStaffRecipe();
        registerRealityAnchorRecipe();
        registerVillagerCharmRecipe();
        // Custom Enchantment Books
        registerFrostAspectBookRecipe();
        registerBerserkerBookRecipe();
        registerFeatherweightBookRecipe();
        registerExecuteBookRecipe();
        registerCriticalStrikeBookRecipe();
        registerPoisonAspectBookRecipe();
        registerWitherTouchBookRecipe();

        registerLifestealBookRecipe();
        registerArmorShredBookRecipe();
        registerBleedingEdgeBookRecipe();
        registerRegenerationBookRecipe();
        registerStoneSkinBookRecipe();
        registerEvasionBookRecipe();
        registerLastStandBookRecipe();
        registerCounterStrikeBookRecipe();

        registerAdvancedLootingBookRecipe();
        registerAdvancedEfficiencyBookRecipe();
        registerAdvancedSharpnessBookRecipe();
    }

    /**
     * Store recipe display for Gemming Table (recipe registered in GemRecipeManager)
     */
    private void storeGemmingTableRecipeDisplay() {
        recipeIngredients.put("gemming_table", new ItemStack[] {
                new ItemStack(Material.DIAMOND_BLOCK), new ItemStack(Material.ENCHANTING_TABLE), new ItemStack(Material.DIAMOND_BLOCK),
                new ItemStack(Material.ENCHANTED_BOOK), new ItemStack(Material.SMITHING_TABLE), new ItemStack(Material.ENCHANTED_BOOK),
                new ItemStack(Material.OBSIDIAN), new ItemStack(Material.OBSIDIAN), new ItemStack(Material.OBSIDIAN)
        });
    }


    /**
     * Store recipe display for Socket Scroll (recipe registered in GemRecipeManager)
     */
    private void storeSocketScrollRecipeDisplay() {
        recipeIngredients.put("socket_scroll", new ItemStack[] {
                new ItemStack(Material.DIAMOND), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.DIAMOND),
                new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.PAPER), new ItemStack(Material.ENDER_PEARL),
                new ItemStack(Material.DIAMOND), new ItemStack(Material.ENDER_PEARL), new ItemStack(Material.DIAMOND)
        });
    }

    private void registerAdvancedLootingBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("advanced_looting_book");
        NamespacedKey key = new NamespacedKey(plugin, "advanced_looting_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("DND", "SBS", "DND");
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('N', Material.EMERALD_BLOCK);
        recipe.setIngredient('S', Material.GOLDEN_CARROT);
        recipe.setIngredient('B', Material.ENCHANTED_BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("advanced_looting_book", new ItemStack[] {
                new ItemStack(Material.DIAMOND_BLOCK), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.DIAMOND_BLOCK),
                new ItemStack(Material.GOLDEN_CARROT), new ItemStack(Material.ENCHANTED_BOOK), new ItemStack(Material.GOLDEN_CARROT),
                new ItemStack(Material.DIAMOND_BLOCK), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.DIAMOND_BLOCK)
        });
    }

    private void registerWindSpearRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("wind_spear");
        NamespacedKey key = new NamespacedKey(plugin, "wind_spear");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("  B", " T ", "P  ");
        recipe.setIngredient('B', Material.BREEZE_ROD);
        recipe.setIngredient('T', Material.TRIDENT);
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("wind_spear", new ItemStack[] {
                null, null, new ItemStack(Material.BREEZE_ROD),
                null, new ItemStack(Material.TRIDENT), null,
                new ItemStack(Material.PHANTOM_MEMBRANE), null, null
        });
    }

    private void registerAdvancedEfficiencyBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("advanced_efficiency_book");
        NamespacedKey key = new NamespacedKey(plugin, "advanced_efficiency_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ANA", "RBR", "ANA");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("ancient_mechanism")));
        recipe.setIngredient('N', Material.DIAMOND_BLOCK);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);
        recipe.setIngredient('B', Material.ENCHANTED_BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("advanced_efficiency_book", new ItemStack[] {
                getComponent("ancient_mechanism"), new ItemStack(Material.DIAMOND_BLOCK), getComponent("ancient_mechanism"),
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.ENCHANTED_BOOK), new ItemStack(Material.REDSTONE_BLOCK),
                getComponent("ancient_mechanism"), new ItemStack(Material.DIAMOND_BLOCK), getComponent("ancient_mechanism")
        });
    }

    private void registerAdvancedSharpnessBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("advanced_sharpness_book");
        NamespacedKey key = new NamespacedKey(plugin, "advanced_sharpness_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WNW", "DBD", "WNW");
        recipe.setIngredient('W', new RecipeChoice.ExactChoice(getComponent("wither_essence")));
        recipe.setIngredient('N', Material.NETHERITE_SWORD);
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('B', Material.ENCHANTED_BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("advanced_sharpness_book", new ItemStack[] {
                getComponent("wither_essence"), new ItemStack(Material.NETHERITE_SWORD), getComponent("wither_essence"),
                new ItemStack(Material.DIAMOND_BLOCK), new ItemStack(Material.ENCHANTED_BOOK), new ItemStack(Material.DIAMOND_BLOCK),
                getComponent("wither_essence"), new ItemStack(Material.NETHERITE_SWORD), getComponent("wither_essence")
        });
    }

    private void registerWebSlingerGlovesRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("web_slinger_gloves");
        NamespacedKey key = new NamespacedKey(plugin, "web_slinger_gloves");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("SCS", "EGE", "SSS");
        recipe.setIngredient('S', Material.STRING);
        recipe.setIngredient('C', Material.COBWEB);
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("enchanted_silk")));
        recipe.setIngredient('G', Material.SPIDER_EYE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("web_slinger_gloves", new ItemStack[] {
                new ItemStack(Material.STRING), new ItemStack(Material.COBWEB), new ItemStack(Material.STRING),
                getComponent("enchanted_silk"), new ItemStack(Material.SPIDER_EYE), getComponent("enchanted_silk"),
                new ItemStack(Material.STRING), new ItemStack(Material.STRING), new ItemStack(Material.STRING)
        });
    }

    private void registerAnchorChainRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("anchor_chain");
        NamespacedKey key = new NamespacedKey(plugin, "anchor_chain");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("GHG", " C ", " G ");
        recipe.setIngredient('G', new RecipeChoice.ExactChoice(getComponent("golem_core_fragment")));
        recipe.setIngredient('H', Material.HEAVY_CORE);
        recipe.setIngredient('C', Material.CHAIN);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("anchor_chain", new ItemStack[] {
                getComponent("golem_core_fragment"), new ItemStack(Material.HEAVY_CORE), getComponent("golem_core_fragment"),
                null, new ItemStack(Material.CHAIN), null,
                null, getComponent("golem_core_fragment"), null
        });
    }

    private void registerSnifferEggTrackerRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("sniffer_egg_tracker");
        NamespacedKey key = new NamespacedKey(plugin, "sniffer_egg_tracker");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ASA", "SES", "ASA");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('S', new RecipeChoice.ExactChoice(getComponent("spirit_core")));
        recipe.setIngredient('E', Material.SNIFFER_EGG);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("sniffer_egg_tracker", new ItemStack[] {
                getComponent("arcane_crystal_shard"), getComponent("spirit_core"), getComponent("arcane_crystal_shard"),
                getComponent("spirit_core"), new ItemStack(Material.SNIFFER_EGG), getComponent("spirit_core"),
                getComponent("arcane_crystal_shard"), getComponent("spirit_core"), getComponent("arcane_crystal_shard")
        });
    }

    private void registerLifestealBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("lifesteal_book");
        NamespacedKey key = new NamespacedKey(plugin, "lifesteal_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RRR", "GBG", "RRR");
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);
        recipe.setIngredient('G', Material.GHAST_TEAR);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("lifesteal_book", new ItemStack[] {
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK),
                new ItemStack(Material.GHAST_TEAR), new ItemStack(Material.BOOK), new ItemStack(Material.GHAST_TEAR),
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK)
        });
    }

    private void registerFireworkCrossbowRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("firework_crossbow");
        NamespacedKey key = new NamespacedKey(plugin, "firework_crossbow");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RNR", " C ", " F ");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('N', new RecipeChoice.ExactChoice(getComponent("nether_essence_core")));
        recipe.setIngredient('C', Material.CROSSBOW);
        recipe.setIngredient('F', Material.FIREWORK_ROCKET);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("firework_crossbow", new ItemStack[] {
                getComponent("refined_iron_core"), getComponent("nether_essence_core"), getComponent("refined_iron_core"),
                null, new ItemStack(Material.CROSSBOW), null,
                null, new ItemStack(Material.FIREWORK_ROCKET), null
        });
    }

    private void registerArmorShredBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("armor_shred_book");
        NamespacedKey key = new NamespacedKey(plugin, "armor_shred_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("IAI", "ABA", "IAI");
        recipe.setIngredient('I', Material.IRON_BLOCK);
        recipe.setIngredient('A', Material.ANVIL);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("armor_shred_book", new ItemStack[] {
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.ANVIL), new ItemStack(Material.IRON_BLOCK),
                new ItemStack(Material.ANVIL), new ItemStack(Material.BOOK), new ItemStack(Material.ANVIL),
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.ANVIL), new ItemStack(Material.IRON_BLOCK)
        });
    }

    private void registerBleedingEdgeBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("bleeding_edge_book");
        NamespacedKey key = new NamespacedKey(plugin, "bleeding_edge_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RGR", "GBG", "RGR");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('G', Material.GLISTERING_MELON_SLICE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("bleeding_edge_book", new ItemStack[] {
                new ItemStack(Material.REDSTONE), new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.REDSTONE),
                new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.BOOK), new ItemStack(Material.GLISTERING_MELON_SLICE),
                new ItemStack(Material.REDSTONE), new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.REDSTONE)
        });
    }

    private void registerRegenerationBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("regeneration_book");
        NamespacedKey key = new NamespacedKey(plugin, "regeneration_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("GGG", "GBG", "GGG");
        recipe.setIngredient('G', Material.GLISTERING_MELON_SLICE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("regeneration_book", new ItemStack[] {
                new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.GLISTERING_MELON_SLICE),
                new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.BOOK), new ItemStack(Material.GLISTERING_MELON_SLICE),
                new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.GLISTERING_MELON_SLICE), new ItemStack(Material.GLISTERING_MELON_SLICE)
        });
    }

    private void registerStoneSkinBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("stone_skin_book");
        NamespacedKey key = new NamespacedKey(plugin, "stone_skin_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("OSO", "SBS", "OSO");
        recipe.setIngredient('O', Material.OBSIDIAN);
        recipe.setIngredient('S', Material.STONE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("stone_skin_book", new ItemStack[] {
                new ItemStack(Material.OBSIDIAN), new ItemStack(Material.STONE), new ItemStack(Material.OBSIDIAN),
                new ItemStack(Material.STONE), new ItemStack(Material.BOOK), new ItemStack(Material.STONE),
                new ItemStack(Material.OBSIDIAN), new ItemStack(Material.STONE), new ItemStack(Material.OBSIDIAN)
        });
    }

    private void registerEvasionBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("evasion_book");
        NamespacedKey key = new NamespacedKey(plugin, "evasion_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FPF", "PBP", "FPF");
        recipe.setIngredient('F', Material.FEATHER);
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("evasion_book", new ItemStack[] {
                new ItemStack(Material.FEATHER), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.FEATHER),
                new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.BOOK), new ItemStack(Material.PHANTOM_MEMBRANE),
                new ItemStack(Material.FEATHER), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.FEATHER)
        });
    }

    private void registerLastStandBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("last_stand_book");
        NamespacedKey key = new NamespacedKey(plugin, "last_stand_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("TET", "EBE", "TET");
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("last_stand_book", new ItemStack[] {
                new ItemStack(Material.TOTEM_OF_UNDYING), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.TOTEM_OF_UNDYING),
                new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.BOOK), new ItemStack(Material.EMERALD_BLOCK),
                new ItemStack(Material.TOTEM_OF_UNDYING), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.TOTEM_OF_UNDYING)
        });
    }

    private void registerCounterStrikeBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("counter_strike_book");
        NamespacedKey key = new NamespacedKey(plugin, "counter_strike_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("SRS", "RBR", "SRS");
        recipe.setIngredient('S', Material.IRON_SWORD);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("counter_strike_book", new ItemStack[] {
                new ItemStack(Material.IRON_SWORD), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.IRON_SWORD),
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.BOOK), new ItemStack(Material.REDSTONE_BLOCK),
                new ItemStack(Material.IRON_SWORD), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.IRON_SWORD)
        });
    }

    // ==================== UPDATED RECIPES WITH COMPONENTS ====================

    private void registerAutoSmeltPickaxeRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("auto_smelt_pickaxe");
        NamespacedKey key = new NamespacedKey(plugin, "auto_smelt_pickaxe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RRR", " P ", " S ");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('P', Material.DIAMOND_PICKAXE);
        recipe.setIngredient('S', Material.STICK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("auto_smelt_pickaxe", new ItemStack[] {
                getComponent("refined_iron_core"), getComponent("refined_iron_core"), getComponent("refined_iron_core"),
                null, new ItemStack(Material.DIAMOND_PICKAXE), null,
                null, new ItemStack(Material.STICK), null
        });
    }

    private void registerTreeCutterAxeRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("tree_cutter_axe");
        NamespacedKey key = new NamespacedKey(plugin, "tree_cutter_axe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RAR", " A ", " S ");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('A', Material.DIAMOND_AXE);
        recipe.setIngredient('S', Material.STICK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("tree_cutter_axe", new ItemStack[] {
                getComponent("refined_iron_core"), new ItemStack(Material.DIAMOND_AXE), getComponent("refined_iron_core"),
                null, new ItemStack(Material.DIAMOND_AXE), null,
                null, new ItemStack(Material.STICK), null
        });
    }

    private void registerFrostAspectBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("frost_aspect_book");
        NamespacedKey key = new NamespacedKey(plugin, "frost_aspect_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("IPI", "PBP", "IPI");
        recipe.setIngredient('I', Material.ICE);
        recipe.setIngredient('P', Material.PACKED_ICE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("frost_aspect_book", new ItemStack[] {
                new ItemStack(Material.ICE), new ItemStack(Material.PACKED_ICE), new ItemStack(Material.ICE),
                new ItemStack(Material.PACKED_ICE), new ItemStack(Material.BOOK), new ItemStack(Material.PACKED_ICE),
                new ItemStack(Material.ICE), new ItemStack(Material.PACKED_ICE), new ItemStack(Material.ICE)
        });
    }

    private void registerBerserkerBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("berserker_book");
        NamespacedKey key = new NamespacedKey(plugin, "berserker_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RRR", "NBN", "RRR");
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);
        recipe.setIngredient('N', Material.NETHERITE_SCRAP);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("berserker_book", new ItemStack[] {
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK),
                new ItemStack(Material.NETHERITE_SCRAP), new ItemStack(Material.BOOK), new ItemStack(Material.NETHERITE_SCRAP),
                new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.REDSTONE_BLOCK)
        });
    }

    private void registerFeatherweightBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("featherweight_book");
        NamespacedKey key = new NamespacedKey(plugin, "featherweight_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FPF", "PBP", "FPF");
        recipe.setIngredient('F', Material.FEATHER);
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("featherweight_book", new ItemStack[] {
                new ItemStack(Material.FEATHER), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.FEATHER),
                new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.BOOK), new ItemStack(Material.PHANTOM_MEMBRANE),
                new ItemStack(Material.FEATHER), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.FEATHER)
        });
    }

    private void registerExecuteBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("execute_book");
        NamespacedKey key = new NamespacedKey(plugin, "execute_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("NSN", "SBS", "NSN");
        recipe.setIngredient('N', Material.NETHER_STAR);
        recipe.setIngredient('S', Material.WITHER_SKELETON_SKULL);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("execute_book", new ItemStack[] {
                new ItemStack(Material.NETHER_STAR), new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.NETHER_STAR),
                new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.BOOK), new ItemStack(Material.WITHER_SKELETON_SKULL),
                new ItemStack(Material.NETHER_STAR), new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.NETHER_STAR)
        });
    }

    private void registerCriticalStrikeBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("critical_strike_book");
        NamespacedKey key = new NamespacedKey(plugin, "critical_strike_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("DGD", "GBG", "DGD");
        recipe.setIngredient('D', Material.DIAMOND);
        recipe.setIngredient('G', Material.GOLD_BLOCK);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("critical_strike_book", new ItemStack[] {
                new ItemStack(Material.DIAMOND), new ItemStack(Material.GOLD_BLOCK), new ItemStack(Material.DIAMOND),
                new ItemStack(Material.GOLD_BLOCK), new ItemStack(Material.BOOK), new ItemStack(Material.GOLD_BLOCK),
                new ItemStack(Material.DIAMOND), new ItemStack(Material.GOLD_BLOCK), new ItemStack(Material.DIAMOND)
        });
    }

    private void registerPoisonAspectBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("poison_aspect_book");
        NamespacedKey key = new NamespacedKey(plugin, "poison_aspect_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("SPS", "PBP", "SPS");
        recipe.setIngredient('S', Material.SPIDER_EYE);
        recipe.setIngredient('P', Material.POISONOUS_POTATO);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("poison_aspect_book", new ItemStack[] {
                new ItemStack(Material.SPIDER_EYE), new ItemStack(Material.POISONOUS_POTATO), new ItemStack(Material.SPIDER_EYE),
                new ItemStack(Material.POISONOUS_POTATO), new ItemStack(Material.BOOK), new ItemStack(Material.POISONOUS_POTATO),
                new ItemStack(Material.SPIDER_EYE), new ItemStack(Material.POISONOUS_POTATO), new ItemStack(Material.SPIDER_EYE)
        });
    }

    private void registerWitherTouchBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("wither_touch_book");
        NamespacedKey key = new NamespacedKey(plugin, "wither_touch_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WSW", "SBS", "WSW");
        recipe.setIngredient('W', Material.WITHER_ROSE);
        recipe.setIngredient('S', Material.SOUL_SAND);
        recipe.setIngredient('B', Material.BOOK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("wither_touch_book", new ItemStack[] {
                new ItemStack(Material.WITHER_ROSE), new ItemStack(Material.SOUL_SAND), new ItemStack(Material.WITHER_ROSE),
                new ItemStack(Material.SOUL_SAND), new ItemStack(Material.BOOK), new ItemStack(Material.SOUL_SAND),
                new ItemStack(Material.WITHER_ROSE), new ItemStack(Material.SOUL_SAND), new ItemStack(Material.WITHER_ROSE)
        });
    }

    private void registerVeinMinerPickaxeRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("vein_miner_pickaxe");
        NamespacedKey key = new NamespacedKey(plugin, "vein_miner_pickaxe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("NAN", " P ", " N ");
        recipe.setIngredient('N', new RecipeChoice.ExactChoice(getComponent("nether_essence_core")));
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("ancient_mechanism")));
        recipe.setIngredient('P', Material.NETHERITE_PICKAXE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("vein_miner_pickaxe", new ItemStack[] {
                getComponent("nether_essence_core"), getComponent("ancient_mechanism"), getComponent("nether_essence_core"),
                null, new ItemStack(Material.NETHERITE_PICKAXE), null,
                null, getComponent("nether_essence_core"), null
        });
    }

    private void registerPortableBackpackRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("portable_backpack");
        NamespacedKey key = new NamespacedKey(plugin, "portable_backpack");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ESE", "LCL", "ESE");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("enchanted_silk")));
        recipe.setIngredient('S', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('C', Material.CHEST);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("portable_backpack", new ItemStack[] {
                getComponent("enchanted_silk"), getComponent("arcane_crystal_shard"), getComponent("enchanted_silk"),
                new ItemStack(Material.LEATHER), new ItemStack(Material.CHEST), new ItemStack(Material.LEATHER),
                getComponent("enchanted_silk"), getComponent("arcane_crystal_shard"), getComponent("enchanted_silk")
        });
    }

    private void registerEnderBackpackRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("ender_backpack");
        NamespacedKey key = new NamespacedKey(plugin, "ender_backpack");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FFF", "ECE", "FFF");
        recipe.setIngredient('F', new RecipeChoice.ExactChoice(getComponent("ender_fragment")));
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("ender_crystal_fragment")));
        recipe.setIngredient('C', Material.ENDER_CHEST);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ender_backpack", new ItemStack[] {
                getComponent("ender_fragment"), getComponent("ender_fragment"), getComponent("ender_fragment"),
                getComponent("ender_crystal_fragment"), new ItemStack(Material.ENDER_CHEST), getComponent("ender_crystal_fragment"),
                getComponent("ender_fragment"), getComponent("ender_fragment"), getComponent("ender_fragment")
        });
    }

    private void registerMagnetRingRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("magnet_ring");
        NamespacedKey key = new NamespacedKey(plugin, "magnet_ring");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" A ", "GRG", " A ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('G', Material.GOLD_INGOT);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("magnet_ring", new ItemStack[] {
                null, getComponent("arcane_crystal_shard"), null,
                new ItemStack(Material.GOLD_INGOT), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.GOLD_INGOT),
                null, getComponent("arcane_crystal_shard"), null
        });
    }

    private void registerTeleportPearlRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("teleport_pearl");
        NamespacedKey key = new NamespacedKey(plugin, "teleport_pearl");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" E ", "FPF", " E ");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("ender_crystal_fragment")));
        recipe.setIngredient('F', new RecipeChoice.ExactChoice(getComponent("ender_fragment")));
        recipe.setIngredient('P', Material.ENDER_EYE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("teleport_pearl", new ItemStack[] {
                null, getComponent("ender_crystal_fragment"), null,
                getComponent("ender_fragment"), new ItemStack(Material.ENDER_EYE), getComponent("ender_fragment"),
                null, getComponent("ender_crystal_fragment"), null
        });
    }

    private void registerNightVisionGogglesRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("night_vision_goggles");
        NamespacedKey key = new NamespacedKey(plugin, "night_vision_goggles");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AAA", "AHA", "   ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('H', Material.GOLDEN_HELMET);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("night_vision_goggles", new ItemStack[] {
                getComponent("arcane_crystal_shard"), getComponent("arcane_crystal_shard"), getComponent("arcane_crystal_shard"),
                getComponent("arcane_crystal_shard"), new ItemStack(Material.GOLDEN_HELMET), getComponent("arcane_crystal_shard"),
                null, null, null
        });
    }

    private void registerSpeedBootsRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("speed_boots");
        NamespacedKey key = new NamespacedKey(plugin, "speed_boots");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("   ", "RBR", "A A");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('B', Material.DIAMOND_BOOTS);
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("speed_boots", new ItemStack[] {
                null, null, null,
                getComponent("refined_iron_core"), new ItemStack(Material.DIAMOND_BOOTS), getComponent("refined_iron_core"),
                getComponent("arcane_crystal_shard"), null, getComponent("arcane_crystal_shard")
        });
    }

    private void registerGrapplingHookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("grappling_hook");
        NamespacedKey key = new NamespacedKey(plugin, "grappling_hook");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("  R", " SR", "F  ");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('S', Material.STRING);
        recipe.setIngredient('F', Material.FISHING_ROD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("grappling_hook", new ItemStack[] {
                null, null, getComponent("refined_iron_core"),
                null, new ItemStack(Material.STRING), getComponent("refined_iron_core"),
                new ItemStack(Material.FISHING_ROD), null, null
        });
    }

    private void registerAutoReplantHoeRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("auto_replant_hoe");
        NamespacedKey key = new NamespacedKey(plugin, "auto_replant_hoe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AAA", " H ", " S ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('H', Material.DIAMOND_HOE);
        recipe.setIngredient('S', Material.STICK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("auto_replant_hoe", new ItemStack[] {
                getComponent("arcane_crystal_shard"), getComponent("arcane_crystal_shard"), getComponent("arcane_crystal_shard"),
                null, new ItemStack(Material.DIAMOND_HOE), null,
                null, new ItemStack(Material.STICK), null
        });
    }

    // ==================== NEW ITEM RECIPES WITH COMPONENTS ====================

    private void registerEnderPouchRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("ender_pouch");
        NamespacedKey key = new NamespacedKey(plugin, "ender_pouch");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("EFE", "LCL", "EFE");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("ender_fragment")));
        recipe.setIngredient('F', new RecipeChoice.ExactChoice(getComponent("ender_crystal_fragment")));
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('C', Material.CHEST);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ender_pouch", new ItemStack[] {
                getComponent("ender_fragment"), getComponent("ender_crystal_fragment"), getComponent("ender_fragment"),
                new ItemStack(Material.LEATHER), new ItemStack(Material.CHEST), new ItemStack(Material.LEATHER),
                getComponent("ender_fragment"), getComponent("ender_crystal_fragment"), getComponent("ender_fragment")
        });
    }

    private void registerHarvesterScytheRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("harvester_scythe");
        NamespacedKey key = new NamespacedKey(plugin, "harvester_scythe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AAA", " H ", " R ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("ancient_mechanism")));
        recipe.setIngredient('H', Material.DIAMOND_HOE);
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("harvester_scythe", new ItemStack[] {
                getComponent("ancient_mechanism"), getComponent("ancient_mechanism"), getComponent("ancient_mechanism"),
                null, new ItemStack(Material.DIAMOND_HOE), null,
                null, getComponent("refined_iron_core"), null
        });
    }

    private void registerRanchersLassoRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("ranchers_lasso");
        NamespacedKey key = new NamespacedKey(plugin, "ranchers_lasso");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" E ", "ELE", " E ");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("enchanted_silk")));
        recipe.setIngredient('L', Material.LEAD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("ranchers_lasso", new ItemStack[] {
                null, getComponent("enchanted_silk"), null,
                getComponent("enchanted_silk"), new ItemStack(Material.LEAD), getComponent("enchanted_silk"),
                null, getComponent("enchanted_silk"), null
        });
    }

    private void registerMiningGauntletsRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("mining_gauntlets");
        NamespacedKey key = new NamespacedKey(plugin, "mining_gauntlets");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("RRR", "RPR", "RRR");
        recipe.setIngredient('R', new RecipeChoice.ExactChoice(getComponent("refined_iron_core")));
        recipe.setIngredient('P', Material.GOLDEN_PICKAXE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("mining_gauntlets", new ItemStack[] {
                getComponent("refined_iron_core"), getComponent("refined_iron_core"), getComponent("refined_iron_core"),
                getComponent("refined_iron_core"), new ItemStack(Material.GOLDEN_PICKAXE), getComponent("refined_iron_core"),
                getComponent("refined_iron_core"), getComponent("refined_iron_core"), getComponent("refined_iron_core")
        });
    }

    private void registerLumberCharmRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("lumber_charm");
        NamespacedKey key = new NamespacedKey(plugin, "lumber_charm");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" A ", "ASA", " A ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('S', Material.OAK_SAPLING);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("lumber_charm", new ItemStack[] {
                null, getComponent("arcane_crystal_shard"), null,
                getComponent("arcane_crystal_shard"), new ItemStack(Material.OAK_SAPLING), getComponent("arcane_crystal_shard"),
                null, getComponent("arcane_crystal_shard"), null
        });
    }

    private void registerFortuneCharmRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("fortune_charm");
        NamespacedKey key = new NamespacedKey(plugin, "fortune_charm");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" S ", "SDS", " S ");
        recipe.setIngredient('S', new RecipeChoice.ExactChoice(getComponent("spirit_core")));
        recipe.setIngredient('D', Material.DIAMOND);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("fortune_charm", new ItemStack[] {
                null, getComponent("spirit_core"), null,
                getComponent("spirit_core"), new ItemStack(Material.DIAMOND), getComponent("spirit_core"),
                null, getComponent("spirit_core"), null
        });
    }

    private void registerBiomeCompassRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("biome_compass");
        NamespacedKey key = new NamespacedKey(plugin, "biome_compass");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" A ", "ACA", " A ");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("arcane_crystal_shard")));
        recipe.setIngredient('C', Material.COMPASS);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("biome_compass", new ItemStack[] {
                null, getComponent("arcane_crystal_shard"), null,
                getComponent("arcane_crystal_shard"), new ItemStack(Material.COMPASS), getComponent("arcane_crystal_shard"),
                null, getComponent("arcane_crystal_shard"), null
        });
    }

    private void registerNeptunesRodRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("neptunes_rod");
        NamespacedKey key = new NamespacedKey(plugin, "neptunes_rod");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("  E", " FE", "F  ");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("ender_fragment")));
        recipe.setIngredient('F', Material.FISHING_ROD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("neptunes_rod", new ItemStack[] {
                null, null, getComponent("ender_fragment"),
                null, new ItemStack(Material.FISHING_ROD), getComponent("ender_fragment"),
                new ItemStack(Material.FISHING_ROD), null, null
        });
    }

    private void registerWindSailRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("wind_sail");
        NamespacedKey key = new NamespacedKey(plugin, "wind_sail");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("EEE", "EPE", "EEE");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("enchanted_silk")));
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("wind_sail", new ItemStack[] {
                getComponent("enchanted_silk"), getComponent("enchanted_silk"), getComponent("enchanted_silk"),
                getComponent("enchanted_silk"), new ItemStack(Material.PHANTOM_MEMBRANE), getComponent("enchanted_silk"),
                getComponent("enchanted_silk"), getComponent("enchanted_silk"), getComponent("enchanted_silk")
        });
    }

    private void registerMedicKitRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("medic_kit");
        NamespacedKey key = new NamespacedKey(plugin, "medic_kit");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AMA", "AGA", "AAA");
        recipe.setIngredient('A', new RecipeChoice.ExactChoice(getComponent("ancient_mechanism")));
        recipe.setIngredient('M', new RecipeChoice.ExactChoice(getComponent("spirit_core")));
        recipe.setIngredient('G', Material.GOLDEN_APPLE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("medic_kit", new ItemStack[] {
                getComponent("ancient_mechanism"), getComponent("spirit_core"), getComponent("ancient_mechanism"),
                getComponent("ancient_mechanism"), new ItemStack(Material.GOLDEN_APPLE), getComponent("ancient_mechanism"),
                getComponent("ancient_mechanism"), getComponent("ancient_mechanism"), getComponent("ancient_mechanism")
        });
    }

    private void registerBardsLuteRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("bards_lute");
        NamespacedKey key = new NamespacedKey(plugin, "bards_lute");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ESE", "ENE", "ESE");
        recipe.setIngredient('E', new RecipeChoice.ExactChoice(getComponent("enchanted_silk")));
        recipe.setIngredient('S', new RecipeChoice.ExactChoice(getComponent("spirit_core")));
        recipe.setIngredient('N', Material.NOTE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("bards_lute", new ItemStack[] {
                getComponent("enchanted_silk"), getComponent("spirit_core"), getComponent("enchanted_silk"),
                getComponent("enchanted_silk"), new ItemStack(Material.NOTE_BLOCK), getComponent("enchanted_silk"),
                getComponent("enchanted_silk"), getComponent("spirit_core"), getComponent("enchanted_silk")
        });
    }

    private void registerSwapOrbRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("swap_orb");
        NamespacedKey key = new NamespacedKey(plugin, "swap_orb");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FTF", "TPT", "FTF");
        recipe.setIngredient('F', new RecipeChoice.ExactChoice(getComponent("ender_fragment")));
        recipe.setIngredient('T', new RecipeChoice.ExactChoice(getComponent("temporal_shard")));
        recipe.setIngredient('P', Material.ENDER_PEARL);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("swap_orb", new ItemStack[] {
                getComponent("ender_fragment"), getComponent("temporal_shard"), getComponent("ender_fragment"),
                getComponent("temporal_shard"), new ItemStack(Material.ENDER_PEARL), getComponent("temporal_shard"),
                getComponent("ender_fragment"), getComponent("temporal_shard"), getComponent("ender_fragment")
        });
    }

    private void registerGamblersCoinRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("gamblers_coin");
        NamespacedKey key = new NamespacedKey(plugin, "gamblers_coin");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" S ", "SGS", " S ");
        recipe.setIngredient('S', new RecipeChoice.ExactChoice(getComponent("spirit_core")));
        recipe.setIngredient('G', Material.GOLD_INGOT);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("gamblers_coin", new ItemStack[] {
                null, getComponent("spirit_core"), null,
                getComponent("spirit_core"), new ItemStack(Material.GOLD_INGOT), getComponent("spirit_core"),
                null, getComponent("spirit_core"), null
        });
    }

    private void registerDisguiseMaskRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("disguise_mask");
        NamespacedKey key = new NamespacedKey(plugin, "disguise_mask");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("TTT", "TPT", "TTT");
        recipe.setIngredient('T', new RecipeChoice.ExactChoice(getComponent("temporal_shard")));
        recipe.setIngredient('P', Material.CARVED_PUMPKIN);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("disguise_mask", new ItemStack[] {
                getComponent("temporal_shard"), getComponent("temporal_shard"), getComponent("temporal_shard"),
                getComponent("temporal_shard"), new ItemStack(Material.CARVED_PUMPKIN), getComponent("temporal_shard"),
                getComponent("temporal_shard"), getComponent("temporal_shard"), getComponent("temporal_shard")
        });
    }

    private void registerCrimsonGrapplingHookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("crimson_grappling_hook");
        NamespacedKey key = new NamespacedKey(plugin, "crimson_grappling_hook");

        recipeIngredients.put("crimson_grappling_hook", new ItemStack[] {
                getComponent("nether_essence_core"), getComponent("nether_essence_core"), getComponent("nether_essence_core"),
                null, plugin.getItemManager().getCustomItem("grappling_hook"), null,
                null, getComponent("nether_essence_core"), null
        });
    }

    private void registerChorusFruitStaffRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("chorus_fruit_staff");
        NamespacedKey key = new NamespacedKey(plugin, "chorus_fruit_staff");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("DDD", " E ", " D ");
        recipe.setIngredient('D', new RecipeChoice.ExactChoice(getComponent("dragon_scale_shard")));
        recipe.setIngredient('E', Material.END_ROD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("chorus_fruit_staff", new ItemStack[] {
                getComponent("dragon_scale_shard"), getComponent("dragon_scale_shard"), getComponent("dragon_scale_shard"),
                null, new ItemStack(Material.END_ROD), null,
                null, getComponent("dragon_scale_shard"), null
        });
    }

    private void registerRealityAnchorRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("reality_anchor");
        NamespacedKey key = new NamespacedKey(plugin, "reality_anchor");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("DGD", "GBG", "DGD");
        recipe.setIngredient('D', new RecipeChoice.ExactChoice(getComponent("dragon_scale_shard")));
        recipe.setIngredient('G', new RecipeChoice.ExactChoice(getComponent("golem_core_fragment")));
        recipe.setIngredient('B', Material.BEACON);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("reality_anchor", new ItemStack[] {
                getComponent("dragon_scale_shard"), getComponent("golem_core_fragment"), getComponent("dragon_scale_shard"),
                getComponent("golem_core_fragment"), new ItemStack(Material.BEACON), getComponent("golem_core_fragment"),
                getComponent("dragon_scale_shard"), getComponent("golem_core_fragment"), getComponent("dragon_scale_shard")
        });
    }

    private void registerVillagerCharmRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("villager_charm");
        NamespacedKey key = new NamespacedKey(plugin, "villager_charm");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" E ", "EBE", " E ");
        recipe.setIngredient('E', Material.EMERALD);
        recipe.setIngredient('B', Material.EMERALD_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("villager_charm", new ItemStack[] {
                null, new ItemStack(Material.EMERALD), null,
                new ItemStack(Material.EMERALD), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.EMERALD),
                null, new ItemStack(Material.EMERALD), null
        });
    }

    // ==================== KEEP ORIGINAL RECIPES (No Component Changes) ====================

    private void registerSpawnerPickaxeRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("spawner_pickaxe");
        NamespacedKey key = new NamespacedKey(plugin, "spawner_pickaxe");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ESE", "NPN", " S ");
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('S', Material.NETHER_STAR);
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('P', Material.NETHERITE_PICKAXE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("spawner_pickaxe", new ItemStack[] {
                new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.NETHER_STAR), new ItemStack(Material.EMERALD_BLOCK),
                new ItemStack(Material.NETHERITE_INGOT), new ItemStack(Material.NETHERITE_PICKAXE), new ItemStack(Material.NETHERITE_INGOT),
                null, new ItemStack(Material.NETHER_STAR), null
        });
    }

    private void registerVillagerMoverRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("villager_mover");
        NamespacedKey key = new NamespacedKey(plugin, "villager_mover");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" E ", "LRL", " L ");
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('L', Material.LEAD);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("villager_mover", new ItemStack[] {
                null, new ItemStack(Material.EMERALD_BLOCK), null,
                new ItemStack(Material.LEAD), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.LEAD),
                null, new ItemStack(Material.LEAD), null
        });
    }

    private void registerBeeSaddleRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("bee_saddle");
        NamespacedKey key = new NamespacedKey(plugin, "bee_saddle");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("HBH", "LSL", "HBH");
        recipe.setIngredient('H', Material.HONEYCOMB);
        recipe.setIngredient('B', Material.HONEY_BOTTLE);
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('S', Material.SADDLE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("bee_saddle", new ItemStack[] {
                new ItemStack(Material.HONEYCOMB), new ItemStack(Material.HONEY_BOTTLE), new ItemStack(Material.HONEYCOMB),
                new ItemStack(Material.LEATHER), new ItemStack(Material.SADDLE), new ItemStack(Material.LEATHER),
                new ItemStack(Material.HONEYCOMB), new ItemStack(Material.HONEY_BOTTLE), new ItemStack(Material.HONEYCOMB)
        });
    }

    private void registerGuardianGolemCoreRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("guardian_golem_core");
        NamespacedKey key = new NamespacedKey(plugin, "guardian_golem_core");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("IEI", "PBP", "IRI");
        recipe.setIngredient('I', Material.IRON_BLOCK);
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('P', Material.PUMPKIN);
        recipe.setIngredient('B', Material.IRON_BLOCK);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("guardian_golem_core", new ItemStack[] {
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.IRON_BLOCK),
                new ItemStack(Material.PUMPKIN), new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.PUMPKIN),
                new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.IRON_BLOCK)
        });
    }

    private void registerRabbitsFootTalismanRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("rabbits_foot_talisman");
        NamespacedKey key = new NamespacedKey(plugin, "rabbits_foot_talisman");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" R ", "RSR", " R ");
        recipe.setIngredient('R', Material.RABBIT_FOOT);
        recipe.setIngredient('S', Material.STRING);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("rabbits_foot_talisman", new ItemStack[] {
                null, new ItemStack(Material.RABBIT_FOOT), null,
                new ItemStack(Material.RABBIT_FOOT), new ItemStack(Material.STRING), new ItemStack(Material.RABBIT_FOOT),
                null, new ItemStack(Material.RABBIT_FOOT), null
        });
    }

    private void registerSpiderEyePendantRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("spider_eye_pendant");
        NamespacedKey key = new NamespacedKey(plugin, "spider_eye_pendant");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" S ", "SFS", " C ");
        recipe.setIngredient('S', Material.SPIDER_EYE);
        recipe.setIngredient('F', Material.FERMENTED_SPIDER_EYE);
        recipe.setIngredient('C', Material.CHAIN);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("spider_eye_pendant", new ItemStack[] {
                null, new ItemStack(Material.SPIDER_EYE), null,
                new ItemStack(Material.SPIDER_EYE), new ItemStack(Material.FERMENTED_SPIDER_EYE), new ItemStack(Material.SPIDER_EYE),
                null, new ItemStack(Material.CHAIN), null
        });
    }

    private void registerNautilusShellCharmRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("nautilus_shell_charm");
        NamespacedKey key = new NamespacedKey(plugin, "nautilus_shell_charm");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" K ", "KNK", " S ");
        recipe.setIngredient('K', Material.KELP);
        recipe.setIngredient('N', Material.NAUTILUS_SHELL);
        recipe.setIngredient('S', Material.STRING);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("nautilus_shell_charm", new ItemStack[] {
                null, new ItemStack(Material.KELP), null,
                new ItemStack(Material.KELP), new ItemStack(Material.NAUTILUS_SHELL), new ItemStack(Material.KELP),
                null, new ItemStack(Material.STRING), null
        });
    }

    private void registerPhantomMembraneGliderRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("phantom_membrane_glider");
        NamespacedKey key = new NamespacedKey(plugin, "phantom_membrane_glider");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FPF", "PPP", "F F");
        recipe.setIngredient('F', Material.FEATHER);
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("phantom_membrane_glider", new ItemStack[] {
                new ItemStack(Material.FEATHER), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.FEATHER),
                new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.PHANTOM_MEMBRANE),
                new ItemStack(Material.FEATHER), null, new ItemStack(Material.FEATHER)
        });
    }

    private void registerFireResistCharmRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("fire_resist_charm");
        NamespacedKey key = new NamespacedKey(plugin, "fire_resist_charm");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("FCF", "CMC", "TST");
        recipe.setIngredient('F', Material.FIRE_CHARGE);
        recipe.setIngredient('C', Material.BLAZE_POWDER);
        recipe.setIngredient('M', Material.MAGMA_CREAM);
        recipe.setIngredient('T', Material.TURTLE_SCUTE);
        recipe.setIngredient('S', Material.STRING);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("fire_resist_charm", new ItemStack[] {
                new ItemStack(Material.FIRE_CHARGE), new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.FIRE_CHARGE),
                new ItemStack(Material.BLAZE_POWDER), new ItemStack(Material.MAGMA_CREAM), new ItemStack(Material.BLAZE_POWDER),
                new ItemStack(Material.TURTLE_SCUTE), new ItemStack(Material.STRING), new ItemStack(Material.TURTLE_SCUTE)
        });
    }

    private void registerBreezeRodDashRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("breeze_rod_dash");
        NamespacedKey key = new NamespacedKey(plugin, "breeze_rod_dash");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("PBP", " B ", " P ");
        recipe.setIngredient('P', Material.PHANTOM_MEMBRANE);
        recipe.setIngredient('B', Material.BREEZE_ROD);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("breeze_rod_dash", new ItemStack[] {
                new ItemStack(Material.PHANTOM_MEMBRANE), new ItemStack(Material.BREEZE_ROD), new ItemStack(Material.PHANTOM_MEMBRANE),
                null, new ItemStack(Material.BREEZE_ROD), null,
                null, new ItemStack(Material.PHANTOM_MEMBRANE), null
        });
    }

    private void registerAmethystRevealRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("amethyst_reveal");
        NamespacedKey key = new NamespacedKey(plugin, "amethyst_reveal");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("AAA", "AEA", "ASA");
        recipe.setIngredient('A', Material.AMETHYST_SHARD);
        recipe.setIngredient('E', Material.ECHO_SHARD);
        recipe.setIngredient('S', Material.SPYGLASS);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("amethyst_reveal", new ItemStack[] {
                new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.AMETHYST_SHARD),
                new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.ECHO_SHARD), new ItemStack(Material.AMETHYST_SHARD),
                new ItemStack(Material.AMETHYST_SHARD), new ItemStack(Material.SPYGLASS), new ItemStack(Material.AMETHYST_SHARD)
        });
    }

    private void registerPrismarineShardSonarRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("prismarine_shard_sonar");
        NamespacedKey key = new NamespacedKey(plugin, "prismarine_shard_sonar");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("PSP", "SHS", "PSP");
        recipe.setIngredient('P', Material.PRISMARINE_SHARD);
        recipe.setIngredient('S', Material.PRISMARINE_CRYSTALS);
        recipe.setIngredient('H', Material.HEART_OF_THE_SEA);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("prismarine_shard_sonar", new ItemStack[] {
                new ItemStack(Material.PRISMARINE_SHARD), new ItemStack(Material.PRISMARINE_CRYSTALS), new ItemStack(Material.PRISMARINE_SHARD),
                new ItemStack(Material.PRISMARINE_CRYSTALS), new ItemStack(Material.HEART_OF_THE_SEA), new ItemStack(Material.PRISMARINE_CRYSTALS),
                new ItemStack(Material.PRISMARINE_SHARD), new ItemStack(Material.PRISMARINE_CRYSTALS), new ItemStack(Material.PRISMARINE_SHARD)
        });
    }

    private void registerHoneyRegenerationPotionRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("honey_regeneration_potion");
        NamespacedKey key = new NamespacedKey(plugin, "honey_regeneration_potion");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape(" G ", "GHG", " B ");
        recipe.setIngredient('G', Material.GLOW_BERRIES);
        recipe.setIngredient('H', Material.HONEY_BOTTLE);
        recipe.setIngredient('B', Material.GLASS_BOTTLE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("honey_regeneration_potion", new ItemStack[] {
                null, new ItemStack(Material.GLOW_BERRIES), null,
                new ItemStack(Material.GLOW_BERRIES), new ItemStack(Material.HONEY_BOTTLE), new ItemStack(Material.GLOW_BERRIES),
                null, new ItemStack(Material.GLASS_BOTTLE), null
        });
    }

    private void registerTrialKeyRingRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("trial_key_ring");
        NamespacedKey key = new NamespacedKey(plugin, "trial_key_ring");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("ITI", "TRT", "ITI");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('T', Material.TRIAL_KEY);
        recipe.setIngredient('R', Material.IRON_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("trial_key_ring", new ItemStack[] {
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.TRIAL_KEY), new ItemStack(Material.IRON_INGOT),
                new ItemStack(Material.TRIAL_KEY), new ItemStack(Material.IRON_BLOCK), new ItemStack(Material.TRIAL_KEY),
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.TRIAL_KEY), new ItemStack(Material.IRON_INGOT)
        });
    }

    private void registerWitherBoneMaceRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("wither_bone_mace");
        NamespacedKey key = new NamespacedKey(plugin, "wither_bone_mace");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WSW", "BMB", " B ");
        recipe.setIngredient('W', Material.WITHER_SKELETON_SKULL);
        recipe.setIngredient('S', Material.NETHER_STAR);
        recipe.setIngredient('B', Material.BONE_BLOCK);
        recipe.setIngredient('M', Material.MACE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("wither_bone_mace", new ItemStack[] {
                new ItemStack(Material.WITHER_SKELETON_SKULL), new ItemStack(Material.NETHER_STAR), new ItemStack(Material.WITHER_SKELETON_SKULL),
                new ItemStack(Material.BONE_BLOCK), new ItemStack(Material.MACE), new ItemStack(Material.BONE_BLOCK),
                null, new ItemStack(Material.BONE_BLOCK), null
        });
    }

    private void registerLightningConductorTridentRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("lightning_conductor_trident");
        NamespacedKey key = new NamespacedKey(plugin, "lightning_conductor_trident");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("CLC", " T ", " R ");
        recipe.setIngredient('C', Material.COPPER_BLOCK);
        recipe.setIngredient('L', Material.LIGHTNING_ROD);
        recipe.setIngredient('T', Material.TRIDENT);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("lightning_conductor_trident", new ItemStack[] {
                new ItemStack(Material.COPPER_BLOCK), new ItemStack(Material.LIGHTNING_ROD), new ItemStack(Material.COPPER_BLOCK),
                null, new ItemStack(Material.TRIDENT), null,
                null, new ItemStack(Material.REDSTONE_BLOCK), null
        });
    }

    private void registerPortableCraftingTableRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("portable_crafting_table");
        NamespacedKey key = new NamespacedKey(plugin, "portable_crafting_table");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("LLL", "LCL", "LLL");
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('C', Material.CRAFTING_TABLE);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("portable_crafting_table", new ItemStack[] {
                new ItemStack(Material.LEATHER), new ItemStack(Material.LEATHER), new ItemStack(Material.LEATHER),
                new ItemStack(Material.LEATHER), new ItemStack(Material.CRAFTING_TABLE), new ItemStack(Material.LEATHER),
                new ItemStack(Material.LEATHER), new ItemStack(Material.LEATHER), new ItemStack(Material.LEATHER)
        });
    }

    private void registerSleepingBagRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("sleeping_bag");
        NamespacedKey key = new NamespacedKey(plugin, "sleeping_bag");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WWW", "LBL", "WWW");
        recipe.setIngredient('W', Material.WHITE_WOOL);
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('B', Material.RED_BED);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("sleeping_bag", new ItemStack[] {
                new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.WHITE_WOOL),
                new ItemStack(Material.LEATHER), new ItemStack(Material.RED_BED), new ItemStack(Material.LEATHER),
                new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.WHITE_WOOL)
        });
    }

    private void registerAdvancedFurnaceRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("advanced_furnace");
        NamespacedKey key = new NamespacedKey(plugin, "advanced_furnace");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("IRI", "IFI", "IDI");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);
        recipe.setIngredient('F', Material.FURNACE);
        recipe.setIngredient('D', Material.DIAMOND);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("advanced_furnace", new ItemStack[] {
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.IRON_INGOT),
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.FURNACE), new ItemStack(Material.IRON_INGOT),
                new ItemStack(Material.IRON_INGOT), new ItemStack(Material.DIAMOND), new ItemStack(Material.IRON_INGOT)
        });
    }

    private void registerSuperFurnaceRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("super_furnace");
        NamespacedKey key = new NamespacedKey(plugin, "super_furnace");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("NEN", "NAN", "NRN");
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('E', Material.EMERALD_BLOCK);
        recipe.setIngredient('A', Material.FURNACE);
        recipe.setIngredient('R', Material.REDSTONE_BLOCK);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("super_furnace", new ItemStack[] {
                new ItemStack(Material.NETHERITE_INGOT), new ItemStack(Material.EMERALD_BLOCK), new ItemStack(Material.NETHERITE_INGOT),
                new ItemStack(Material.NETHERITE_INGOT), new ItemStack(Material.FURNACE), new ItemStack(Material.NETHERITE_INGOT),
                new ItemStack(Material.NETHERITE_INGOT), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.NETHERITE_INGOT)
        });
    }

    private void registerUnbreakableBookRecipe() {
        ItemStack item = plugin.getItemManager().getCustomItem("unbreakable_book");
        NamespacedKey key = new NamespacedKey(plugin, "unbreakable_book");

        ShapedRecipe recipe = new ShapedRecipe(key, item);
        recipe.shape("WWW", "WAW", "WSW");
        recipe.setIngredient('W', Material.ECHO_SHARD);
        recipe.setIngredient('A', Material.BOOK);
        recipe.setIngredient('S', Material.NETHER_STAR);

        Bukkit.addRecipe(recipe);

        recipeIngredients.put("unbreakable_book", new ItemStack[] {
                new ItemStack(Material.ECHO_SHARD), new ItemStack(Material.ECHO_SHARD), new ItemStack(Material.ECHO_SHARD),
                new ItemStack(Material.ECHO_SHARD), new ItemStack(Material.BOOK), new ItemStack(Material.ECHO_SHARD),
                new ItemStack(Material.ECHO_SHARD), new ItemStack(Material.NETHER_STAR), new ItemStack(Material.ECHO_SHARD)
        });
    }
}