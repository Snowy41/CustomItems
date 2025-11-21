// SocketManager.java - FIXED NULL POINTER IN applyGemStats
package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import java.util.UUID;
import java.util.Collection;

import java.util.*;

public class SocketManager {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey socketKey;      // "socket_count" - number of sockets
    private final NamespacedKey gemDataKey;     // "gem_data" - installed gems

    public SocketManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.socketKey = new NamespacedKey(plugin, "socket_count");
        this.gemDataKey = new NamespacedKey(plugin, "gem_data");
    }

    /**
     * Check if an item can have sockets
     */
    public boolean canHaveSockets(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();

        // Tools
        if (type.name().endsWith("_PICKAXE")) return true;
        if (type.name().endsWith("_AXE")) return true;
        if (type.name().endsWith("_SHOVEL")) return true;
        if (type.name().endsWith("_HOE")) return true;
        if (type.name().endsWith("_SWORD")) return true;

        // Armor
        if (type.name().endsWith("_HELMET")) return true;
        if (type.name().endsWith("_CHESTPLATE")) return true;
        if (type.name().endsWith("_LEGGINGS")) return true;
        if (type.name().endsWith("_BOOTS")) return true;

        // Weapons
        if (type == Material.BOW) return true;
        if (type == Material.CROSSBOW) return true;
        if (type == Material.TRIDENT) return true;
        if (type == Material.MACE) return true;

        // Custom items
        String customId = plugin.getItemManager().getCustomItemId(item);
        if (customId != null) return true;

        return false;
    }

    /**
     * Add sockets to an item
     */
    public boolean addSockets(ItemStack item, int count) {
        if (!canHaveSockets(item)) return false;
        if (count < 1 || count > 3) return false;

        ItemMeta meta = item.getItemMeta();

        // Check if already has sockets
        if (hasSocketData(item)) {
            return false; // Can't add sockets twice
        }

        // Add socket data
        meta.getPersistentDataContainer().set(socketKey, PersistentDataType.INTEGER, count);
        meta.getPersistentDataContainer().set(gemDataKey, PersistentDataType.STRING, "");

        item.setItemMeta(meta);
        updateSocketLore(item);

        return true;
    }

    /**
     * Add one socket to an existing socketed item
     * Used for incremental socket additions
     */
    public boolean addSocketToExisting(ItemStack item) {
        if (!canHaveSockets(item)) return false;
        if (!hasSocketData(item)) return false; // Must already have sockets

        int currentCount = getSocketCount(item);
        if (currentCount >= 3) return false; // Max 3 sockets

        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(socketKey, PersistentDataType.INTEGER, currentCount + 1);
        item.setItemMeta(meta);

        updateSocketLore(item);
        return true;
    }

    /**
     * Get number of sockets
     */
    public int getSocketCount(ItemStack item) {
        if (!hasSocketData(item)) return 0;

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().getOrDefault(socketKey, PersistentDataType.INTEGER, 0);
    }

    /**
     * Check if item has socket data
     */
    public boolean hasSocketData(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(socketKey, PersistentDataType.INTEGER);
    }

    /**
     * Insert gem into socket
     */
    public boolean insertGem(ItemStack item, GemType gemType, int socketSlot) {
        if (!hasSocketData(item)) return false;
        if (socketSlot < 0 || socketSlot >= getSocketCount(item)) return false;

        ItemMeta meta = item.getItemMeta();
        String gemData = meta.getPersistentDataContainer().getOrDefault(gemDataKey, PersistentDataType.STRING, "");

        List<String> gems = new ArrayList<>(Arrays.asList(gemData.split(",")));

        // Pad list to socket count
        while (gems.size() < getSocketCount(item)) {
            gems.add("");
        }

        // Check if socket is empty
        if (!gems.get(socketSlot).isEmpty()) {
            return false; // Socket already filled
        }

        // Insert gem
        gems.set(socketSlot, gemType.name());

        // Save
        meta.getPersistentDataContainer().set(gemDataKey, PersistentDataType.STRING, String.join(",", gems));
        item.setItemMeta(meta);

        updateSocketLore(item);
        applyGemStats(item);

        return true;
    }

    /**
     * Remove gem from socket
     */
    public GemType removeGem(ItemStack item, int socketSlot) {
        if (!hasSocketData(item)) return null;
        if (socketSlot < 0 || socketSlot >= getSocketCount(item)) return null;

        ItemMeta meta = item.getItemMeta();
        String gemData = meta.getPersistentDataContainer().getOrDefault(gemDataKey, PersistentDataType.STRING, "");

        List<String> gems = new ArrayList<>(Arrays.asList(gemData.split(",")));

        if (socketSlot >= gems.size() || gems.get(socketSlot).isEmpty()) {
            return null; // Socket empty
        }

        String gemName = gems.get(socketSlot);
        gems.set(socketSlot, "");

        // Save
        meta.getPersistentDataContainer().set(gemDataKey, PersistentDataType.STRING, String.join(",", gems));
        item.setItemMeta(meta);

        updateSocketLore(item);

        // Get the gem type before removing stats
        GemType removedGem;
        try {
            removedGem = GemType.valueOf(gemName);
        } catch (IllegalArgumentException e) {
            return null;
        }

        // Remove the gem's stats
        removeGemStats(item, removedGem);

        return removedGem;
    }

    /**
     * Get installed gems
     */
    public List<GemType> getInstalledGems(ItemStack item) {
        List<GemType> result = new ArrayList<>();

        if (!hasSocketData(item)) return result;

        ItemMeta meta = item.getItemMeta();
        String gemData = meta.getPersistentDataContainer().getOrDefault(gemDataKey, PersistentDataType.STRING, "");

        if (gemData.isEmpty()) return result;

        for (String gemName : gemData.split(",")) {
            if (gemName.isEmpty()) {
                result.add(null); // Empty socket
            } else {
                try {
                    result.add(GemType.valueOf(gemName));
                } catch (IllegalArgumentException e) {
                    result.add(null);
                }
            }
        }

        return result;
    }

    /**
     * Update lore to show sockets
     * ALTERNATIVE FIX: Completely rebuilds lore to avoid any duplicates
     * Use this if the first fix doesn't work
     */
    private void updateSocketLore(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

        // AGGRESSIVE CLEANUP: Remove ALL socket-related and gem-related lines
        List<String> cleanLore = new ArrayList<>();
        boolean inSocketSection = false;

        for (String line : lore) {
            // Check if we're entering or in the socket section
            if (line.equals("§8§m-------------------") ||
                    line.equals("§6§lGEM SOCKETS:") ||
                    line.startsWith("§8▣") ||
                    line.startsWith("§6▣")) {
                inSocketSection = true;
                continue; // Skip this line
            }

            // Check if we're exiting the socket section
            if (inSocketSection && line.equals("§8§m-------------------")) {
                inSocketSection = false;
                continue; // Skip this line
            }

            // Skip lines that are inside the socket section
            if (inSocketSection) {
                continue;
            }

            // Skip lines that look like gem stat descriptions (indented lines with colors)
            if (line.startsWith("  §7") ||
                    line.startsWith("  §a") ||
                    line.startsWith("  §c") ||
                    line.startsWith("  §e") ||
                    line.startsWith("  §b") ||
                    line.startsWith("  §d")) {
                // Check if this matches any gem description
                boolean isGemStat = false;
                for (GemType gemType : GemType.values()) {
                    String[] descLines = gemType.getDescription().split("\n");
                    for (String descLine : descLines) {
                        if (line.trim().equals(descLine.trim())) {
                            isGemStat = true;
                            break;
                        }
                    }
                    if (isGemStat) break;
                }
                if (isGemStat) {
                    continue; // Skip duplicate gem stat line
                }
            }

            // Keep all other lines (original item lore, enchantments, etc.)
            cleanLore.add(line);
        }

        // Remove trailing empty lines
        while (!cleanLore.isEmpty() && cleanLore.get(cleanLore.size() - 1).trim().isEmpty()) {
            cleanLore.remove(cleanLore.size() - 1);
        }

        // NOW add the socket section (the ONLY place gem info should be)
        List<GemType> gems = getInstalledGems(item);

        if (!gems.isEmpty()) {
            cleanLore.add("");
            cleanLore.add("§8§m-------------------");
            cleanLore.add("§6§lGEM SOCKETS:");

            for (int i = 0; i < gems.size(); i++) {
                GemType gem = gems.get(i);
                if (gem == null) {
                    cleanLore.add("§8▣ §7[Empty Socket]");
                } else {
                    cleanLore.add("§6▣ " + gem.getDisplayName());
                    // Add gem stats ONLY here
                    for (String line : gem.getDescription().split("\n")) {
                        cleanLore.add("  " + line);
                    }
                }
            }

            cleanLore.add("§8§m-------------------");
        }

        meta.setLore(cleanLore);
        item.setItemMeta(meta);

        plugin.getLogger().info("Updated socket lore - Total lines: " + cleanLore.size());
    }

    /**
     * Apply gem stats to item
     * FIXED: Properly handles null attribute modifiers
     */
    private void applyGemStats(ItemStack item) {
        if (!hasSocketData(item)) return;

        List<GemType> gems = getInstalledGems(item);
        ItemMeta meta = item.getItemMeta();

        // Remove old attribute modifiers from gems only
        if (meta.hasAttributeModifiers()) {
            for (Attribute attribute : Attribute.values()) {
                // FIX: Check if attribute modifiers exist before accessing them
                Collection<AttributeModifier> modifiers = meta.getAttributeModifiers(attribute);

                // CRITICAL FIX: Check for null before using the collection
                if (modifiers != null && !modifiers.isEmpty()) {
                    List<AttributeModifier> toRemove = new ArrayList<>();
                    for (AttributeModifier modifier : modifiers) {
                        if (modifier.getName().startsWith("gem_")) {
                            toRemove.add(modifier);
                        }
                    }
                    for (AttributeModifier modifier : toRemove) {
                        meta.removeAttributeModifier(attribute, modifier);
                    }
                }
            }

            // Apply stats from each gem
            for (GemType gem : gems) {
                if (gem == null) continue;
                applyGemToItem(meta, gem, item.getType());
            }

            item.setItemMeta(meta);
            plugin.getLogger().info("Applied gem stats to " + item.getType());
        }
    }

    /**
     * Remove gem stats from item
     * FIXED: Uses hasAttributeModifiers() to avoid null pointer exception
     */
    private void removeGemStats(ItemStack item, GemType gemType) {
        ItemMeta meta = item.getItemMeta();

        // Clear all gem-related attributes safely
        // CRITICAL FIX: Check if meta HAS attribute modifiers before trying to get them
        if (meta.hasAttributeModifiers()) {
            for (Attribute attribute : Attribute.values()) {
                Collection<AttributeModifier> modifiers = meta.getAttributeModifiers(attribute);

                // FIX: Check if modifiers is null before iterating
                if (modifiers != null && !modifiers.isEmpty()) {
                    List<AttributeModifier> toRemove = new ArrayList<>();

                    for (AttributeModifier modifier : modifiers) {
                        if (modifier.getName().startsWith("gem_")) {
                            toRemove.add(modifier);
                        }
                    }

                    // Remove all gem modifiers
                    for (AttributeModifier modifier : toRemove) {
                        meta.removeAttributeModifier(attribute, modifier);
                    }
                }
            }
        }

        // Remove special PDC flags
        NamespacedKey witherKey = new NamespacedKey(plugin, "wither_soul_gem");
        NamespacedKey enderKey = new NamespacedKey(plugin, "ender_crystal_gem");
        NamespacedKey critKey = new NamespacedKey(plugin, "crit_chance_gem");
        NamespacedKey bloodRubyKey = new NamespacedKey(plugin, "blood_ruby_lifesteal");

        meta.getPersistentDataContainer().remove(witherKey);
        meta.getPersistentDataContainer().remove(enderKey);
        meta.getPersistentDataContainer().remove(critKey);
        meta.getPersistentDataContainer().remove(bloodRubyKey);

        item.setItemMeta(meta);

        // Reapply remaining gems
        applyGemStats(item);

        plugin.getLogger().info("Removed " + gemType.name() + " stats from " + item.getType());
    }

    public void reapplyAllGemStats(ItemStack item) {
        if (!hasSocketData(item)) return;

        // This method is safe to call multiple times
        // It will remove old gem stats and reapply them fresh
        applyGemStats(item);
    }


    /**
     * Get debug info about an item's gem state
     * Useful for troubleshooting persistence issues
     */
    public String getGemDebugInfo(ItemStack item) {
        if (!hasSocketData(item)) {
            return "No socket data";
        }

        int socketCount = getSocketCount(item);
        List<GemType> gems = getInstalledGems(item);

        StringBuilder info = new StringBuilder();
        info.append("Sockets: ").append(socketCount).append(" | ");
        info.append("Gems: [");

        for (int i = 0; i < gems.size(); i++) {
            if (i > 0) info.append(", ");
            GemType gem = gems.get(i);
            info.append(gem != null ? gem.name() : "EMPTY");
        }

        info.append("]");
        return info.toString();
    }

    /**
     * Apply individual gem stats to item meta
     */
    private void applyGemToItem(ItemMeta meta, GemType gem, Material itemType) {
        double damageMultiplier = plugin.getConfig().getDouble("gem_system.stats.damage_multiplier", 1.0);
        double defenseMultiplier = plugin.getConfig().getDouble("gem_system.stats.defense_multiplier", 1.0);

        switch (gem) {
            // TIER 1 - DAMAGE GEMS
            case RUBY:
                addDamageAttribute(meta, 2.0 * damageMultiplier, itemType);
                break;
            case SAPPHIRE:
                addKnockbackAttribute(meta, 0.5);
                break;
            case EMERALD:
                addLuckAttribute(meta, 1);
                break;
            case TOPAZ:
                addMiningSpeedAttribute(meta, 0.10); // +10% mining speed
                break;

            // TIER 2 - ENHANCED GEMS
            case BLOOD_RUBY:
                addDamageAttribute(meta, 4.0 * damageMultiplier, itemType);
                addHealthAttribute(meta, 2.0);
                NamespacedKey bloodRubyKey = new NamespacedKey(plugin, "blood_ruby_lifesteal");
                meta.getPersistentDataContainer().set(bloodRubyKey, PersistentDataType.DOUBLE, 0.03);
                break;

            case OCEAN_SAPPHIRE:
                addArmorAttribute(meta, 2.0 * defenseMultiplier, itemType);
                addKnockbackResistance(meta, 0.1);
                break;
            case FOREST_EMERALD:
                addLuckAttribute(meta, 2);
                addSpeedAttribute(meta, 0.03);
                break;
            case SOLAR_TOPAZ:
                addDamageAttribute(meta, 3.0 * damageMultiplier, itemType);
                addMiningSpeedAttribute(meta, 0.20); // +20% mining speed
                break;

            // TIER 3 - LEGENDARY GEMS
            case DRAGON_HEART:
                addDamageAttribute(meta, 6.0 * damageMultiplier, itemType);
                addHealthAttribute(meta, 4.0);
                meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);

                // Store crit chance for GemEffectListener
                NamespacedKey critKey = new NamespacedKey(plugin, "crit_chance_gem");
                meta.getPersistentDataContainer().set(critKey, PersistentDataType.DOUBLE, 0.05);
                break;
            case WITHER_SOUL:
                addDamageAttribute(meta, 5.0 * damageMultiplier, itemType);
                // Store wither effect flag in PDC for listener to apply
                NamespacedKey witherKey = new NamespacedKey(plugin, "wither_soul_gem");
                meta.getPersistentDataContainer().set(witherKey, PersistentDataType.INTEGER, 1);
                break;
            case ENDER_CRYSTAL:
                addSpeedAttribute(meta, 0.08);
                // Store teleport flag for listener
                NamespacedKey enderKey = new NamespacedKey(plugin, "ender_crystal_gem");
                meta.getPersistentDataContainer().set(enderKey, PersistentDataType.INTEGER, 1);
                break;
            case PRISM_SHARD:
                addArmorAttribute(meta, 4.0 * defenseMultiplier, itemType);
                addKnockbackResistance(meta, 0.2);
                meta.addEnchant(Enchantment.PROTECTION, 2, true);
                addMiningSpeedAttribute(meta, 0.30); // +30% mining speed
                meta.addEnchant(Enchantment.FORTUNE, 3, true);
                break;
        }
    }

    /**
     * Add damage attribute modifier
     */
    private void addDamageAttribute(ItemMeta meta, double amount, Material itemType) {
        Attribute attribute = getAttackDamageAttribute();
        if (attribute == null) return;

        EquipmentSlot slot = getEquipmentSlot(itemType);
        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_damage_bonus",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                slot
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    private void addMiningSpeedAttribute(ItemMeta meta, double multiplier) {
        // Mining speed is applied via Efficiency enchant level
        // OR use attack speed attribute for tools
        // Note: Minecraft doesn't have a "mining speed" attribute directly

        // Best approach: Give Haste effect when holding the tool
        // This requires checking in PlayerItemHeldListener

        // Store mining speed bonus in PDC for listener to read
        NamespacedKey speedKey = new NamespacedKey(plugin, "mining_speed_bonus");
        meta.getPersistentDataContainer().set(speedKey, PersistentDataType.DOUBLE, multiplier);
    }

    /**
     * Add armor attribute modifier
     */
    private void addArmorAttribute(ItemMeta meta, double amount, Material itemType) {
        Attribute attribute = getArmorAttribute();
        if (attribute == null) return;

        EquipmentSlot slot = getEquipmentSlot(itemType);
        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_armor_bonus",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                slot
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Add speed attribute modifier
     */
    private void addSpeedAttribute(ItemMeta meta, double amount) {
        Attribute attribute = getMovementSpeedAttribute();
        if (attribute == null) return;

        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_speed_bonus",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Add health attribute modifier
     */
    private void addHealthAttribute(ItemMeta meta, double amount) {
        Attribute attribute = getMaxHealthAttribute();
        if (attribute == null) return;

        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_health_bonus",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Add knockback resistance
     */
    private void addKnockbackResistance(ItemMeta meta, double amount) {
        Attribute attribute = getKnockbackResistanceAttribute();
        if (attribute == null) return;

        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_knockback_resistance",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.CHEST
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Add knockback attribute
     */
    private void addKnockbackAttribute(ItemMeta meta, double amount) {
        Attribute attribute = getAttackKnockbackAttribute();
        if (attribute == null) return;

        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_knockback_bonus",
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Add luck attribute
     */
    private void addLuckAttribute(ItemMeta meta, int level) {
        Attribute attribute = getLuckAttribute();
        if (attribute == null) return;

        UUID uuid = UUID.randomUUID();

        AttributeModifier modifier = new AttributeModifier(
                uuid,
                "gem_luck_bonus",
                level,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
        );

        meta.addAttributeModifier(attribute, modifier);
    }

    /**
     * Get equipment slot based on item type
     */
    private EquipmentSlot getEquipmentSlot(Material type) {
        String name = type.name();
        if (name.endsWith("_HELMET")) return EquipmentSlot.HEAD;
        if (name.endsWith("_CHESTPLATE")) return EquipmentSlot.CHEST;
        if (name.endsWith("_LEGGINGS")) return EquipmentSlot.LEGS;
        if (name.endsWith("_BOOTS")) return EquipmentSlot.FEET;
        return EquipmentSlot.HAND;
    }

    /**
     * Version-safe attribute getters
     */
    private Attribute getAttackDamageAttribute() {
        try {
            return Attribute.valueOf("GENERIC_ATTACK_DAMAGE");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("ATTACK_DAMAGE");
        }
    }

    private Attribute getArmorAttribute() {
        try {
            return Attribute.valueOf("GENERIC_ARMOR");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("ARMOR");
        }
    }

    private Attribute getMovementSpeedAttribute() {
        try {
            return Attribute.valueOf("GENERIC_MOVEMENT_SPEED");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("MOVEMENT_SPEED");
        }
    }

    private Attribute getMaxHealthAttribute() {
        try {
            return Attribute.valueOf("GENERIC_MAX_HEALTH");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("MAX_HEALTH");
        }
    }

    private Attribute getKnockbackResistanceAttribute() {
        try {
            return Attribute.valueOf("GENERIC_KNOCKBACK_RESISTANCE");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("KNOCKBACK_RESISTANCE");
        }
    }

    private Attribute getAttackKnockbackAttribute() {
        try {
            return Attribute.valueOf("GENERIC_ATTACK_KNOCKBACK");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("ATTACK_KNOCKBACK");
        }
    }

    private Attribute getLuckAttribute() {
        try {
            return Attribute.valueOf("GENERIC_LUCK");
        } catch (IllegalArgumentException e) {
            return Attribute.valueOf("LUCK");
        }
    }
}
