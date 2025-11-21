// GemManager.java
package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class GemManager {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey gemKey;
    private final Map<String, ItemStack> gems;

    public GemManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.gemKey = new NamespacedKey(plugin, "gem_type");
        this.gems = new HashMap<>();
        registerGems();
    }

    private void registerGems() {
        for (GemType type : GemType.values()) {
            gems.put(type.name(), createGem(type));
        }
    }

    /**
     * Create a gem item
     */
    private ItemStack createGem(GemType type) {
        ItemStack item = new ItemStack(type.getMaterial());
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(type.getDisplayName() + " §7Gem");

        List<String> lore = new ArrayList<>();
        lore.add("§8" + type.getTierName() + " Gem");
        lore.add("");

        // Add description lines
        for (String line : type.getDescription().split("\n")) {
            lore.add(line);
        }

        lore.add("");
        lore.add("§7Insert into socketed items");
        lore.add("§7at a §eGemming Table");

        meta.setLore(lore);
        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        // Store gem type
        meta.getPersistentDataContainer().set(gemKey, PersistentDataType.STRING, type.name());

        item.setItemMeta(meta);
        return item;
    }

    /**
     * Get a gem by type
     */
    public ItemStack getGem(GemType type) {
        ItemStack gem = gems.get(type.name());
        return gem != null ? gem.clone() : null;
    }

    /**
     * Get a gem by name
     */
    public ItemStack getGem(String gemName) {
        try {
            GemType type = GemType.valueOf(gemName.toUpperCase());
            return getGem(type);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if an item is a gem
     */
    public boolean isGem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(gemKey, PersistentDataType.STRING);
    }

    /**
     * Get gem type from item
     */
    public GemType getGemType(ItemStack item) {
        if (!isGem(item)) return null;

        ItemMeta meta = item.getItemMeta();
        String typeName = meta.getPersistentDataContainer().get(gemKey, PersistentDataType.STRING);

        try {
            return GemType.valueOf(typeName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Get all gem types
     */
    public Set<String> getAllGemIds() {
        return gems.keySet();
    }
}