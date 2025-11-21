package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class CustomDropsManager {

    private final CustomItemsPlugin plugin;
    private final Map<EntityType, List<DropEntry>> mobDrops;
    private final Map<String, List<MobDropInfo>> itemToMobMap;

    public CustomDropsManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.mobDrops = new HashMap<>();
        this.itemToMobMap = new HashMap<>();
        registerMobDrops();
    }

    private void registerMobDrops() {
        // Zombie drops
        addMobDrop(EntityType.ZOMBIE, "repair_kit", 0.5);

        // Skeleton drops
        addMobDrop(EntityType.SKELETON, "grappling_hook", 0.1);

        // Creeper drops

        // Spider drops
        addMobDrop(EntityType.SPIDER, "magnet_ring", 0.5);

        // Enderman drops
        addMobDrop(EntityType.ENDERMAN, "ender_backpack", 0.01);

        // Blaze drops
        addMobDrop(EntityType.BLAZE, "eternal_torch", 2.0);

        // Witch drops
        addMobDrop(EntityType.WITCH, "experience_orb", 1.0);
        addMobDrop(EntityType.WITCH, "saturation_bread", 2.5);

        // Wither Skeleton drops
        addMobDrop(EntityType.WITHER_SKELETON, "auto_smelt_pickaxe", 0.1);

        // Piglin drops
        addMobDrop(EntityType.PIGLIN, "repair_kit", 2.5);

        // Evoker drops
        addMobDrop(EntityType.EVOKER, "experience_orb", 5.0);

        // Vindicator drops
        addMobDrop(EntityType.VINDICATOR, "tree_cutter_axe", 1.0);

        // Drowned drops
        addMobDrop(EntityType.DROWNED, "grappling_hook", 2.0);

        // Phantom drops
        addMobDrop(EntityType.PHANTOM, "speed_boots", 3.0);
        addMobDrop(EntityType.PHANTOM, "night_vision_goggles", 2.5);

        // Elder Guardian drops

        // Warden drops (very rare but valuable)
        addMobDrop(EntityType.WARDEN, "experience_orb", 80.0);



        // Villager Charm - Wandering Trader (thematic!)
        addMobDrop(EntityType.WANDERING_TRADER, "villager_charm", 5.0);

// Villager Charm - Villager (very rare)
        addMobDrop(EntityType.VILLAGER, "villager_charm", 0.1);

// Villager Mover - Evoker (they use magic on villagers)
        addMobDrop(EntityType.EVOKER, "villager_mover", 1.0);

// Rancher's Lasso - Cow/Sheep/Pig (ironic drops)
        addMobDrop(EntityType.COW, "ranchers_lasso", 0.5);
        addMobDrop(EntityType.SHEEP, "ranchers_lasso", 0.5);
        addMobDrop(EntityType.PIG, "ranchers_lasso", 0.5);

// Harvester Scythe - Zombie (farming theme)
        addMobDrop(EntityType.ZOMBIE, "harvester_scythe", 0.1);

// Auto Replant Hoe - Villager Farmer
        addMobDrop(EntityType.VILLAGER, "auto_replant_hoe", 0.5);

// Portable Crafting Table - Illager types (they have workstations)
        addMobDrop(EntityType.VINDICATOR, "portable_crafting_table", 1.0);
        addMobDrop(EntityType.PILLAGER, "portable_crafting_table", 0.8);

// Sleeping Bag - Phantom (ironic - they prevent sleep)
        addMobDrop(EntityType.PHANTOM, "sleeping_bag", 1.5);

// Bee Saddle - Bee (very rare)
        addMobDrop(EntityType.BEE, "bee_saddle", 0.05);

// Guardian Golem Core - Iron Golem (construct drops construct item)
        addMobDrop(EntityType.IRON_GOLEM, "guardian_golem_core", 0.5);

// Neptune's Rod - Drowned (fishing theme)
        addMobDrop(EntityType.DROWNED, "neptunes_rod", 0.5);

// Neptune's Rod - Guardian (ocean theme)
        addMobDrop(EntityType.GUARDIAN, "neptunes_rod", 1.0);

// Biome Compass - Cartographer Villager would be ideal but we'll use Wandering Trader
        addMobDrop(EntityType.WANDERING_TRADER, "biome_compass", 2.0);

// Mining Gauntlets - Zombie Miner theme
        addMobDrop(EntityType.ZOMBIE, "mining_gauntlets", 0.2);
        addMobDrop(EntityType.HUSK, "mining_gauntlets", 0.3);

// Lumber Charm - Any tree-related mob... we'll use zombies in forest
        addMobDrop(EntityType.ZOMBIE, "lumber_charm", 0.1);

// Fortune Charm - Piglin (they love gold/treasure)
        addMobDrop(EntityType.PIGLIN, "fortune_charm", 1.0);
        addMobDrop(EntityType.PIGLIN_BRUTE, "fortune_charm", 2.0);

// Medic Kit - Witch (potion/healing theme)
        addMobDrop(EntityType.WITCH, "medic_kit", 2.0);

// Bard's Lute - Skeleton (musical instruments)
        addMobDrop(EntityType.SKELETON, "bards_lute", 0.2);

// Swap Orb - Enderman (teleportation theme)
        addMobDrop(EntityType.ENDERMAN, "swap_orb", 0.5);

// Gambler's Coin - Piglin (gambling/gold theme)
        addMobDrop(EntityType.PIGLIN, "gamblers_coin", 1.5);

// Disguise Mask - Illusioner (disguise/illusion theme)
        addMobDrop(EntityType.ILLUSIONER, "disguise_mask", 10.0);

// Disguise Mask - Evoker (magic/illusion)
        addMobDrop(EntityType.EVOKER, "disguise_mask", 2.0);

// Lightning Conductor Trident - Drowned (rare)
        addMobDrop(EntityType.DROWNED, "lightning_conductor_trident", 0.1);

// Wither Bone Mace - Wither Skeleton (very rare)
        addMobDrop(EntityType.WITHER_SKELETON, "wither_bone_mace", 0.5);

// Trial Key Ring - Breeze (trial chamber mob)
        addMobDrop(EntityType.BREEZE, "trial_key_ring", 3.0);

// Honey Regeneration Potion - Bee
        addMobDrop(EntityType.BEE, "honey_regeneration_potion", 5.0);

// Wind Sail - Phantom (flight theme)
        addMobDrop(EntityType.PHANTOM, "wind_sail", 1.0);

// Spawner Pickaxe - Cave Spider (spawner theme, ultra rare)
        addMobDrop(EntityType.CAVE_SPIDER, "spawner_pickaxe", 0.01);

// Spawner Pickaxe - Silverfish (spawner blocks)
        addMobDrop(EntityType.SILVERFISH, "spawner_pickaxe", 0.05);

// Unbreakable Book - Warden (ultra rare, powerful mob)
        addMobDrop(EntityType.WARDEN, "unbreakable_book", 1.0);

// Unbreakable Book - Elder Guardian (rare boss-like mob)
        addMobDrop(EntityType.ELDER_GUARDIAN, "unbreakable_book", 0.5);

// Ender Pouch - Enderman (dimensional storage theme)
        addMobDrop(EntityType.ENDERMAN, "ender_pouch", 1.0);

// Chorus Fruit Staff - Shulker (End dimension)
        addMobDrop(EntityType.SHULKER, "chorus_fruit_staff", 0.5);

// Reality Anchor - Warden (ancient, powerful)
        addMobDrop(EntityType.WARDEN, "reality_anchor", 0.5);

// Crimson Grappling Hook - Hoglin (Nether)
        addMobDrop(EntityType.HOGLIN, "crimson_grappling_hook", 1.0);

// Rabbits Foot Talisman - Rabbit (obvious)
        addMobDrop(EntityType.RABBIT, "rabbits_foot_talisman", 8.0);

// Spider Eye Pendant - Spider/Cave Spider
        addMobDrop(EntityType.SPIDER, "spider_eye_pendant", 2.0);
        addMobDrop(EntityType.CAVE_SPIDER, "spider_eye_pendant", 3.0);

// Nautilus Shell Charm - Drowned
        addMobDrop(EntityType.DROWNED, "nautilus_shell_charm", 2.0);

// Phantom Membrane Glider - Phantom
        addMobDrop(EntityType.PHANTOM, "phantom_membrane_glider", 5.0);

// Fire Resist Charm - Blaze
        addMobDrop(EntityType.BLAZE, "fire_resist_charm", 3.0);

// Breeze Rod Dash - Breeze (obvious)
        addMobDrop(EntityType.BREEZE, "breeze_rod_dash", 8.0);

// Amethyst Reveal - Any mob in Ancient City (very rare)
        addMobDrop(EntityType.WARDEN, "amethyst_reveal", 5.0);

// Prismarine Shard Sonar - Guardian/Elder Guardian
        addMobDrop(EntityType.GUARDIAN, "prismarine_shard_sonar", 1.5);
        addMobDrop(EntityType.ELDER_GUARDIAN, "prismarine_shard_sonar", 5.0);

        addMobDrop(EntityType.COW, "saturation_bread", 0.5);
        addMobDrop(EntityType.CHICKEN, "saturation_bread", 0.5);

        addMobDrop(EntityType.SKELETON, "repair_kit", 1.0);
        addMobDrop(EntityType.STRAY, "repair_kit", 1.2);

        addMobDrop(EntityType.VILLAGER, "experience_orb", 0.2); // When killed by accident
        addMobDrop(EntityType.ZOMBIE_VILLAGER, "experience_orb", 0.8);

        addMobDrop(EntityType.MAGMA_CUBE, "eternal_torch", 1.5);

        addMobDrop(EntityType.STRAY, "spawn_compass", 0.3);
        addMobDrop(EntityType.HUSK, "spawn_compass", 0.3);

        addMobDrop(EntityType.SHULKER, "teleport_pearl", 2.0);

        addMobDrop(EntityType.CAVE_SPIDER, "night_vision_goggles", 1.5);
        addMobDrop(EntityType.SILVERFISH, "night_vision_goggles", 1.0);

        addMobDrop(EntityType.CAVE_SPIDER, "grappling_hook", 1.0);

        addMobDrop(EntityType.PILLAGER, "portable_backpack", 0.5);

        addMobDrop(EntityType.SHULKER, "ender_backpack", 0.5);

        addMobDrop(EntityType.MAGMA_CUBE, "auto_smelt_pickaxe", 0.2);

        addMobDrop(EntityType.SILVERFISH, "vein_miner_pickaxe", 0.05);
        addMobDrop(EntityType.CAVE_SPIDER, "vein_miner_pickaxe", 0.05);

        addMobDrop(EntityType.IRON_GOLEM, "advanced_furnace", 0.3);
        addMobDrop(EntityType.SNOW_GOLEM, "advanced_furnace", 0.2);

        addMobDrop(EntityType.SPIDER, "web_slinger_gloves", 0.5);
        addMobDrop(EntityType.CAVE_SPIDER, "web_slinger_gloves", 0.25);

        addMobDrop(EntityType.IRON_GOLEM, "anchor_chain", 0.25);
        addMobDrop(EntityType.RAVAGER, "anchor_chain", 1.5);

        addMobDrop(EntityType.HUSK, "sniffer_egg_tracker", 0.3);


        // ============= TIER 1 COMPONENT DROPS (1-5% chance) =============

        // Refined Iron Core - Iron Golem (rare but thematic)
        addMobDrop(EntityType.IRON_GOLEM, "refined_iron_core", 5.0);

        // Refined Iron Core - Zombies (common mob, low chance)
        addMobDrop(EntityType.ZOMBIE, "refined_iron_core", 1.0);
        addMobDrop(EntityType.ZOMBIE_VILLAGER, "refined_iron_core", 1.5);
        addMobDrop(EntityType.HUSK, "refined_iron_core", 1.0);

        // Arcane Crystal Shard - Witch (magical mob)
        addMobDrop(EntityType.WITCH, "arcane_crystal_shard", 3.0);

        // Arcane Crystal Shard - Evoker (rare magical mob, higher chance)
        addMobDrop(EntityType.EVOKER, "arcane_crystal_shard", 5.0);

        // Arcane Crystal Shard - Vex (summoned by evoker)
        addMobDrop(EntityType.VEX, "arcane_crystal_shard", 2.0);

        // Enchanted Silk - Spider (thematic)
        addMobDrop(EntityType.SPIDER, "enchanted_silk", 3.0);
        addMobDrop(EntityType.CAVE_SPIDER, "enchanted_silk", 4.0);

        // Enchanted Silk - Phantom (rare, aerial)
        addMobDrop(EntityType.PHANTOM, "enchanted_silk", 2.5);

        // ============= TIER 2 COMPONENT DROPS (1-4% chance) =============

        // Nether Essence Core - Blaze (very thematic)
        addMobDrop(EntityType.BLAZE, "nether_essence_core", 4.0);

        // Nether Essence Core - Magma Cube
        addMobDrop(EntityType.MAGMA_CUBE, "nether_essence_core", 2.0);

        // Nether Essence Core - Wither Skeleton
        addMobDrop(EntityType.WITHER_SKELETON, "nether_essence_core", 3.0);

        // Ender Crystal Fragment - Enderman (obvious choice)
        addMobDrop(EntityType.ENDERMAN, "ender_crystal_fragment", 3.0);

        // Ender Crystal Fragment - Endermite (rare spawn)
        addMobDrop(EntityType.ENDERMITE, "ender_crystal_fragment", 5.0);

        // Ancient Mechanism - Pillager (raiders with crossbows)
        addMobDrop(EntityType.PILLAGER, "ancient_mechanism", 2.0);

        // Ancient Mechanism - Ravager (complex creature)
        addMobDrop(EntityType.RAVAGER, "ancient_mechanism", 4.0);

        // Spirit Core - Ghast (ghost-like, spiritual)
        addMobDrop(EntityType.GHAST, "spirit_core", 4.0);

        // Spirit Core - Phantom (spirit-like)
        addMobDrop(EntityType.PHANTOM, "spirit_core", 2.0);

        // Temporal Shard - Evoker (time-manipulation theme)
        addMobDrop(EntityType.EVOKER, "temporal_shard", 3.0);

        // Temporal Shard - Illusioner (rare, illusion/time magic)
        addMobDrop(EntityType.ILLUSIONER, "temporal_shard", 5.0);

        // Ender Fragment - Enderman
        addMobDrop(EntityType.ENDERMAN, "ender_fragment", 2.5);

        // Ender Fragment - Shulker (end dimension)
        addMobDrop(EntityType.SHULKER, "ender_fragment", 3.5);

        // ============= TIER 3 COMPONENT DROPS (1-2% chance, very rare) =============

        // Dragon Scale Shard - Ender Dragon (boss drop, guaranteed on config)
        // Note: This should be handled separately in EntityDeathListener for boss

        // Wither Essence - Wither (boss drop)
        // Note: This should be handled separately in EntityDeathListener for boss

        // Storm Heart - Elder Guardian (underwater boss-like)
        addMobDrop(EntityType.ELDER_GUARDIAN, "storm_heart", 2.0);

        // Storm Heart - Drowned (water theme, very rare)
        addMobDrop(EntityType.DROWNED, "storm_heart", 0.5);

        // Golem Core Fragment - Iron Golem (thematic)
        addMobDrop(EntityType.IRON_GOLEM, "golem_core_fragment", 2.0);

        // Golem Core Fragment - Ravager (construct-like)
        addMobDrop(EntityType.RAVAGER, "golem_core_fragment", 1.5);

        // === GEM DROPS ===

        // TIER 1 GEMS (1-3% chance from common mobs)
        addMobDrop(EntityType.ZOMBIE, "ruby", 1.0);
        addMobDrop(EntityType.SKELETON, "sapphire", 1.0);
        addMobDrop(EntityType.SPIDER, "emerald", 1.0);
        addMobDrop(EntityType.CREEPER, "topaz", 1.0);

        // TIER 2 GEMS (0.5-2% from elite mobs)
        addMobDrop(EntityType.BLAZE, "blood_ruby", 2.0);
        addMobDrop(EntityType.GUARDIAN, "ocean_sapphire", 1.5);
        addMobDrop(EntityType.ENDERMAN, "forest_emerald", 1.0);
        addMobDrop(EntityType.PIGLIN_BRUTE, "solar_topaz", 1.0);

        // TIER 3 GEMS (0.1-1% from bosses/rare mobs)
        addMobDrop(EntityType.WARDEN, "dragon_heart", 1.0);
        addMobDrop(EntityType.WITHER_SKELETON, "wither_soul", 0.5);
        addMobDrop(EntityType.SHULKER, "ender_crystal", 0.8);
        addMobDrop(EntityType.ELDER_GUARDIAN, "prism_shard", 0.5);

        addMobDrop(EntityType.WARDEN, "socket_scroll", 5.0);      // 5% from Warden
        addMobDrop(EntityType.ENDER_DRAGON, "socket_scroll", 10.0); // 10% from Dragon (if you handle this)
        addMobDrop(EntityType.WITHER, "socket_scroll", 8.0);      // 8% from Wither
        addMobDrop(EntityType.ELDER_GUARDIAN, "socket_scroll", 3.0); // 3% from Elder Guardian
        addMobDrop(EntityType.EVOKER, "socket_scroll", 2.0);      // 2% from Evoker
        addMobDrop(EntityType.WITHER_SKELETON, "socket_scroll", 0.5); // 0.5% from Wither Skeleton
    }

    private void addMobDrop(EntityType entityType, String itemId, double dropChance) {
        if (!plugin.getConfig().getBoolean("mob_drops." + itemId + ".enabled", true)) {
            return;
        }

        mobDrops.computeIfAbsent(entityType, k -> new ArrayList<>()).add(
                new DropEntry(itemId, dropChance)
        );

        // Build reverse lookup map for GUI
        itemToMobMap.computeIfAbsent(itemId, k -> new ArrayList<>()).add(
                new MobDropInfo(entityType, dropChance)
        );
    }

    /**
     * Get mob drop information for GUI display
     * @param itemId The custom item ID
     * @return List of formatted strings showing mob drops
     */
    public List<String> getMobDropInfo(String itemId) {
        List<String> info = new ArrayList<>();
        List<MobDropInfo> drops = itemToMobMap.get(itemId);

        if (drops == null || drops.isEmpty()) {
            return info;
        }

        // Sort by drop chance (highest first)
        drops.sort((a, b) -> Double.compare(b.dropChance, a.dropChance));

        for (MobDropInfo drop : drops) {
            String mobName = formatEntityName(drop.entityType);
            String color = getChanceColor(drop.dropChance);
            info.add(String.format("  §7%s: %s%.1f%%", mobName, color, drop.dropChance));
        }

        return info;
    }

    private String formatEntityName(EntityType type) {
        String name = type.name().replace("_", " ");
        String[] words = name.split(" ");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (formatted.length() > 0) formatted.append(" ");
            formatted.append(word.substring(0, 1).toUpperCase())
                    .append(word.substring(1).toLowerCase());
        }

        return formatted.toString();
    }

    private String getChanceColor(double chance) {
        if (chance >= 50.0) return "§a"; // Green - Very Common
        if (chance >= 20.0) return "§2"; // Dark Green - Common
        if (chance >= 10.0) return "§e"; // Yellow - Uncommon
        if (chance >= 5.0) return "§6"; // Gold - Rare
        if (chance >= 2.0) return "§c"; // Red - Very Rare
        return "§4"; // Dark Red - Ultra Rare
    }

    /**
     * Get potential drops for a mob
     * @param entityType The type of entity
     * @return List of ItemStacks that should drop (can be empty)
     */
    public List<ItemStack> getDropsForMob(EntityType entityType) {
        List<ItemStack> drops = new ArrayList<>();
        List<DropEntry> possibleDrops = mobDrops.get(entityType);

        if (possibleDrops == null || possibleDrops.isEmpty()) {
            return drops;
        }

        Random random = new Random();
        // In getDropsForMob() method, modify this section:
        for (DropEntry entry : possibleDrops) {
            double roll = random.nextDouble() * 100.0;
            double globalMultiplier = plugin.getConfig().getDouble("mob_drops.global_drop_rate_multiplier", 1.0);
            double componentMultiplier = getComponentMultiplier(entry.itemId);
            double finalChance = entry.dropChance * globalMultiplier * componentMultiplier;
            if (roll <= finalChance) {
                // Try custom items first
                ItemStack item = plugin.getItemManager().getCustomItem(entry.itemId);

                // If not found, try gems
                if (item == null && plugin.getGemManager() != null) {
                    try {
                        GemType gemType = GemType.valueOf(entry.itemId.toUpperCase());
                        item = plugin.getGemManager().getGem(gemType);
                    } catch (IllegalArgumentException ignored) {
                        // Not a gem
                    }
                }

                if (item != null) {
                    drops.add(item);
                }
            }
        }

        return drops;
    }

    /**
     * Get the drop rate multiplier for component items based on their tier
     * @param itemId The item ID to check
     * @return The multiplier to apply (1.0 if not a component)
     */
    private double getComponentMultiplier(String itemId) {
        // Check if this is a component item
        ComponentManager componentManager = plugin.getComponentManager();

        if (componentManager == null || !componentManager.hasComponent(itemId)) {
            return 1.0; // Not a component, use default multiplier
        }

        // Get the tier and corresponding multiplier from config
        int tier = componentManager.getComponentTier(itemId);

        switch (tier) {
            case 1:
                return plugin.getConfig().getDouble("components.drops.tier1_multiplier", 1.0);
            case 2:
                return plugin.getConfig().getDouble("components.drops.tier2_multiplier", 1.0);
            case 3:
                return plugin.getConfig().getDouble("components.drops.tier3_multiplier", 1.0);
            default:
                return 1.0;
        }
    }


    /**
     * Check if a mob can drop custom items
     * @param entityType The type of entity
     * @return true if the mob has custom drops configured
     */
    public boolean hasCustomDrops(EntityType entityType) {
        return mobDrops.containsKey(entityType) && !mobDrops.get(entityType).isEmpty();
    }

    private static class DropEntry {
        private final String itemId;
        private final double dropChance; // Percentage (0-100)

        public DropEntry(String itemId, double dropChance) {
            this.itemId = itemId;
            this.dropChance = dropChance;
        }
    }

    private static class MobDropInfo {
        private final EntityType entityType;
        private final double dropChance;

        public MobDropInfo(EntityType entityType, double dropChance) {
            this.entityType = entityType;
            this.dropChance = dropChance;
        }
    }


}
