package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootContext;

import java.util.*;

public class ChestLootManager implements Listener {

    private final CustomItemsPlugin plugin;
    private final Map<String, List<LootEntry>> chestLoot;
    private final Map<String, List<ChestLootInfo>> itemToChestMap;

    public ChestLootManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.chestLoot = new HashMap<>();
        this.itemToChestMap = new HashMap<>();
        registerChestLoot();
    }

    private void registerChestLoot() {
        // Dungeon/Spawner chests
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "repair_kit", 5.0);
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "saturation_bread", 5.0);
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "magnet_ring", 1.0);
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "portable_backpack", 1.0);

        // Mineshaft chests
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "night_vision_goggles", 5.0);
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "grappling_hook", 2.5);
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "web_slinger_gloves", 2.0);
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "web_slinger_gloves", 3.0);

        // Stronghold chests
        addChestLoot("minecraft:chests/stronghold_library", "Stronghold Library", "spawn_compass", 5.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "anchor_chain", 2.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "anchor_chain", 1.0);

        // Nether Fortress chests
        addChestLoot("minecraft:chests/nether_bridge", "Nether Fortress", "eternal_torch", 10.0);

        // Bastion chests
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "vein_miner_pickaxe", 2.0);
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "magnet_ring", 5.0);
        addChestLoot("minecraft:chests/bastion_other", "Bastion", "repair_kit", 10.0);
        addChestLoot("minecraft:chests/bastion_other", "Bastion", "portable_backpack", 5.0);

        // End City chests
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "teleport_pearl", 5.0);
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "ender_backpack", 5.0);
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "speed_boots", 5.0);

        // Desert Temple chests
        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "spawn_compass", 2.0);
        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "experience_orb", 8.0);
        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "portable_backpack", 5.0);
        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "sniffer_egg_tracker", 2.0);
        addChestLoot("minecraft:chests/trail_ruins", "Trail Ruins", "sniffer_egg_tracker", 2.0);
        addChestLoot("minecraft:chests/ocean_ruin_warm", "Warm Ocean Ruin", "sniffer_egg_tracker", 2.0);

        // Jungle Temple chests
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "tree_cutter_axe", 2.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "auto_replant_hoe", 5.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "grappling_hook", 5.0);

        // Woodland Mansion chests
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "experience_orb", 12.0);
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "portable_backpack", 8.0);

        // Shipwreck chests
        addChestLoot("minecraft:chests/shipwreck_treasure", "Shipwreck", "magnet_ring", 2.0);
        addChestLoot("minecraft:chests/shipwreck_supply", "Shipwreck Supply", "saturation_bread", 15.0);
        addChestLoot("minecraft:chests/shipwreck_supply", "Shipwreck Supply", "portable_backpack", 2.0);

        // Buried Treasure
        addChestLoot("minecraft:chests/buried_treasure", "Buried Treasure", "experience_orb", 12.0);

        // Ruined Portal chests
        addChestLoot("minecraft:chests/ruined_portal", "Ruined Portal", "experience_orb", 12.0);

        // Ancient City chests
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "night_vision_goggles", 20.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "experience_orb", 25.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "portable_backpack", 8.0);

        // Villages - More variety
        addChestLoot("minecraft:chests/village/village_armorer", "Armorer", "speed_boots", 2.0);
        addChestLoot("minecraft:chests/village/village_weaponsmith", "Weaponsmith", "wither_bone_mace", 0.5);
        addChestLoot("minecraft:chests/village/village_cartographer", "Cartographer", "biome_compass", 5.0);
        addChestLoot("minecraft:chests/village/village_cartographer", "Cartographer", "spawn_compass", 8.0);
        addChestLoot("minecraft:chests/village/village_temple", "Temple", "medic_kit", 3.0);
        addChestLoot("minecraft:chests/village/village_fletcher", "Fletcher", "grappling_hook", 3.0);
        addChestLoot("minecraft:chests/village/village_fisher", "Fisher", "neptunes_rod", 4.0);
        addChestLoot("minecraft:chests/village/village_butcher", "Butcher", "saturation_bread", 10.0);

