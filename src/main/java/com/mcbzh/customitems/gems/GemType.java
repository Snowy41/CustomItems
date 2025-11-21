// GemType.java
package com.mcbzh.customitems.gems;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

public enum GemType {
    // TIER 1 - Common Gems (Basic Stats)
    RUBY("§cRuby", Material.REDSTONE, 1,
            "§7+5% Damage",
            "damage:0.05"),

    SAPPHIRE("§9Sapphire", Material.LAPIS_LAZULI, 1,
            "§7+5% Defense",
            "defense:0.05"),

    EMERALD("§aEmerald", Material.EMERALD, 1,
            "§7+10% Luck",
            "luck:0.10"),

    TOPAZ("§eTopaz", Material.GOLD_NUGGET, 1,
            "§7+10% Mining Speed",
            "mining_speed:0.10"),

    // TIER 2 - Rare Gems (Better Stats)
    BLOOD_RUBY("§4Blood Ruby", Material.REDSTONE_BLOCK, 2,
            "§7+10% Damage\n§7+3% Lifesteal",
            "damage:0.10,lifesteal:0.03"),

    OCEAN_SAPPHIRE("§3Ocean Sapphire", Material.LAPIS_BLOCK, 2,
            "§7+10% Defense\n§7+1 Heart",
            "defense:0.10,health:2.0"),

    FOREST_EMERALD("§2Forest Emerald", Material.EMERALD_BLOCK, 2,
            "§7+20% Luck\n§7+5% XP Gain",
            "luck:0.20,xp_bonus:0.05"),

    SOLAR_TOPAZ("§6Solar Topaz", Material.GOLD_BLOCK, 2,
            "§7+20% Mining Speed\n§7+10% Fortune",
            "mining_speed:0.20,fortune:0.10"),

    // TIER 3 - Legendary Gems (Powerful Effects)
    DRAGON_HEART("§c§lDragon Heart", Material.FIRE_CHARGE, 3,
            "§7+15% All Damage\n§7+5% Crit Chance\n§7Fire Aspect II",
            "damage:0.15,crit_chance:0.05,fire_aspect:2"),

    WITHER_SOUL("§8§lWither Soul", Material.SOUL_SAND, 3,
            "§7+20% Damage vs Undead\n§7+10% Lifesteal\n§7Wither Touch",
            "undead_damage:0.20,lifesteal:0.10,wither_touch:true"),

    ENDER_CRYSTAL("§d§lEnder Crystal", Material.END_CRYSTAL, 3,
            "§7+15% Defense\n§7+2 Hearts\n§7Teleport Resistance",
            "defense:0.15,health:4.0,teleport_resist:true"),

    PRISM_SHARD("§b§lPrism Shard", Material.PRISMARINE_CRYSTALS, 3,
            "§7+30% Mining Speed\n§7Fortune III\n§7Auto-Smelt",
            "mining_speed:0.30,fortune:3,auto_smelt:true");

    private final String displayName;
    private final Material material;
    private final int tier;
    private final String description;
    private final String stats; // Format: "stat:value,stat:value"

    GemType(String displayName, Material material, int tier, String description, String stats) {
        this.displayName = displayName;
        this.material = material;
        this.tier = tier;
        this.description = description;
        this.stats = stats;
    }

    public String getDisplayName() { return displayName; }
    public Material getMaterial() { return material; }
    public int getTier() { return tier; }
    public String getDescription() { return description; }
    public String getStats() { return stats; }

    public String getTierColor() {
        switch (tier) {
            case 1: return "§7";
            case 2: return "§9";
            case 3: return "§5";
            default: return "§f";
        }
    }

    public String getTierName() {
        switch (tier) {
            case 1: return "Common";
            case 2: return "Rare";
            case 3: return "Legendary";
            default: return "Unknown";
        }
    }
}