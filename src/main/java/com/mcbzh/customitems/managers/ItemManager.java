package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class ItemManager {

    private final CustomItemsPlugin plugin;
    private final Map<String, ItemStack> customItems;
    private final Map<String, ItemCategory> itemCategories;
    private final NamespacedKey customItemKey;
    private final NamespacedKey backpackIdKey;

    public enum ItemCategory {
        TOOLS("Tools & Weapons"),
        ARMOR("Armor & Wearables"),
        UTILITY("Utility Items"),
        FOOD("Food & Potions"),
        TALISMANS("Talismans & Charms"),
        BOOKS ("Enchanting Books");
        private final String displayName;

        ItemCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public ItemManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.customItems = new HashMap<>();
        this.itemCategories = new HashMap<>();
        this.customItemKey = new NamespacedKey(plugin, "custom_item");
        this.backpackIdKey = new NamespacedKey(plugin, "backpack_id");
        registerCustomItems();
        registerCategories();
    }

    /**
     * Register all item categories
     * This must be called AFTER registerCustomItems()
     */
    private void registerCategories() {
        // TOOLS & WEAPONS
        itemCategories.put("auto_smelt_pickaxe", ItemCategory.TOOLS);
        itemCategories.put("tree_cutter_axe", ItemCategory.TOOLS);
        itemCategories.put("vein_miner_pickaxe", ItemCategory.TOOLS);
        itemCategories.put("auto_replant_hoe", ItemCategory.TOOLS);
        itemCategories.put("wither_bone_mace", ItemCategory.TOOLS);
        itemCategories.put("lightning_conductor_trident", ItemCategory.TOOLS);
        itemCategories.put("spawner_pickaxe", ItemCategory.TOOLS);
        itemCategories.put("harvester_scythe", ItemCategory.TOOLS);
        itemCategories.put("mining_gauntlets", ItemCategory.TOOLS);
        itemCategories.put("neptunes_rod", ItemCategory.TOOLS);
        itemCategories.put("grappling_hook", ItemCategory.TOOLS);
        itemCategories.put("crimson_grappling_hook", ItemCategory.TOOLS);
        itemCategories.put("firework_crossbow",ItemCategory.TOOLS);
        // ARMOR & WEARABLES
        itemCategories.put("night_vision_goggles", ItemCategory.ARMOR);
        itemCategories.put("speed_boots", ItemCategory.ARMOR);

        // UTILITY ITEMS
        itemCategories.put("portable_backpack", ItemCategory.UTILITY);
        itemCategories.put("ender_backpack", ItemCategory.UTILITY);
        itemCategories.put("magnet_ring", ItemCategory.UTILITY);
        itemCategories.put("teleport_pearl", ItemCategory.UTILITY);
        itemCategories.put("repair_kit", ItemCategory.UTILITY);
        itemCategories.put("experience_orb", ItemCategory.UTILITY);
        itemCategories.put("spawn_compass", ItemCategory.UTILITY);
        itemCategories.put("eternal_torch", ItemCategory.UTILITY);
        itemCategories.put("unbreakable_book", ItemCategory.BOOKS);
        itemCategories.put("portable_crafting_table", ItemCategory.UTILITY);
        itemCategories.put("sleeping_bag", ItemCategory.UTILITY);
        itemCategories.put("advanced_furnace", ItemCategory.UTILITY);
        itemCategories.put("super_furnace", ItemCategory.UTILITY);
        itemCategories.put("trial_key_ring", ItemCategory.UTILITY);
        itemCategories.put("bee_saddle", ItemCategory.UTILITY);
        itemCategories.put("guardian_golem_core", ItemCategory.UTILITY);
        itemCategories.put("villager_mover", ItemCategory.UTILITY);
        itemCategories.put("ender_pouch", ItemCategory.UTILITY);
        itemCategories.put("ranchers_lasso", ItemCategory.UTILITY);
        itemCategories.put("biome_compass", ItemCategory.UTILITY);
        itemCategories.put("wind_sail", ItemCategory.UTILITY);
        itemCategories.put("medic_kit", ItemCategory.UTILITY);
        itemCategories.put("bards_lute", ItemCategory.UTILITY);
        itemCategories.put("swap_orb", ItemCategory.UTILITY);
        itemCategories.put("disguise_mask", ItemCategory.UTILITY);
        itemCategories.put("chorus_fruit_staff", ItemCategory.UTILITY);
        itemCategories.put("reality_anchor", ItemCategory.UTILITY);
        itemCategories.put("web_slinger_gloves", ItemCategory.UTILITY);
        itemCategories.put("anchor_chain", ItemCategory.UTILITY);
        itemCategories.put("sniffer_egg_tracker", ItemCategory.UTILITY);
        itemCategories.put("socket_scroll", ItemCategory.UTILITY);
        itemCategories.put("gemming_table", ItemCategory.UTILITY);

        // FOOD & POTIONS
        itemCategories.put("saturation_bread", ItemCategory.FOOD);
        itemCategories.put("honey_regeneration_potion", ItemCategory.FOOD);
        itemCategories.put("gamblers_coin", ItemCategory.FOOD); // Random effects like a potion

        // TALISMANS & CHARMS
        itemCategories.put("rabbits_foot_talisman", ItemCategory.TALISMANS);
        itemCategories.put("spider_eye_pendant", ItemCategory.TALISMANS);
        itemCategories.put("nautilus_shell_charm", ItemCategory.TALISMANS);
        itemCategories.put("phantom_membrane_glider", ItemCategory.TALISMANS);
        itemCategories.put("fire_resist_charm", ItemCategory.TALISMANS);
        itemCategories.put("breeze_rod_dash", ItemCategory.TALISMANS);
        itemCategories.put("amethyst_reveal", ItemCategory.TALISMANS);
        itemCategories.put("prismarine_shard_sonar", ItemCategory.TALISMANS);
        itemCategories.put("lumber_charm", ItemCategory.TALISMANS);
        itemCategories.put("fortune_charm", ItemCategory.TALISMANS);
        itemCategories.put("villager_charm", ItemCategory.TALISMANS);

        itemCategories.put("frost_aspect_book", ItemCategory.BOOKS);
        itemCategories.put("berserker_book", ItemCategory.BOOKS);
        itemCategories.put("featherweight_book", ItemCategory.BOOKS);
        itemCategories.put("execute_book", ItemCategory.BOOKS);
        itemCategories.put("critical_strike_book", ItemCategory.BOOKS);
        itemCategories.put("poison_aspect_book", ItemCategory.BOOKS);
        itemCategories.put("wither_touch_book", ItemCategory.BOOKS);
        itemCategories.put("lifesteal_book", ItemCategory.BOOKS);
        itemCategories.put("armor_shred_book", ItemCategory.BOOKS);
        itemCategories.put("bleeding_edge_book", ItemCategory.BOOKS);
        itemCategories.put("regeneration_book", ItemCategory.BOOKS);
        itemCategories.put("stone_skin_book", ItemCategory.BOOKS);
        itemCategories.put("evasion_book", ItemCategory.BOOKS);
        itemCategories.put("last_stand_book", ItemCategory.BOOKS);
        itemCategories.put("counter_strike_book", ItemCategory.BOOKS);
        itemCategories.put("advanced_looting_book", ItemCategory.BOOKS);
        itemCategories.put("advanced_efficiency_book", ItemCategory.BOOKS);
        itemCategories.put("advanced_sharpness_book", ItemCategory.BOOKS);
    }

    /**
     * Get the category of an item
     * @param itemId The custom item ID
     * @return ItemCategory or null if not categorized
     */
    public ItemCategory getItemCategory(String itemId) {
        return itemCategories.get(itemId);
    }

    /**
     * Get all items in a specific category
     * @param category The category to filter by
     * @return Set of item IDs in that category
     */
    public Set<String> getItemsByCategory(ItemCategory category) {
        Set<String> items = new HashSet<>();
        for (Map.Entry<String, ItemCategory> entry : itemCategories.entrySet()) {
            if (entry.getValue() == category) {
                items.add(entry.getKey());
            }
        }
        return items;
    }

    /**
     * Check if an item belongs to a category
     * @param itemId The custom item ID
     * @param category The category to check
     * @return true if item is in that category
     */
    public boolean isInCategory(String itemId, ItemCategory category) {
        return itemCategories.get(itemId) == category;
    }

    private void registerCustomItems() {
        // Original items
        customItems.put("auto_smelt_pickaxe", createAutoSmeltPickaxe());
        customItems.put("tree_cutter_axe", createTreeCutterAxe());
        customItems.put("vein_miner_pickaxe", createVeinMinerPickaxe());

        // New QoL items
        customItems.put("portable_backpack", createPortableBackpack());
        customItems.put("ender_backpack", createEnderBackpack());
        customItems.put("magnet_ring", createMagnetRing());
        customItems.put("teleport_pearl", createTeleportPearl());
        customItems.put("night_vision_goggles", createNightVisionGoggles());
        customItems.put("speed_boots", createSpeedBoots());
        customItems.put("grappling_hook", createGrapplingHook());
        customItems.put("auto_replant_hoe", createAutoReplantHoe());

        // Food items
        customItems.put("saturation_bread", createSaturationBread());

        // Utility items
        customItems.put("repair_kit", createRepairKit());
        customItems.put("experience_orb", createExperienceOrb());
        customItems.put("spawn_compass", createSpawnCompass());
        customItems.put("eternal_torch", createEternalTorch());
        customItems.put("unbreakable_book", createUnbreakableBook());
        customItems.put("portable_crafting_table", createPortableCraftingTable());
        customItems.put("sleeping_bag", createSleepingBag());
        customItems.put("advanced_furnace", createAdvancedFurnace());
        customItems.put("super_furnace", createSuperFurnace());
        customItems.put("honey_regeneration_potion", createHoneyRegenerationPotion());
        customItems.put("trial_key_ring", createTrialKeyRing());
        customItems.put("wither_bone_mace", createWitherBoneMace());
        customItems.put("lightning_conductor_trident", createLightningConductorTrident());
        customItems.put("bee_saddle", createBeeSaddle());
        customItems.put("guardian_golem_core", createGuardianGolemCore());
        customItems.put("villager_mover", createVillagerMover());
        customItems.put("spawner_pickaxe", createSpawnerPickaxe());
        customItems.put("socket_scroll", createSocketScroll());
        customItems.put("gemming_table", createGemmingTable());

        customItems.put("web_slinger_gloves", createWebSlingerGloves());
        customItems.put("anchor_chain", createAnchorChain());
        customItems.put("sniffer_egg_tracker", createSnifferEggTracker());

        // Tier 1 Talismans (Hotbar)
        customItems.put("rabbits_foot_talisman", createRabbitsFootTalisman());
        customItems.put("spider_eye_pendant", createSpiderEyePendant());
        customItems.put("nautilus_shell_charm", createNautilusShellCharm());

        // Tier 2 Talismans (Offhand)
        customItems.put("phantom_membrane_glider", createPhantomMembraneGlider());
        customItems.put("fire_resist_charm", createFireResistCharm());

        // Tier 3 Talismans (Active Use)
        customItems.put("breeze_rod_dash", createBreezeRodDash());
        customItems.put("amethyst_reveal", createAmethystReveal());
        customItems.put("prismarine_shard_sonar", createPrismarineShardSonar());

        customItems.put("firework_crossbow", createFireworkCrossbow());
        customItems.put("ender_pouch", createEnderPouch());
        customItems.put("harvester_scythe", createHarvesterScythe());
        customItems.put("ranchers_lasso", createRanchersLasso());
        customItems.put("mining_gauntlets", createMiningGauntlets());
        customItems.put("lumber_charm", createLumberCharm());
        customItems.put("fortune_charm", createFortuneCharm());
        customItems.put("biome_compass", createBiomeCompass());
        customItems.put("neptunes_rod", createNeptunesRod());
        customItems.put("wind_sail", createWindSail());
        customItems.put("medic_kit", createMedicKit());
        customItems.put("bards_lute", createBardsLute());
        customItems.put("swap_orb", createSwapOrb());
        customItems.put("gamblers_coin", createGamblersCoin());
        customItems.put("disguise_mask", createDisguiseMask());
        customItems.put("crimson_grappling_hook", createCrimsonGrapplingHook());
        customItems.put("chorus_fruit_staff", createChorusFruitStaff());
        customItems.put("reality_anchor", createRealityAnchor());
        customItems.put("villager_charm", createVillagerCharm());

        // ENCHANTING BOOKS
        customItems.put("frost_aspect_book", createFrostAspectBook());
        customItems.put("berserker_book", createBerserkerBook());
        customItems.put("featherweight_book", createFeatherweightBook());
        customItems.put("execute_book", createExecuteBook());
        customItems.put("critical_strike_book", createCriticalStrikeBook());
        customItems.put("poison_aspect_book", createPoisonAspectBook());
        customItems.put("wither_touch_book", createWitherTouchBook());

        customItems.put("lifesteal_book", createLifestealBook());
        customItems.put("armor_shred_book", createArmorShredBook());
        customItems.put("bleeding_edge_book", createBleedingEdgeBook());
        customItems.put("regeneration_book", createRegenerationBook());
        customItems.put("stone_skin_book", createStoneSkinBook());
        customItems.put("evasion_book", createEvasionBook());
        customItems.put("last_stand_book", createLastStandBook());
        customItems.put("counter_strike_book", createCounterStrikeBook());

        customItems.put("advanced_looting_book", createAdvancedLootingBook());
        customItems.put("advanced_efficiency_book", createAdvancedEfficiencyBook());
        customItems.put("advanced_sharpness_book", createAdvancedSharpnessBook());
    }

    public ItemStack getGemItem(String gemName) {
        // Delegate to GemManager
        return plugin.getGemManager() != null ? plugin.getGemManager().getGem(gemName) : null;
    }
    private ItemStack createGemmingTable() {
        ItemStack item = new ItemStack(Material.SMITHING_TABLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lGemming Table");
        meta.setLore(Arrays.asList(
                "§7A mystical crafting station",
                "§7for socketing and gemming items",
                "",
                "§6How to use:",
                "§7• Right-click to place",
                "§7• Right-click placed table to open GUI",
                "",
                "§dFeatures:",
                "§7• Add 1-3 sockets (requires Socket Scroll)",
                "§7• Insert gems into sockets",
                "§7• Remove gems from items",
                "",
                "§5§oInfuse your gear with power!",
                "§8§o(Crafted at regular crafting table)"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "gemming_table");

        item.setItemMeta(meta);
        return item;
    }
    private ItemStack createSocketScroll() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lSocket Scroll");
        meta.setLore(Arrays.asList(
                "§7A mystical scroll containing",
                "§7the secrets of item socketing",
                "",
                "§7Use at a §5Gemming Table §7to add",
                "§61 socket §7to an item", // Changed from "1-3 sockets"
                "",
                "§6§lOne-time use",
                "§e§oVery rare and valuable!"
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "socket_scroll");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAdvancedLootingBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§l§kI§r §e§lAdvanced Looting §6§l§kI");
        meta.setLore(Arrays.asList(
                "§7Ultimate treasure hunter enchantment",
                "",
                "§d§lEffect:",
                "§7• Mobs drop 2-4 extra items",
                "§7• §e5% chance §7for mob head drop",
                "§7• §a+50% §7rare drop chance",
                "§7• Stacks with regular Looting",
                "",
                "§6§lApplication:",
                "§7Apply to swords in an anvil",
                "",
                "§c§lLEGENDARY ENCHANTMENT",
                "§e§o\"Fortune favors the bold...\""
        ));

        meta.addEnchant(Enchantment.LOOTING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "advanced_looting_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWindSpear() {
        ItemStack item = new ItemStack(Material.TRIDENT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lWind Spear");
        meta.setLore(Arrays.asList(
                "§7Harness the power of wind",
                "",
                "§7Right-click to dash forward",
                "§7Works anywhere - no water needed!",
                "§7§oDoes not throw the trident",
                "",
                "§7Cooldown: §e5 seconds",
                "",
                "§f§oRide the wind!"
        ));

        meta.addEnchant(Enchantment.RIPTIDE, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "wind_spear");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAdvancedEfficiencyBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§l§kI§r §3§lAdvanced Efficiency §b§l§kI");
        meta.setLore(Arrays.asList(
                "§7Break blocks at lightning speed",
                "",
                "§d§lEffect:",
                "§7• Mine §e75% faster",
                "§7• Instant-break soft blocks",
                "§7• §a10% chance §7to not consume durability",
                "§7• Works with all tools",
                "",
                "§6§lApplication:",
                "§7Apply to pickaxes/axes/shovels in anvil",
                "",
                "§c§lLEGENDARY ENCHANTMENT",
                "§3§o\"Speed is power...\""
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "advanced_efficiency_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAdvancedSharpnessBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§l§kI§r §4§lAdvanced Sharpness §c§l§kI");
        meta.setLore(Arrays.asList(
                "§7Devastating damage enhancement",
                "",
                "§d§lEffect:",
                "§7• §c+8 damage §7(4 hearts)",
                "§7• §e10% chance §7for double damage",
                "§7• Ignores §a25% §7of enemy armor",
                "§7• Stacks with regular Sharpness",
                "",
                "§6§lApplication:",
                "§7Apply to swords/axes in an anvil",
                "",
                "§c§lLEGENDARY ENCHANTMENT",
                "§4§o\"The ultimate edge...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "advanced_sharpness_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWebSlingerGloves() {
        ItemStack item = new ItemStack(Material.SPIDER_EYE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lWeb Slinger Gloves");
        meta.setLore(Arrays.asList(
                "§7Shoot webs like a spider!",
                "",
                "§7Right-click to shoot web:",
                "§7• Pull yourself TO blocks",
                "§7• Pull PLAYERS to you",
                "§7• Range: §e20 blocks",
                "§7• Trapped players: §cSlowness IV (2s)",
                "",
                "§7Cooldown: §e8 seconds",
                "",
                "§6§lPVP: §7Control & Combo Starter",
                "§f§oWith great power..."
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "web_slinger_gloves");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAnchorChain() {
        ItemStack item = new ItemStack(Material.CHAIN);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§lAnchor Chain");
        meta.setLore(Arrays.asList(
                "§7Lock enemies in place!",
                "",
                "§7Right-click to throw chain:",
                "§7• Anchors target player",
                "§7• Can't use movement abilities",
                "§7• Can't be pushed/pulled",
                "§7• Duration: §e4 seconds",
                "§7• Range: §e20 blocks",
                "",
                "§7Cooldown: §e15 seconds",
                "",
                "§6§lPVP: §7Anti-Mobility",
                "§8§oNo escape..."
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "anchor_chain");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSnifferEggTracker() {
        ItemStack item = new ItemStack(Material.SNIFFER_EGG);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§d§lSniffer Egg Tracker");
        meta.setLore(Arrays.asList(
                "§7Detects rare structures!",
                "",
                "§7Right-click to scan:",
                "§7• Ancient Cities",
                "§7• Strongholds",
                "§7• Woodland Mansions",
                "",
                "§7Range: §e500 blocks",
                "§7Shows direction & distance",
                "",
                "§7Cooldown: §e5 minutes",
                "",
                "§d§oArchaeological assistant!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "sniffer_egg_tracker");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFireworkCrossbow() {
        ItemStack item = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lFirework Crossbow");
        meta.setLore(Arrays.asList(
                "§7Shoots explosive fireworks",
                "§7that deal area damage",
                "",
                "§7• Explosion radius: §e4 blocks",
                "§7• Max damage: §c8 hearts",
                "§7• Launches enemies into the air",
                "§7• Cooldown: §e10 seconds",
                "",
                "§cÂ§oExplosive celebrations!"
        ));

        meta.addEnchant(Enchantment.QUICK_CHARGE, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "firework_crossbow");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEnderPouch() {
        ItemStack item = new ItemStack(Material.LEATHER);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lEnder Pouch");
        meta.setLore(Arrays.asList(
                "§7Right-click to access team's",
                "§7shared ender inventory",
                "§7All team members can access",
                "§7the same items",
                "",
                "§5§oShared dimensional storage!"
        ));

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "ender_pouch");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createLifestealBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§l§kI§r §4§lLifesteal §c§l§kI");
        meta.setLore(Arrays.asList(
                "§7Drain life from your enemies",
                "",
                "§d§lEffect:",
                "§7• Heal 25% of damage dealt",
                "§7• Works on players and mobs",
                "§7• Blood particle effects",
                "",
                "§6§lApplication:",
                "§7Apply to swords/axes in an anvil",
                "",
                "§4§o\"Feast on their suffering...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "lifesteal_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createArmorShredBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§l§kI§r §e§lArmor Shred §6§l§kI");
        meta.setLore(Arrays.asList(
                "§7Break through enemy defenses",
                "",
                "§d§lEffect:",
                "§7• Reduces target armor by 25%",
                "§7• Duration: 8 seconds",
                "§7• Stacks up to 3 times (75% max)",
                "",
                "§6§lApplication:",
                "§7Apply to axes in an anvil",
                "",
                "§e§o\"Shatter their protection...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "armor_shred_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBleedingEdgeBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§4§l§kI§r §c§lBleeding Edge §4§l§kI");
        meta.setLore(Arrays.asList(
                "§7Make your enemies bleed",
                "",
                "§d§lEffect:",
                "§7• Applies bleed: 0.5 damage/sec (6s)",
                "§7• Bypasses armor",
                "§7• Blood particle trail",
                "§7• Stacks with multiple hits",
                "",
                "§6§lApplication:",
                "§7Apply to swords in an anvil",
                "",
                "§c§o\"Let them bleed out...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "bleeding_edge_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createRegenerationBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§a§l§kI§r §2§lRegeneration §a§l§kI");
        meta.setLore(Arrays.asList(
                "§7Constant healing in combat",
                "",
                "§d§lEffect:",
                "§7• Regeneration I (constant)",
                "§7• Heals 1 heart every 5 seconds",
                "§7• Pauses 3s after taking damage",
                "",
                "§6§lApplication:",
                "§7Apply to chestplate in an anvil",
                "",
                "§2§o\"Nature's embrace...\""
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "regeneration_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createStoneSkinBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§7§l§kI§r §8§lStone Skin §7§l§kI");
        meta.setLore(Arrays.asList(
                "§7Trade mobility for defense",
                "",
                "§d§lEffect:",
                "§7• Reduces all damage by 15%",
                "§7• -5% movement speed",
                "§7• Tank armor enchantment",
                "",
                "§6§lApplication:",
                "§7Apply to chestplate in an anvil",
                "",
                "§8§o\"Become the mountain...\""
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "stone_skin_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEvasionBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§l§kI§r §7§lEvasion §f§l§kI");
        meta.setLore(Arrays.asList(
                "§7Dodge incoming attacks",
                "",
                "§d§lEffect:",
                "§7• 12% chance to dodge attacks",
                "§7• Completely negates damage",
                "§7• Cloud particle effect on dodge",
                "",
                "§6§lApplication:",
                "§7Apply to leggings in an anvil",
                "",
                "§7§o\"Like the wind...\""
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "evasion_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createLastStandBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§l§kI§r §e§lLast Stand §6§l§kI");
        meta.setLore(Arrays.asList(
                "§7Rise from near-death",
                "",
                "§d§lEffect:",
                "§7• Triggers at 3 hearts remaining",
                "§7• Grants 3 absorption hearts",
                "§7• Resistance II (6 seconds)",
                "§7• Cooldown: 90 seconds",
                "",
                "§6§lApplication:",
                "§7Apply to chestplate in an anvil",
                "",
                "§c§lWARNING: §7Powerful clutch enchant!",
                "§e§o\"Death... not yet...\""
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "last_stand_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createCounterStrikeBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§l§kI§r §6§lCounter Strike §e§l§kI");
        meta.setLore(Arrays.asList(
                "§7Punish aggressive enemies",
                "",
                "§d§lEffect:",
                "§7• When hit, gain Strength I (3s)",
                "§7• 30% chance to trigger",
                "§7• Encourages aggressive trading",
                "",
                "§6§lApplication:",
                "§7Apply to chestplate in an anvil",
                "",
                "§6§o\"Strike back harder...\""
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "counter_strike_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createHarvesterScythe() {
        ItemStack item = new ItemStack(Material.DIAMOND_HOE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lHarvester Scythe");
        meta.setLore(Arrays.asList(
                "§7Right-click to harvest 3x3 area",
                "§7Auto-replants what you have",
                "§7in your inventory",
                "",
                "§6§oEfficient farming at its finest!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "harvester_scythe");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFrostAspectBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§l§kI§r §f§lFrost Aspect §b§l§kI");
        meta.setLore(Arrays.asList(
                "§7Freeze enemies on hit",
                "",
                "§d§lEffect:",
                "§7• Applies Slowness II (3s)",
                "§7• 30% chance to freeze solid (1s)",
                "§7• Creates ice particles",
                "",
                "§6§lApplication:",
                "§7Apply to swords in an anvil",
                "",
                "§f§o\"Winter's embrace...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "frost_aspect_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBerserkerBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§l§kI§r §4§lBerserker §c§l§kI");
        meta.setLore(Arrays.asList(
                "§7Grow stronger as health drops",
                "",
                "§d§lEffect:",
                "§7• Below 50% HP: Strength I",
                "§7• Below 25% HP: Strength II",
                "§7• Below 10% HP: Strength III + Speed II",
                "",
                "§6§lApplication:",
                "§7Apply to swords/axes in an anvil",
                "",
                "§4§o\"Rage fuels power...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "berserker_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFeatherweightBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§l§kI§r §7§lFeatherweight §f§l§kI");
        meta.setLore(Arrays.asList(
                "§7Light as a feather",
                "",
                "§d§lEffect:",
                "§7• No fall damage",
                "§7• Jump Boost II",
                "§7• Step Assist (auto climb 1 block)",
                "",
                "§6§lApplication:",
                "§7Apply to boots in an anvil",
                "",
                "§7§o\"Defy gravity...\""
        ));

        meta.addEnchant(Enchantment.FEATHER_FALLING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "featherweight_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createExecuteBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§4§l§kI§r §c§lExecute §4§l§kI");
        meta.setLore(Arrays.asList(
                "§7Instant kill low-health enemies",
                "",
                "§d§lEffect:",
                "§7• Instantly kill enemies below 20% HP",
                "§7• 15% chance to trigger",
                "§7• Dramatic execution effect",
                "",
                "§6§lApplication:",
                "§7Apply to swords/axes in an anvil",
                "",
                "§c§lWARNING: §7Very powerful!",
                "§4§o\"No mercy...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "execute_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createCriticalStrikeBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§l§kI§r §6§lCritical Strike §e§l§kI");
        meta.setLore(Arrays.asList(
                "§7Chance for massive damage",
                "",
                "§d§lEffect:",
                "§7• 20% chance for 2.5x damage",
                "§7• Visual crit effect",
                "§7• Knockback on crit",
                "",
                "§6§lApplication:",
                "§7Apply to swords/axes in an anvil",
                "",
                "§6§o\"Strike true...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "critical_strike_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPoisonAspectBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§2§l§kI§r §a§lPoison Aspect §2§l§kI");
        meta.setLore(Arrays.asList(
                "§7Inflict deadly poison",
                "",
                "§d§lEffect:",
                "§7• Poison III (10 seconds)",
                "§7• Nausea (5 seconds)",
                "§7• Green particle effects",
                "",
                "§6§lApplication:",
                "§7Apply to swords in an anvil",
                "",
                "§a§o\"Toxic touch...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "poison_aspect_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWitherTouchBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§l§kI§r §7§lWither Touch §8§l§kI");
        meta.setLore(Arrays.asList(
                "§7Decay enemies with dark magic",
                "",
                "§d§lEffect:",
                "§7• Wither II (8 seconds)",
                "§7• Weakness (5 seconds)",
                "§7• Dark particles",
                "",
                "§6§lApplication:",
                "§7Apply to swords in an anvil",
                "",
                "§8§o\"Embrace the void...\""
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "wither_touch_book");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createRanchersLasso() {
        ItemStack item = new ItemStack(Material.LEAD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lRancher's Lasso");
        meta.setLore(Arrays.asList(
                "§7Right-click animal to capture it",
                "§7Shift + Right-click to release",
                "§7One animal at a time",
                "",
                "§7Status: §aEmpty",
                "",
                "§e§oTransport animals safely!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "ranchers_lasso");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createMiningGauntlets() {
        ItemStack item = new ItemStack(Material.GOLDEN_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lMining Gauntlets");
        meta.setLore(Arrays.asList(
                "§7Hold in offhand for effects:",
                "§7• Haste II",
                "§7• +1 block reach distance",
                "",
                "§6§oMine faster and farther!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "mining_gauntlets");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createLumberCharm() {
        ItemStack item = new ItemStack(Material.OAK_SAPLING);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§2§lLumber Charm");
        meta.setLore(Arrays.asList(
                "§7Keep in hotbar for effect:",
                "§7• Trees drop 25% more saplings",
                "§7• Small chance for golden apple",
                "§7  from oak trees",
                "",
                "§aPassive Charm",
                "§2§oNature's blessing..."
        ));

        meta.addEnchant(Enchantment.FORTUNE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "lumber_charm");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFortuneCharm() {
        ItemStack item = new ItemStack(Material.DIAMOND);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lFortune Charm");
        meta.setLore(Arrays.asList(
                "§7Keep in hotbar for effect:",
                "§7• Ores have 15% chance for",
                "§7  double drops",
                "§7• Stacks with Fortune enchant",
                "",
                "§aPassive Charm",
                "§b§oLady luck smiles upon you..."
        ));

        meta.addEnchant(Enchantment.FORTUNE, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "fortune_charm");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBiomeCompass() {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§3§lBiome Compass");
        meta.setLore(Arrays.asList(
                "§7Points to nearest specific biome",
                "§7Right-click to cycle biomes",
                "",
                "§7Current: §eNone selected",
                "",
                "§3§oExplore the world!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "biome_compass");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createNeptunesRod() {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§3§lNeptune's Rod");
        meta.setLore(Arrays.asList(
                "§7• Fish 50% faster",
                "§7• 25% chance for double fish",
                "§7• Better treasure chance",
                "",
                "§3§oMaster of the seas!"
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 5, true);
        meta.addEnchant(Enchantment.LURE, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "neptunes_rod");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createVillagerCharm() {
        ItemStack item = new ItemStack(Material.EMERALD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§2§lVillager Charm");
        meta.setLore(Arrays.asList(
                "§7Keep in inventory for effect:",
                "§7• 25% discount on villager trades",
                "§7• Works with any villager",
                "§7• Stacks with other discounts",
                "",
                "§aPassive Charm",
                "§2§oA merchant's best friend..."
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "villager_charm");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWindSail() {
        ItemStack item = new ItemStack(Material.PHANTOM_MEMBRANE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lWind Sail");
        meta.setLore(Arrays.asList(
                "§7Elytra upgrade component",
                "§7Attach to Elytra in anvil",
                "",
                "§7Effect:",
                "§7• Slight upward lift while gliding",
                "§7• Makes elytra flight easier",
                "",
                "§f§oRide the winds!"
        ));

        meta.addEnchant(Enchantment.FEATHER_FALLING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "wind_sail");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createMedicKit() {
        ItemStack item = new ItemStack(Material.GOLDEN_APPLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lMedic Kit");
        meta.setLore(Arrays.asList(
                "§7Right-click teammate to heal",
                "§7them for 4 hearts",
                "",
                "§7Cooldown: §e30 seconds",
                "§7Uses: §e10/10",
                "",
                "§c§oSupport your team!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "medic_kit");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBardsLute() {
        ItemStack item = new ItemStack(Material.NOTE_BLOCK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lBard's Lute");
        meta.setLore(Arrays.asList(
                "§7Play music to buff nearby allies",
                "",
                "§7Effects:",
                "§7• Resistance I (15 seconds)",
                "§7• Regeneration II (5 seconds)",
                "§7• Range: 16 blocks",
                "",
                "§7Cooldown: §e60 seconds",
                "",
                "§e§oMusic soothes the soul!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "bards_lute");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSwapOrb() {
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§d§lSwap Orb");
        meta.setLore(Arrays.asList(
                "§7Throw at player to swap positions",
                "",
                "§7Cooldown: §e60 seconds",
                "§7Max range: §e32 blocks",
                "",
                "§d§oTactical repositioning!"
        ));

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "swap_orb");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createGamblersCoin() {
        ItemStack item = new ItemStack(Material.GOLD_INGOT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lGambler's Coin");
        meta.setLore(Arrays.asList(
                "§7Right-click for random buff OR debuff",
                "§750/50 chance",
                "",
                "§aGood Effects (30s):",
                "§7• Strength II",
                "§7• Speed II",
                "§7• Regeneration II",
                "",
                "§cBad Effects (15s):",
                "§7• Slowness",
                "§7• Weakness",
                "§7• Poison",
                "",
                "§6§oFeeling lucky?"
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "gamblers_coin");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createDisguiseMask() {
        ItemStack item = new ItemStack(Material.CARVED_PUMPKIN);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§lDisguise Mask");
        meta.setLore(Arrays.asList(
                "§7Shift + Right-click to disguise",
                "§7as a random mob",
                "",
                "§7Duration: §e60 seconds",
                "§7Cooldown: §e5 minutes",
                "§7Breaks if you attack",
                "",
                "§8§oHide in plain sight!"
        ));

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "disguise_mask");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createCrimsonGrapplingHook() {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lCrimson Grappling Hook");
        meta.setLore(Arrays.asList(
                "§7Upgraded grappling hook",
                "",
                "§7• Longer range (25 blocks)",
                "§7• Pulls you faster",
                "§7• Nether-infused power",
                "",
                "§c§oNether-tier upgrade!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "crimson_grappling_hook");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createChorusFruitStaff() {
        ItemStack item = new ItemStack(Material.END_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§l§kI§r §d§lChorus Fruit Staff §5§l§kI");
        meta.setLore(Arrays.asList(
                "§7Shoot teleporting projectiles",
                "§7Enemy hit = teleported randomly",
                "",
                "§7Cooldown: §e10 seconds",
                "§7Max range: §e32 blocks",
                "",
                "§d§lEnd-Tier Item",
                "§5§oChaos and confusion!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "chorus_fruit_staff");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createRealityAnchor() {
        ItemStack item = new ItemStack(Material.BEACON);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§l§kI§r §6§lReality Anchor §e§l§kI");
        meta.setLore(Arrays.asList(
                "§7Place to prevent teleportation",
                "§7in the area",
                "",
                "§7Blocks:",
                "§7• Ender pearls",
                "§7• Chorus fruit",
                "§7• Teleport abilities",
                "",
                "§7Duration: §e1 minute",
                "§7Cooldown: §e2 minutes",
                "§7Range: §e16 blocks",
                "",
                "§d§lEnd-Tier Item",
                "§6§oLock down reality!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "reality_anchor");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSculkStepBoots() {
        ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§lSculk Step Boots");
        meta.setLore(Arrays.asList(
                "§7Silent movement",
                "§7No footstep sounds",
                "§7Doesn't trigger sculk sensors",
                "",
                "§8§oMove like a shadow..."
        ));

        meta.addEnchant(Enchantment.FEATHER_FALLING, 4, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "sculk_step_boots");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createLilyPadSandals() {
        ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§2§lLily Pad Sandals");
        meta.setLore(Arrays.asList(
                "§7Walk on water",
                "§7like it's solid ground",
                "",
                "§2§oJesus boots!"
        ));

        meta.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "lily_pad_sandals");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSpawnerPickaxe() {
        ItemStack item = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lSpawner Pickaxe");
        meta.setLore(Arrays.asList(
                "§7Mine spawners and keep them!",
                "§7Preserves the mob type",
                "§7Works on any spawner",
                "",
                "§6§oCollect them all!",
                "§c§oVery rare and powerful!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addEnchant(Enchantment.SILK_TOUCH, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "spawner_pickaxe");

        item.setItemMeta(meta);
        return item;
    }
    private ItemStack createVillagerMover() {
        ItemStack item = new ItemStack(Material.LEAD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lVillager Mover");
        meta.setLore(Arrays.asList(
                "§7Right-click a villager to pick them up",
                "§7Shift + Right-click to place them down",
                "",
                "§e§lStatus: §7Empty",
                "",
                "§6§oSafely transport your villagers!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "villager_mover");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBeeSaddle() {
        ItemStack item = new ItemStack(Material.SADDLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lBee Saddle");
        meta.setLore(Arrays.asList(
                "§7Right-click to spawn a ridable bee",
                "§7Use again to despawn your bee",
                "§7Control with WASD, SPACE to fly up",
                "",
                "§7Cooldown: §e30 seconds §7(after despawn)",
                "§7Max distance: §e50 blocks",
                "",
                "§e§oBzzzz into battle!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "bee_saddle");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createGuardianGolemCore() {
        ItemStack item = new ItemStack(Material.IRON_BLOCK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lGuardian Golem Core");
        meta.setLore(Arrays.asList(
                "§7Right-click a block to summon",
                "§7a powerful guardian golem",
                "",
                "§6§lEnhancements:",
                "§7• 2x health",
                "§7• 1.5x damage",
                "§7• Regenerates when not in combat",
                "§7• Guards a 16 block radius",
                "",
                "§7Use item again to despawn golem",
                "§7One golem per player",
                "",
                "§6§oProtector of your domain!"
        ));

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "guardian_golem_core");

        item.setItemMeta(meta);
        return item;
    }


    // ============= TIER 1 TALISMANS =============
    private ItemStack createRabbitsFootTalisman() {
        ItemStack item = new ItemStack(Material.RABBIT_FOOT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§a§lRabbit's Foot Talisman");
        meta.setLore(Arrays.asList(
                "§7Keep in hotbar for effect",
                "§7Increases luck slightly",
                "§7Better loot from chests & mobs",
                "",
                "§a§oTier 1 Talisman",
                "§2§oFortune favors the prepared..."
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "rabbits_foot_talisman");

        item.setItemMeta(meta);
        return item;
    }



    private ItemStack createSpiderEyePendant() {
        ItemStack item = new ItemStack(Material.FERMENTED_SPIDER_EYE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§lSpider Eye Pendant");
        meta.setLore(Arrays.asList(
                "§7Keep in hotbar for effect",
                "§7See mob health bars",
                "§7Shows HP above hostile mobs",
                "",
                "§a§oTier 1 Talisman",
                "§8§oEight eyes see all..."
        ));

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "spider_eye_pendant");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createNautilusShellCharm() {
        ItemStack item = new ItemStack(Material.NAUTILUS_SHELL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lNautilus Shell Charm");
        meta.setLore(Arrays.asList(
                "§7Keep in hotbar for effect",
                "§7Increases water movement speed",
                "§7Slight boost while swimming",
                "",
                "§a§oTier 1 Talisman",
                "§b§oFlow with the current..."
        ));

        meta.addEnchant(Enchantment.DEPTH_STRIDER, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "nautilus_shell_charm");

        item.setItemMeta(meta);
        return item;
    }

    // ============= TIER 2 TALISMANS =============
    private ItemStack createPhantomMembraneGlider() {
        ItemStack item = new ItemStack(Material.PHANTOM_MEMBRANE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§7§lPhantom Membrane Glider");
        meta.setLore(Arrays.asList(
                "§7Hold in offhand to activate",
                "§7Slow falling when jumping",
                "§7Glide gracefully downward",
                "",
                "§e§oTier 2 Talisman",
                "§7§oFloat like a phantom..."
        ));

        meta.addEnchant(Enchantment.FEATHER_FALLING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "phantom_membrane_glider");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFireResistCharm() {
        ItemStack item = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lFire Resist Charm");
        meta.setLore(Arrays.asList(
                "§7Hold in offhand to activate",
                "§7Grants fire resistance",
                "§7Protects from lava & fire",
                "",
                "§e§oTier 2 Talisman",
                "§c§oEmbraced by flames..."
        ));

        meta.addEnchant(Enchantment.FIRE_PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "fire_resist_charm");

        item.setItemMeta(meta);
        return item;
    }

    // ============= TIER 3 TALISMANS =============
    private ItemStack createBreezeRodDash() {
        ItemStack item = new ItemStack(Material.BREEZE_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lBreeze Rod Dash");
        meta.setLore(Arrays.asList(
                "§7Right-click to dash forward",
                "§7Quick burst of speed",
                "§7Cooldown: §e10 seconds",
                "",
                "§d§oTier 3 Talisman",
                "§f§oSwift as the wind..."
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "breeze_rod_dash");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAmethystReveal() {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§d§lAmethyst Reveal");
        meta.setLore(Arrays.asList(
                "§7Right-click to reveal entities",
                "§7See players/mobs through walls",
                "§7Duration: §e5 seconds",
                "§7Cooldown: §e60 seconds",
                "",
                "§d§oTier 3 Talisman",
                "§5§oNothing stays hidden..."
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "amethyst_reveal");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPrismarineShardSonar() {
        ItemStack item = new ItemStack(Material.PRISMARINE_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§3§lPrismarine Shard Sonar");
        meta.setLore(Arrays.asList(
                "§7Right-click to scan underwater",
                "§7Highlights ocean structures",
                "§7Cooldown: §e2 minutes",
                "",
                "§d§oTier 3 Talisman",
                "§3§oThe ocean reveals its secrets..."
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 2, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "prismarine_shard_sonar");

        item.setItemMeta(meta);
        return item;
    }

    // ============= OTHER NEW ITEMS =============
    private ItemStack createHoneyRegenerationPotion() {
        ItemStack item = new ItemStack(Material.HONEY_BOTTLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lHoney Regeneration Potion");
        meta.setLore(Arrays.asList(
                "§7Drink for slow regeneration",
                "§7Regeneration I for 2 minutes",
                "§7Gentle healing over time",
                "",
                "§6§oSweet as honey, healing as gold"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "honey_regeneration_potion");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTrialKeyRing() {
        ItemStack item = new ItemStack(Material.TRIAL_KEY);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lTrial Key Ring");
        meta.setLore(Arrays.asList(
                "§7Stores multiple trial keys",
                "§7Right-click to manage keys",
                "§7Stored keys: §e0",
                "",
                "§7Can hold both normal and",
                "§7ominous trial keys",
                "",
                "§e§oOrganization is key!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "trial_key_ring");

        item.setItemMeta(meta);
        return item;
    }

    private static final UUID WITHER_BONE_MACE_SPEED_MODIFIER = UUID.fromString("f2fdd0ab-8d90-4e1f-9c8d-9d8b1d0f1234");

    private ItemStack createWitherBoneMace() {
        ItemStack item = new ItemStack(Material.MACE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§lWither Bone Mace");
        meta.setLore(Arrays.asList(
                "§7Slower attack speed",
                "§7Inflicts Wither I briefly",
                "§7Heavy but deadly weapon",
                "",
                "§8§oDecay follows every strike..."
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);

        double attackSpeedMultiplier = plugin.getConfig().getDouble(
                "items.wither_bone_mace.attack_speed_multiplier", 0.7);
        double modifierAmount = Math.max(0, attackSpeedMultiplier) - 1.0;
        AttributeModifier attackSpeedModifier = new AttributeModifier(
                WITHER_BONE_MACE_SPEED_MODIFIER,
                "wither_bone_mace_speed",
                modifierAmount,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1,
                EquipmentSlot.HAND
        );
        meta.addAttributeModifier(resolveAttackSpeedAttribute(), attackSpeedModifier);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "wither_bone_mace");

        item.setItemMeta(meta);
        return item;
    }

    private Attribute resolveAttackSpeedAttribute() {
        for (Attribute attribute : Attribute.values()) {
            String name = attribute.name();
            if ("GENERIC_ATTACK_SPEED".equals(name) || "ATTACK_SPEED".equals(name)) {
                return attribute;
            }
        }
        throw new IllegalStateException("Attack speed attribute not found in this server version.");
    }



    private ItemStack createLightningConductorTrident() {
        ItemStack item = new ItemStack(Material.TRIDENT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lLightning Conductor Trident");
        meta.setLore(Arrays.asList(
                "§7Summons lightning on impact",
                "§7Works without thunderstorms",
                "§7Channeling without weather requirement",
                "",
                "§e§oCommand the storm itself!"
        ));

        meta.addEnchant(Enchantment.LOYALTY, 3, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "lightning_conductor_trident");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAutoSmeltPickaxe() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lAuto-Smelt Pickaxe");
        meta.setLore(Arrays.asList(
                "§7Automatically smelts ores",
                "§7when you mine them!",
                "§e§oNo more furnaces needed!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "auto_smelt_pickaxe");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTreeCutterAxe() {
        ItemStack item = new ItemStack(Material.DIAMOND_AXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§2§lTree Cutter Axe");
        meta.setLore(Arrays.asList(
                "§7Chops down entire trees",
                "§7with a single swing!",
                "§a§oLumberjack's dream!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "tree_cutter_axe");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPortableCraftingTable() {
        ItemStack item = new ItemStack(Material.CRAFTING_TABLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lPortable Crafting Table");
        meta.setLore(Arrays.asList(
                "§7Access a crafting table",
                "§7from anywhere!",
                "§7Right-click to open",
                "§b§oCraft on the go!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "portable_crafting_table");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSleepingBag() {
        ItemStack item = new ItemStack(Material.RED_BED);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lSleeping Bag");
        meta.setLore(Arrays.asList(
                "§7Right-click on ground to sleep",
                "§7Skips the night instantly",
                "§7Does not set spawn point",
                "§7Works anywhere!",
                "§c§oAdventurer's essential!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "sleeping_bag");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAdvancedFurnace() {
        ItemStack item = new ItemStack(Material.FURNACE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lAdvanced Furnace");
        meta.setLore(Arrays.asList(
                "§7Smelts 2x faster",
                "§7Uses 50% less fuel",
                "§7Place like a normal furnace",
                "§6§oEfficient smelting!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "advanced_furnace");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSuperFurnace() {
        ItemStack item = new ItemStack(Material.BLAST_FURNACE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lSuper Furnace");
        meta.setLore(Arrays.asList(
                "§7Smelts 4x faster",
                "§7Uses 75% less fuel",
                "§7Place like a normal furnace",
                "§c§oUltimate smelting power!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "super_furnace");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createVeinMinerPickaxe() {
        ItemStack item = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lVein Miner Pickaxe");
        meta.setLore(Arrays.asList(
                "§7Mines entire ore veins",
                "§7at once!",
                "§d§oThe ultimate mining tool!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addEnchant(Enchantment.FORTUNE, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "vein_miner_pickaxe");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPortableBackpack() {
        ItemStack item = new ItemStack(Material.CHEST);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lPortable Backpack");
        meta.setLore(Arrays.asList(
                "§727 extra inventory slots",
                "§7Right-click to open!",
                "§6§oKeeps items on death!"
        ));

        // Mark as custom item
        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "portable_backpack");

        // Assign unique backpack ID when created
        String backpackId = UUID.randomUUID().toString();
        meta.getPersistentDataContainer().set(backpackIdKey, PersistentDataType.STRING, backpackId);

        plugin.getLogger().info("Created new backpack with ID: " + backpackId);

        item.setItemMeta(meta);
        return item;
    }


    private ItemStack createEnderBackpack() {
        ItemStack item = new ItemStack(Material.ENDER_CHEST);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lEnder Backpack");
        meta.setLore(Arrays.asList(
                "§7Opens your ender chest",
                "§7from anywhere!",
                "§d§oInterdimensional storage!"
        ));

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "ender_backpack");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createMagnetRing() {
        ItemStack item = new ItemStack(Material.GOLD_INGOT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lMagnet Ring");
        meta.setLore(Arrays.asList(
                "§7Attracts items in a 10 block radius",
                "§7Hold in hand to activate",
                "§e§oNever miss loot again!"
        ));

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "magnet_ring");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTeleportPearl() {
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§d§lTeleport Pearl");
        meta.setLore(Arrays.asList(
                "§7Right-click to set home",
                "§7Shift + Right-click to teleport",
                "§d§oInstant travel!"
        ));

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "teleport_pearl");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createNightVisionGoggles() {
        ItemStack item = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lNight Vision Goggles");
        meta.setLore(Arrays.asList(
                "§7Permanent night vision",
                "§7while equipped",
                "§e§oSee in the dark!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "night_vision_goggles");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSpeedBoots() {
        ItemStack item = new ItemStack(Material.DIAMOND_BOOTS);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lSpeed Boots");
        meta.setLore(Arrays.asList(
                "§7Permanent Speed II",
                "§7while equipped",
                "§f§oGotta go fast!"
        ));

        meta.addEnchant(Enchantment.PROTECTION, 4, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addEnchant(Enchantment.FEATHER_FALLING, 4, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "speed_boots");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createGrapplingHook() {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§7§lGrappling Hook");
        meta.setLore(Arrays.asList(
                "§7Right-click to launch",
                "§7Pull yourself to blocks!",
                "§7§oSpiderman style!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "grappling_hook");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAutoReplantHoe() {
        ItemStack item = new ItemStack(Material.DIAMOND_HOE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§a§lAuto-Replant Hoe");
        meta.setLore(Arrays.asList(
                "§7Automatically replants crops",
                "§7when harvesting!",
                "§a§oEfficient farming!"
        ));

        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "auto_replant_hoe");

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getCustomItem(String id) {
        ItemStack item = customItems.get(id);
        return item != null ? item.clone() : null;
    }

    public String getCustomItemId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;

        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(customItemKey, PersistentDataType.STRING)) {
            return meta.getPersistentDataContainer().get(customItemKey, PersistentDataType.STRING);
        }

        return null;
    }

    public boolean isCustomItem(ItemStack item, String id) {
        String itemId = getCustomItemId(item);
        return itemId != null && itemId.equals(id);
    }

    public Set<String> getAllCustomItemIds() {
        return customItems.keySet();
    }

    // Food items
    private ItemStack createSaturationBread() {
        ItemStack item = new ItemStack(Material.BREAD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lSaturation Bread");
        meta.setLore(Arrays.asList(
                "§7Fills hunger completely",
                "§7Right-click to consume",
                "§e§oNever go hungry again!"
        ));

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "saturation_bread");

        item.setItemMeta(meta);
        return item;
    }

    // Utility items
    private ItemStack createRepairKit() {
        ItemStack item = new ItemStack(Material.ANVIL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lRepair Kit");
        meta.setLore(Arrays.asList(
                "§7Right-click to repair",
                "§7the item in your hand",
                "§b§oFix your tools instantly!"
        ));

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "repair_kit");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createExperienceOrb() {
        ItemStack item = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§a§lExperience Orb");
        meta.setLore(Arrays.asList(
                "§7Grants 10 experience levels",
                "§7Right-click to use",
                "§a§oLevel up quickly!"
        ));

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "experience_orb");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSpawnCompass() {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§6§lSpawn Compass");
        meta.setLore(Arrays.asList(
                "§7Always points to world spawn",
                "§7Right-click to teleport",
                "§6§oNever get lost!"
        ));

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "spawn_compass");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEternalTorch() {
        ItemStack item = new ItemStack(Material.TORCH);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lEternal Torch");
        meta.setLore(Arrays.asList(
                "§7Never burns out",
                "§7Places light instantly",
                "§e§oInfinite light source!"
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "eternal_torch");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createUnbreakableBook() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§l§kI§r §d§lUnbreakable Enchantment §5§l§kI");
        meta.setLore(Arrays.asList(
                "§7A legendary tome containing",
                "§7the secrets of eternal durability",
                "",
                "§d§lEffect:",
                "§7• Makes items completely unbreakable",
                "§7• Works on all tools, weapons & armor",
                "§7• Works on custom items too!",
                "",
                "§6§lApplication:",
                "§7Combine with any item in an anvil",
                "§7or use §e/customitems apply",
                "",
                "§c§lWARNING: §7Very rare and powerful!",
                "§5§o\"Forged in the echoes of eternity...\""
        ));

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        meta.getPersistentDataContainer().set(customItemKey, PersistentDataType.STRING, "unbreakable_book");

        item.setItemMeta(meta);
        return item;
    }
}