// Igloos
        addChestLoot("minecraft:chests/igloo_chest", "Igloo", "speed_boots", 8.0);
        addChestLoot("minecraft:chests/igloo_chest", "Igloo", "sleeping_bag", 10.0);

// Ocean Monuments
        addChestLoot("minecraft:chests/underwater_ruin_big", "Underwater Ruin", "neptunes_rod", 5.0);
        addChestLoot("minecraft:chests/underwater_ruin_big", "Underwater Ruin", "prismarine_shard_sonar", 3.0);
        addChestLoot("minecraft:chests/underwater_ruin_small", "Underwater Ruin", "nautilus_shell_charm", 8.0);

// Pillager Outpost
        addChestLoot("minecraft:chests/pillager_outpost", "Pillager Outpost", "grappling_hook", 5.0);
        addChestLoot("minecraft:chests/pillager_outpost", "Pillager Outpost", "portable_backpack", 6.0);
        addChestLoot("minecraft:chests/pillager_outpost", "Pillager Outpost", "firework_crossbow", 2.0);
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "firework_crossbow", 1.0);

// Trial Chambers (1.21+)
        addChestLoot("minecraft:chests/trial_chambers/reward", "Trial Chamber", "trial_key_ring", 15.0);
        addChestLoot("minecraft:chests/trial_chambers/reward", "Trial Chamber", "unbreakable_book", 2.0);
        addChestLoot("minecraft:chests/trial_chambers/reward", "Trial Chamber", "medic_kit", 8.0);
        addChestLoot("minecraft:chests/trial_chambers/supply", "Trial Chamber Supply", "repair_kit", 12.0);

// More Bastion variants
        addChestLoot("minecraft:chests/bastion_bridge", "Bastion Bridge", "crimson_grappling_hook", 4.0);
        addChestLoot("minecraft:chests/bastion_bridge", "Bastion Bridge", "fire_resist_charm", 8.0);

// Stronghold variants
        addChestLoot("minecraft:chests/stronghold_crossing", "Stronghold Crossing", "teleport_pearl", 3.0);
        addChestLoot("minecraft:chests/stronghold_crossing", "Stronghold Crossing", "ender_fragment", 10.0);

// Missing custom items in chest loot
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "harvester_scythe", 3.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "lumber_charm", 5.0);

        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "wind_sail", 4.0);

        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "disguise_mask", 2.0);
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "bards_lute", 3.0);

        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "gamblers_coin", 5.0);

        addChestLoot("minecraft:chests/end_city_treasure", "End City", "chorus_fruit_staff", 4.0);
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "reality_anchor", 1.0);
        addChestLoot("minecraft:chests/underwater_ruin_big", "Underwater Ruin", "lightning_conductor_trident", 2.0);
        addChestLoot("minecraft:chests/shipwreck_treasure", "Shipwreck", "lightning_conductor_trident", 3.0);

