package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * Manages crafting components used to create custom items
 * Components are tiered materials required for recipes
 */
public class ComponentManager {

    private final CustomItemsPlugin plugin;
    private final Map<String, ItemStack> components;
    private final NamespacedKey componentKey;
    // Map of component ID to list of items that use it
    private final Map<String, List<String>> componentUsage;

    public ComponentManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.components = new HashMap<>();
        this.componentKey = new NamespacedKey(plugin, "component");
        this.componentUsage = new HashMap<>();

        buildComponentUsageMap();
        registerComponents();
    }

    /**
     * Build the component usage map based on recipes
     * This should be called BEFORE registerComponents()
     */
    private void buildComponentUsageMap() {
        // Tier 1 Components
        componentUsage.put("refined_iron_core", Arrays.asList(
                "Auto-Smelt Pickaxe",
                "Tree Cutter Axe",
                "Speed Boots",
                "Grappling Hook",
                "Mining Gauntlets"
        ));

        componentUsage.put("arcane_crystal_shard", Arrays.asList(
                "Portable Backpack",
                "Magnet Ring",
                "Night Vision Goggles",
                "Speed Boots",
                "Auto-Replant Hoe",
                "Lumber Charm",
                "Biome Compass"
        ));

        componentUsage.put("enchanted_silk", Arrays.asList(
                "Portable Backpack",
                "Rancher's Lasso",
                "Wind Sail",
                "Bard's Lute"
        ));

        // Tier 2 Components
        componentUsage.put("nether_essence_core", Arrays.asList(
                "Vein Miner Pickaxe",
                "Crimson Grappling Hook"
        ));

        componentUsage.put("ender_crystal_fragment", Arrays.asList(
                "Ender Backpack",
                "Teleport Pearl"
        ));

        componentUsage.put("ancient_mechanism", Arrays.asList(
                "Vein Miner Pickaxe",
                "Harvester Scythe",
                "Medic Kit"
        ));

        componentUsage.put("spirit_core", Arrays.asList(
                "Fortune Charm",
                "Medic Kit",
                "Bard's Lute",
                "Gambler's Coin"
        ));

        componentUsage.put("temporal_shard", Arrays.asList(
                "Swap Orb",
                "Disguise Mask"
        ));

        componentUsage.put("ender_fragment", Arrays.asList(
                "Ender Backpack",
                "Teleport Pearl",
                "Ender Pouch",
                "Neptune's Rod",
                "Swap Orb"
        ));

        // Tier 3 Components
        componentUsage.put("dragon_scale_shard", Arrays.asList(
                "Chorus Fruit Staff",
                "Reality Anchor"
        ));

        componentUsage.put("wither_essence", Arrays.asList(
                // Currently not used in any recipes
        ));

        componentUsage.put("storm_heart", Arrays.asList(
                // Currently not used in any recipes
        ));

        componentUsage.put("golem_core_fragment", Arrays.asList(
                "Reality Anchor"
        ));
    }

    /**
     * Get the lore lines showing where a component is used
     */
    private List<String> getUsageLore(String componentId) {
        List<String> lore = new ArrayList<>();
        List<String> items = componentUsage.get(componentId);

        if (items == null || items.isEmpty()) {
            lore.add("§7No current recipes");
            return lore;
        }

        lore.add("§eUsed in:");
        for (String item : items) {
            lore.add("§7  • " + item);
        }

        return lore;
    }

    private void registerComponents() {
        // ============= TIER 1 COMPONENTS (Common) =============
        components.put("refined_iron_core", createRefinedIronCore());
        components.put("arcane_crystal_shard", createArcaneCrystalShard());
        components.put("enchanted_silk", createEnchantedSilk());

        // ============= TIER 2 COMPONENTS (Uncommon - Nether) =============
        components.put("nether_essence_core", createNetherEssenceCore());
        components.put("ender_crystal_fragment", createEnderCrystalFragment());
        components.put("ancient_mechanism", createAncientMechanism());
        components.put("spirit_core", createSpiritCore());
        components.put("temporal_shard", createTemporalShard());
        components.put("ender_fragment", createEnderFragment());

        // ============= TIER 3 COMPONENTS (Rare - End) =============
        components.put("dragon_scale_shard", createDragonScaleShard());
        components.put("wither_essence", createWitherEssence());
        components.put("storm_heart", createStormHeart());
        components.put("golem_core_fragment", createGolemCoreFragment());
    }

    // ==================== TIER 1 COMPONENTS ====================

    private ItemStack createRefinedIronCore() {
        ItemStack item = new ItemStack(Material.IRON_INGOT);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§7§lRefined Iron Core");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A processed iron ingot",
                "§7infused with arcane energy",
                "",
                "§8Tier 1 Component",
                "§8Used in basic crafting",
                ""
        ));
        lore.addAll(getUsageLore("refined_iron_core"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "refined_iron_core");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createArcaneCrystalShard() {
        ItemStack item = new ItemStack(Material.PRISMARINE_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§lArcane Crystal Shard");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A fragment of magical crystal",
                "§7glowing with mystical power",
                "",
                "§8Tier 1 Component",
                "§8Used in magical crafting",
                ""
        ));
        lore.addAll(getUsageLore("arcane_crystal_shard"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "arcane_crystal_shard");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEnchantedSilk() {
        ItemStack item = new ItemStack(Material.STRING);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lEnchanted Silk");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7Silk thread woven with",
                "§7subtle enchantments",
                "",
                "§8Tier 1 Component",
                "§8Used in fabric crafting",
                ""
        ));
        lore.addAll(getUsageLore("enchanted_silk"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "enchanted_silk");

        item.setItemMeta(meta);
        return item;
    }

    // ==================== TIER 2 COMPONENTS ====================

    private ItemStack createNetherEssenceCore() {
        ItemStack item = new ItemStack(Material.BLAZE_POWDER);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§c§lNether Essence Core");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7Condensed power of the Nether",
                "§7radiating intense heat",
                "",
                "§6Tier 2 Component",
                "§6Used in advanced crafting",
                ""
        ));
        lore.addAll(getUsageLore("nether_essence_core"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.FIRE_ASPECT, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "nether_essence_core");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEnderCrystalFragment() {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§lEnder Crystal Fragment");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A piece of crystalized",
                "§7ender energy",
                "",
                "§6Tier 2 Component",
                "§6Used in teleportation items",
                ""
        ));
        lore.addAll(getUsageLore("ender_crystal_fragment"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.SILK_TOUCH, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "ender_crystal_fragment");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAncientMechanism() {
        ItemStack item = new ItemStack(Material.REDSTONE);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§4§lAncient Mechanism");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A complex mechanical part",
                "§7from a forgotten age",
                "",
                "§6Tier 2 Component",
                "§6Used in mechanical crafting",
                ""
        ));
        lore.addAll(getUsageLore("ancient_mechanism"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.EFFICIENCY, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "ancient_mechanism");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSpiritCore() {
        ItemStack item = new ItemStack(Material.GHAST_TEAR);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§f§lSpirit Core");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7Essence of a lost spirit",
                "§7trapped in physical form",
                "",
                "§6Tier 2 Component",
                "§6Used in spiritual crafting",
                ""
        ));
        lore.addAll(getUsageLore("spirit_core"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "spirit_core");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTemporalShard() {
        ItemStack item = new ItemStack(Material.CLOCK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§e§lTemporal Shard");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A fragment of frozen time",
                "§7shimmering with possibility",
                "",
                "§6Tier 2 Component",
                "§6Used in time-based crafting",
                ""
        ));
        lore.addAll(getUsageLore("temporal_shard"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "temporal_shard");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createEnderFragment() {
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§d§lEnder Fragment");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A stable piece of",
                "§7dimensional energy",
                "",
                "§6Tier 2 Component",
                "§6Used in dimensional crafting",
                ""
        ));
        lore.addAll(getUsageLore("ender_fragment"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "ender_fragment");

        item.setItemMeta(meta);
        return item;
    }

    // ==================== TIER 3 COMPONENTS ====================

    private ItemStack createDragonScaleShard() {
        ItemStack item = new ItemStack(Material.DRAGON_BREATH);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§5§l§kI§r §d§lDragon Scale Shard §5§l§kI");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7A scale from the Ender Dragon",
                "§7radiating immense power",
                "",
                "§d§lTier 3 Component",
                "§d§lUsed in legendary crafting",
                "",
                "§5§o\"Forged in dragon fire...\"",
                ""
        ));
        lore.addAll(getUsageLore("dragon_scale_shard"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.PROTECTION, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "dragon_scale_shard");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWitherEssence() {
        ItemStack item = new ItemStack(Material.WITHER_SKELETON_SKULL);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§8§l§kI§r §0§lWither Essence §8§l§kI");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7Pure essence of decay",
                "§7and destruction",
                "",
                "§d§lTier 3 Component",
                "§d§lUsed in dark crafting",
                "",
                "§8§o\"Death incarnate...\"",
                ""
        ));
        lore.addAll(getUsageLore("wither_essence"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.SHARPNESS, 5, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "wither_essence");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createStormHeart() {
        ItemStack item = new ItemStack(Material.HEART_OF_THE_SEA);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§b§l§kI§r §3§lStorm Heart §b§l§kI");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7The captured fury",
                "§7of a thousand storms",
                "",
                "§d§lTier 3 Component",
                "§d§lUsed in weather crafting",
                "",
                "§3§o\"Thunder and lightning...\"",
                ""
        ));
        lore.addAll(getUsageLore("storm_heart"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.CHANNELING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "storm_heart");

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createGolemCoreFragment() {
        ItemStack item = new ItemStack(Material.IRON_BLOCK);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§7§l§kI§r §f§lGolem Core Fragment §7§l§kI");

        List<String> lore = new ArrayList<>(Arrays.asList(
                "§7The animated heart",
                "§7of an ancient construct",
                "",
                "§d§lTier 3 Component",
                "§d§lUsed in golem crafting",
                "",
                "§7§o\"Metal given life...\"",
                ""
        ));
        lore.addAll(getUsageLore("golem_core_fragment"));
        meta.setLore(lore);

        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, "golem_core_fragment");

        item.setItemMeta(meta);
        return item;
    }

    // ==================== PUBLIC API ====================

    /**
     * Get a component by ID
     * @param componentId Component identifier
     * @return ItemStack clone or null if not found
     */
    public ItemStack getComponent(String componentId) {
        ItemStack component = components.get(componentId);
        return component != null ? component.clone() : null;
    }

    /**
     * Check if an item is a component
     * @param item ItemStack to check
     * @return true if item is a registered component
     */
    public boolean isComponent(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(componentKey, PersistentDataType.STRING);
    }

    /**
     * Get the component ID from an item
     * @param item ItemStack to check
     * @return Component ID or null if not a component
     */
    public String getComponentId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;

        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(componentKey, PersistentDataType.STRING)) {
            return meta.getPersistentDataContainer().get(componentKey, PersistentDataType.STRING);
        }

        return null;
    }

    /**
     * Get all registered component IDs
     * @return Set of component identifiers
     */
    public Set<String> getAllComponentIds() {
        return new HashSet<>(components.keySet());
    }

    /**
     * Check if a specific component exists
     * @param componentId Component identifier
     * @return true if component is registered
     */
    public boolean hasComponent(String componentId) {
        return components.containsKey(componentId);
    }

    /**
     * Get the tier of a component
     * @param componentId Component identifier
     * @return Tier number (1-3) or 0 if not found
     */
    public int getComponentTier(String componentId) {
        // Tier 1
        if (componentId.equals("refined_iron_core") ||
                componentId.equals("arcane_crystal_shard") ||
                componentId.equals("enchanted_silk")) {
            return 1;
        }

        // Tier 2
        if (componentId.equals("nether_essence_core") ||
                componentId.equals("ender_crystal_fragment") ||
                componentId.equals("ancient_mechanism") ||
                componentId.equals("spirit_core") ||
                componentId.equals("temporal_shard") ||
                componentId.equals("ender_fragment")) {
            return 2;
        }

        // Tier 3
        if (componentId.equals("dragon_scale_shard") ||
                componentId.equals("wither_essence") ||
                componentId.equals("storm_heart") ||
                componentId.equals("golem_core_fragment")) {
            return 3;
        }

        return 0;
    }

    /**
     * Get items that use a specific component
     * @param componentId Component identifier
     * @return List of item names, or empty list if none
     */
    public List<String> getComponentUsage(String componentId) {
        return componentUsage.getOrDefault(componentId, new ArrayList<>());
    }
}