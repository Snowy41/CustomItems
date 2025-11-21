package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class CustomEnchantmentManager {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey enchantmentKey;

    public CustomEnchantmentManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.enchantmentKey = new NamespacedKey(plugin, "custom_enchantments");
    }

    /**
     * Add a custom enchantment to an item
     * IMPORTANT: Strips "_book" suffix if present for storage
     */
    public boolean addEnchantment(ItemStack item, String enchantmentId) {
        if (item == null) {
            plugin.getLogger().warning("[CustomEnchantments] Cannot add enchantment - item is null");
            return false;
        }

        if (!item.hasItemMeta()) {
            plugin.getLogger().warning("[CustomEnchantments] Cannot add enchantment - item has no metadata");
            return false;
        }

        ItemMeta meta = item.getItemMeta();

        // Strip "_book" suffix for storage (normalize the ID)
        String normalizedId = enchantmentId.replace("_book", "");;

        List<String> enchants = getEnchantments(item);

        // Check if already has this enchantment
        if (enchants.contains(normalizedId)) {
            plugin.getLogger().info("[CustomEnchantments] Item already has enchantment: " + normalizedId);
            return false;
        }

        enchants.add(normalizedId);
        String storedValue = String.join(",", enchants);


        meta.getPersistentDataContainer().set(enchantmentKey, PersistentDataType.STRING, storedValue);


        boolean setMetaSuccess = item.setItemMeta(meta);

        // Verify it was stored
        String verification = item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(enchantmentKey, PersistentDataType.STRING, "VERIFICATION_FAILED");

        // Update lore to show the enchantment
        updateEnchantmentLore(item, enchants);

        return true;
    }

    /**
     * Get all custom enchantments on an item
     * Returns normalized IDs (without "_book" suffix)
     */
    public List<String> getEnchantments(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return new ArrayList<>();

        ItemMeta meta = item.getItemMeta();
        String enchants = meta.getPersistentDataContainer()
                .getOrDefault(enchantmentKey, PersistentDataType.STRING, "");

        if (enchants.isEmpty()) return new ArrayList<>();

        return new ArrayList<>(Arrays.asList(enchants.split(",")));
    }

    /**
     * Check if an item has a specific enchantment
     * Accepts both "_book" and non-"_book" versions
     */
    public boolean hasEnchantment(ItemStack item, String enchantmentId) {
        String normalizedId = enchantmentId.replace("_book", "");
        boolean result = getEnchantments(item).contains(normalizedId);

        return result;
    }

    /**
     * Remove an enchantment from an item
     */
    public boolean removeEnchantment(ItemStack item, String enchantmentId) {
        if (item == null || !item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();
        String normalizedId = enchantmentId.replace("_book", "");
        List<String> enchants = getEnchantments(item);

        if (!enchants.remove(normalizedId)) {
            return false;
        }

        if (enchants.isEmpty()) {
            meta.getPersistentDataContainer().remove(enchantmentKey);
        } else {
            meta.getPersistentDataContainer().set(enchantmentKey, PersistentDataType.STRING,
                    String.join(",", enchants));
        }

        item.setItemMeta(meta);

        // Update lore
        updateEnchantmentLore(item, enchants);

        return true;
    }

    /**
     * Update the item's lore to show active enchantments
     */
    private void updateEnchantmentLore(ItemStack item, List<String> enchants) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();

        // Remove old enchantment lore
        lore.removeIf(line -> line.startsWith("§d§lActive Enchantments:") ||
                line.startsWith("§7 • ") ||
                line.equals(""));

        // Add new enchantment lore if there are any
        if (!enchants.isEmpty()) {
            lore.add("");
            lore.add("§d§lActive Enchantments:");

            for (String enchant : enchants) {
                String displayName = getEnchantmentDisplayName(enchant);
                lore.add("§7 • " + displayName);
            }
        }

        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    /**
     * Get display name for an enchantment
     */
    private String getEnchantmentDisplayName(String enchantmentId) {
        switch (enchantmentId) {
            case "frost_aspect":
                return "§bFrost Aspect";
            case "berserker":
                return "§cBerserker";
            case "featherweight":
                return "§fFeatherweight";
            case "execute":
                return "§4Execute";
            case "critical_strike":
                return "§6Critical Strike";
            case "poison_aspect":
                return "§aPoison Aspect";
            case "wither_touch":
                return "§8Wither Touch";
            case "lifesteal":
                return "§4Lifesteal";
            case "armor_shred":
                return "§eArmor Shred";
            case "bleeding_edge":
                return "§cBleeding Edge";
            case "regeneration":
                return "§2Regeneration";
            case "stone_skin":
                return "§8Stone Skin";
            case "evasion":
                return "§7Evasion";
            case "last_stand":
                return "§eLast Stand";
            case "counter_strike":
                return "§6Counter Strike";
            case "advanced_looting":
                return "§6§l✦ Advanced Looting";
            case "advanced_efficiency":
                return "§3§l⚡ Advanced Efficiency";
            case "advanced_sharpness":
                return "§4§l⚔ Advanced Sharpness";


            default:
                return "§7Unknown Enchantment";
        }
    }
}