// Mining themed
        addChestLoot("minecraft:chests/village/village_plains_house", "Plains House", "bee_saddle", 2.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "bee_saddle", 3.0);

        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "guardian_golem_core", 4.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "guardian_golem_core", 2.5);

        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "mining_gauntlets", 4.0);
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "fortune_charm", 2.0);
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "auto_smelt_pickaxe", 1.5);

        // ============= TIER 1 COMPONENT CHEST LOOT =============

        // Refined Iron Core - Common in various chests
        addChestLoot("minecraft:chests/simple_dungeon", "Dungeon", "refined_iron_core", 8.0);
        addChestLoot("minecraft:chests/abandoned_mineshaft", "Mineshaft", "refined_iron_core", 12.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "refined_iron_core", 10.0);
        addChestLoot("minecraft:chests/village/village_weaponsmith", "Weaponsmith", "refined_iron_core", 15.0);
        addChestLoot("minecraft:chests/village/village_toolsmith", "Toolsmith", "refined_iron_core", 15.0);

        // Arcane Crystal Shard - Magical locations
        addChestLoot("minecraft:chests/stronghold_library", "Stronghold Library", "arcane_crystal_shard", 12.0);
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "arcane_crystal_shard", 10.0);
        addChestLoot("minecraft:chests/pillager_outpost", "Pillager Outpost", "arcane_crystal_shard", 8.0);
        addChestLoot("minecraft:chests/desert_pyramid", "Desert Temple", "arcane_crystal_shard", 7.0);

        // Enchanted Silk - Craft/trade themed locations
        addChestLoot("minecraft:chests/village/village_shepherd", "Shepherd", "enchanted_silk", 18.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "enchanted_silk", 10.0);
        addChestLoot("minecraft:chests/shipwreck_supply", "Shipwreck Supply", "enchanted_silk", 8.0);
        addChestLoot("minecraft:chests/buried_treasure", "Buried Treasure", "enchanted_silk", 12.0);

        // ============= TIER 2 COMPONENT CHEST LOOT =============

        // Nether Essence Core - Nether locations
        addChestLoot("minecraft:chests/nether_bridge", "Nether Fortress", "nether_essence_core", 10.0);
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "nether_essence_core", 8.0);
        addChestLoot("minecraft:chests/bastion_hoglin_stable", "Bastion Stable", "nether_essence_core", 6.0);
        addChestLoot("minecraft:chests/ruined_portal", "Ruined Portal", "nether_essence_core", 5.0);

        // Ender Crystal Fragment - End-themed locations
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "ender_crystal_fragment", 12.0);
        addChestLoot("minecraft:chests/stronghold_library", "Stronghold Library", "ender_crystal_fragment", 8.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "ender_crystal_fragment", 6.0);

        // Ancient Mechanism - Raider/ancient locations
        addChestLoot("minecraft:chests/pillager_outpost", "Pillager Outpost", "ancient_mechanism", 12.0);
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "ancient_mechanism", 10.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "ancient_mechanism", 15.0);
        addChestLoot("minecraft:chests/jungle_temple", "Jungle Temple", "ancient_mechanism", 8.0);

        // Spirit Core - Spiritual/undead locations
        addChestLoot("minecraft:chests/nether_bridge", "Nether Fortress", "spirit_core", 7.0);
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "spirit_core", 9.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "spirit_core", 8.0);

        // Temporal Shard - Mysterious/magical locations
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "temporal_shard", 8.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "temporal_shard", 10.0);
        addChestLoot("minecraft:chests/stronghold_library", "Stronghold Library", "temporal_shard", 7.0);

        // Ender Fragment - End dimension themed
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "ender_fragment", 15.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "ender_fragment", 8.0);
        addChestLoot("minecraft:chests/buried_treasure", "Buried Treasure", "ender_fragment", 5.0);

        // ============= TIER 3 COMPONENT CHEST LOOT (Very Rare) =============

        // Dragon Scale Shard - End City only (very rare)
        addChestLoot("minecraft:chests/end_city_treasure", "End City", "dragon_scale_shard", 3.0);

        // Wither Essence - Nether structures (very rare)
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "wither_essence", 2.0);
        addChestLoot("minecraft:chests/nether_bridge", "Nether Fortress", "wither_essence", 1.5);

        // Storm Heart - Ocean/water themed (very rare)
        addChestLoot("minecraft:chests/underwater_ruin_big", "Underwater Ruin", "storm_heart", 2.5);
        addChestLoot("minecraft:chests/underwater_ruin_small", "Underwater Ruin", "storm_heart", 1.5);
        addChestLoot("minecraft:chests/shipwreck_treasure", "Shipwreck", "storm_heart", 3.0);
        addChestLoot("minecraft:chests/buried_treasure", "Buried Treasure", "storm_heart", 2.0);

        // Golem Core Fragment - Ancient/construct themed (very rare)
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "golem_core_fragment", 3.0);
        addChestLoot("minecraft:chests/stronghold_corridor", "Stronghold Corridor", "golem_core_fragment", 2.0);
        addChestLoot("minecraft:chests/woodland_mansion", "Woodland Mansion", "golem_core_fragment", 2.5);

        addChestLoot("minecraft:chests/end_city_treasure", "End City", "socket_scroll", 8.0);
        addChestLoot("minecraft:chests/ancient_city", "Ancient City", "socket_scroll", 5.0);
        addChestLoot("minecraft:chests/bastion_treasure", "Bastion Treasure", "socket_scroll", 3.0);
        addChestLoot("minecraft:chests/stronghold_library", "Stronghold Library", "socket_scroll", 2.0);
        addChestLoot("minecraft:chests/trial_chambers/reward", "Trial Chamber", "socket_scroll", 4.0);
    }

    private void addChestLoot(String lootTable, String displayName, String itemId, double chance) {
        if (!plugin.getConfig().getBoolean("chest_loot." + itemId + ".enabled", true)) {
            return;
        }

        chestLoot.computeIfAbsent(lootTable, k -> new ArrayList<>()).add(
                new LootEntry(itemId, chance)
        );

        // Build reverse lookup map for GUI
        itemToChestMap.computeIfAbsent(itemId, k -> new ArrayList<>()).add(
                new ChestLootInfo(displayName, chance)
        );
    }

    /**
     * Get chest loot information for GUI display
     * @param itemId The custom item ID
     * @return List of formatted strings showing chest locations
     */
    public List<String> getChestLootInfo(String itemId) {
        List<String> info = new ArrayList<>();
        List<ChestLootInfo> loot = itemToChestMap.get(itemId);

        if (loot == null || loot.isEmpty()) {
            return info;
        }

        // Sort by chance (highest first)
        loot.sort((a, b) -> Double.compare(b.chance, a.chance));

        for (ChestLootInfo chest : loot) {
            String color = getChanceColor(chest.chance);
            info.add(String.format("  §7%s: %s%.1f%%", chest.displayName, color, chest.chance));
        }

        return info;
    }

    private String getChanceColor(double chance) {
        if (chance >= 50.0) return "§a"; // Green - Very Common
        if (chance >= 20.0) return "§2"; // Dark Green - Common
        if (chance >= 10.0) return "§e"; // Yellow - Uncommon
        if (chance >= 5.0) return "§6"; // Gold - Rare
        if (chance >= 2.0) return "§c"; // Red - Very Rare
        return "§4"; // Dark Red - Ultra Rare
    }

    @EventHandler
    public void onLootGenerate(LootGenerateEvent event) {
        if (!plugin.getConfig().getBoolean("chest_loot.enabled", true)) {
            return;
        }

        LootContext context = event.getLootContext();
        String lootTableKey = event.getLootTable().getKey().toString();

        // Check if this loot table has custom items
        List<LootEntry> possibleLoot = chestLoot.get(lootTableKey);
        if (possibleLoot == null || possibleLoot.isEmpty()) {
            return;
        }

        Random random = new Random();
        List<ItemStack> customItems = new ArrayList<>();

        // Roll for each possible item
        for (LootEntry entry : possibleLoot) {
            double roll = random.nextDouble() * 100.0;
            if (roll <= entry.chance) {
                ItemStack item = plugin.getItemManager().getCustomItem(entry.itemId);
                if (item != null) {
                    customItems.add(item);
                }
            }
        }

        // Add custom items to the loot
        if (!customItems.isEmpty()) {
            event.getLoot().addAll(customItems);
        }
    }

    private static class LootEntry {
        private final String itemId;
        private final double chance; // Percentage (0-100)

        public LootEntry(String itemId, double chance) {
            this.itemId = itemId;
            this.chance = chance;
        }
    }

    private static class ChestLootInfo {
        private final String displayName;
        private final double chance;

        public ChestLootInfo(String displayName, double chance) {
            this.displayName = displayName;
            this.chance = chance;
        }
    }
}
