package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.managers.CustomEnchantmentManager;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.function.Predicate;

public class AnvilListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final CustomEnchantmentManager enchantmentManager;
    private final NamespacedKey customItemKey;

    // Map of enchantment book ID to their properties
    private final Map<String, EnchantmentBookData> enchantmentBooks;

    public AnvilListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.enchantmentManager = new CustomEnchantmentManager(plugin);
        this.customItemKey = new NamespacedKey(plugin, "custom_item");
        this.enchantmentBooks = new HashMap<>();

        registerEnchantmentBooks();
    }

    private void registerEnchantmentBooks() {

        enchantmentBooks.put("lifesteal_book", new EnchantmentBookData(
                "§4§l❤ Lifesteal ❤",
                "§7Drain 25% of damage as health!",
                70,
                item -> item.getType().name().endsWith("_SWORD") ||
                        item.getType().name().endsWith("_AXE"),
                null
        ));

        enchantmentBooks.put("armor_shred_book", new EnchantmentBookData(
                "§e§l⚔ Armor Shred ⚔",
                "§7Reduces enemy armor by 25%!",
                80,
                item -> item.getType().name().endsWith("_AXE"),
                null
        ));

        enchantmentBooks.put("bleeding_edge_book", new EnchantmentBookData(
                "§c§l🩸 Bleeding Edge 🩸",
                "§7Make them bleed!",
                75,
                item -> item.getType().name().endsWith("_SWORD"),
                null
        ));

        enchantmentBooks.put("regeneration_book", new EnchantmentBookData(
                "§2§l💚 Regeneration 💚",
                "§7Constant healing over time!",
                60,
                item -> item.getType().name().endsWith("_CHESTPLATE"),
                null
        ));

        enchantmentBooks.put("stone_skin_book", new EnchantmentBookData(
                "§8§l🛡 Stone Skin 🛡",
                "§7Reduces all damage by 15%!",
                70,
                item -> item.getType().name().endsWith("_CHESTPLATE"),
                null
        ));

        enchantmentBooks.put("evasion_book", new EnchantmentBookData(
                "§7§l💨 Evasion 💨",
                "§712% chance to dodge attacks!",
                65,
                item -> item.getType().name().endsWith("_LEGGINGS"),
                null
        ));

        enchantmentBooks.put("last_stand_book", new EnchantmentBookData(
                "§e§l⚡ Last Stand ⚡",
                "§7Rise from near-death!",
                100,
                item -> item.getType().name().endsWith("_CHESTPLATE"),
                null
        ));

        enchantmentBooks.put("counter_strike_book", new EnchantmentBookData(
                "§6§l⚔ Counter Strike ⚔",
                "§7Gain Strength when hit!",
                70,
                item -> item.getType().name().endsWith("_CHESTPLATE"),
                null
        ));

        // Unbreakable Book
        enchantmentBooks.put("unbreakable_book", new EnchantmentBookData(
                "§d§l✦ Eternal Durability ✦",
                "§7This item will never break!",
                50,
                item -> true, // Works on everything
                (meta, enchId) -> meta.setUnbreakable(true)
        ));

        // Frost Aspect
        enchantmentBooks.put("frost_aspect_book", new EnchantmentBookData(
                "§b§l❄ Frost Aspect ❄",
                "§7Freezes enemies on hit!",
                60,
                item -> item.getType().name().endsWith("_SWORD"),
                null
        ));

        // Berserker
        enchantmentBooks.put("berserker_book", new EnchantmentBookData(
                "§4§l⚔ Berserker ⚔",
                "§7Stronger when low HP!",
                70,
                item -> item.getType().name().endsWith("_SWORD") ||
                        item.getType().name().endsWith("_AXE"),
                null
        ));

        // Featherweight
        enchantmentBooks.put("featherweight_book", new EnchantmentBookData(
                "§f§l🪶 Featherweight 🪶",
                "§7No fall damage + Jump Boost!",
                50,
                item -> item.getType().name().endsWith("_BOOTS"),
                null
        ));

        // Execute
        enchantmentBooks.put("execute_book", new EnchantmentBookData(
                "§4§l💀 Execute 💀",
                "§7Instant kill low-HP enemies!",
                100,
                item -> item.getType().name().endsWith("_SWORD") ||
                        item.getType().name().endsWith("_AXE"),
                null
        ));

        // Critical Strike
        enchantmentBooks.put("critical_strike_book", new EnchantmentBookData(
                "§6§l⚡ Critical Strike ⚡",
                "§720% chance for 2.5x damage!",
                70,
                item -> item.getType().name().endsWith("_SWORD") ||
                        item.getType().name().endsWith("_AXE"),
                null
        ));

        // Poison Aspect
        enchantmentBooks.put("poison_aspect_book", new EnchantmentBookData(
                "§a§l☠ Poison Aspect ☠",
                "§7Inflicts deadly poison!",
                60,
                item -> item.getType().name().endsWith("_SWORD"),
                null
        ));

        // Wither Touch
        enchantmentBooks.put("wither_touch_book", new EnchantmentBookData(
                "§8§l💀 Wither Touch 💀",
                "§7Decay enemies with dark magic!",
                70,
                item -> item.getType().name().endsWith("_SWORD"),
                null
        ));
        // Advanced Looting
        enchantmentBooks.put("advanced_looting_book", new EnchantmentBookData(
                "§6§l✦ Advanced Looting ✦",
                "§7Ultimate treasure hunter! §c(LEGENDARY)",
                25,
                item -> item.getType().name().endsWith("_SWORD"),
                null
        ));

        // Advanced Efficiency
        enchantmentBooks.put("advanced_efficiency_book", new EnchantmentBookData(
                "§3§l⚡ Advanced Efficiency ⚡",
                "§7Break blocks at lightning speed! §c(LEGENDARY)",
                25,
                item -> item.getType().name().endsWith("_PICKAXE") ||
                        item.getType().name().endsWith("_AXE") ||
                        item.getType().name().endsWith("_SHOVEL"),
                null
        ));

        // Advanced Sharpness
        enchantmentBooks.put("advanced_sharpness_book", new EnchantmentBookData(
                "§4§l⚔ Advanced Sharpness ⚔",
                "§7Devastating damage! §c(LEGENDARY)",
                25,
                item -> item.getType().name().endsWith("_SWORD") ||
                        item.getType().name().endsWith("_AXE"),
                null
        ));
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();
        ItemStack firstItem = inventory.getItem(0);
        ItemStack secondItem = inventory.getItem(1);
        AnvilView view = event.getView();

        if (firstItem == null || secondItem == null) {
            return;
        }

        // Check if second item is a custom enchantment book
        String bookId = plugin.getItemManager().getCustomItemId(secondItem);
        if (bookId == null || !enchantmentBooks.containsKey(bookId)) {
            return;
        }

        EnchantmentBookData bookData = enchantmentBooks.get(bookId);

        // Check if first item is a valid target
        if (!bookData.isValidTarget.test(firstItem)) {
            return;
        }

        // ===== ENCHANTMENT LIMIT CHECKS =====

        // Get current enchantments on the item
        List<String> currentEnchants = enchantmentManager.getEnchantments(firstItem);

        // Check if already has this exact enchantment
        String normalizedBookId = bookId.replace("_book", "");
        if (currentEnchants.contains(normalizedBookId)) {
            // Block it - already has this enchantment
            event.setResult(null);

            // Send message to player
            if (view.getPlayer() instanceof Player) {
                Player player = (Player) view.getPlayer();
                player.sendMessage("§c§l✘ This item already has that enchantment!");
            }
            return;
        }

        // **NEW: Check if this enchantment is exempt from the cap**
        boolean isExemptFromCap = isExemptFromEnchantmentCap(normalizedBookId);

        if (!isExemptFromCap) {
            // Only enforce limits for non-exempt enchantments
            int maxEnchants = getMaxEnchantments(firstItem);

            // Count only non-exempt enchantments
            int nonExemptCount = 0;
            for (String enchant : currentEnchants) {
                if (!isExemptFromEnchantmentCap(enchant)) {
                    nonExemptCount++;
                }
            }

            // Check if adding this enchantment would exceed the limit
            if (nonExemptCount >= maxEnchants) {
                // Block it - too many enchantments
                event.setResult(null);

                // Send message to player
                if (view.getPlayer() instanceof Player) {
                    Player player = (Player) view.getPlayer();
                    player.sendMessage("§c§l✘ This item has reached its enchantment limit!");
                    player.sendMessage("§7Maximum custom enchantments: §e" + maxEnchants);
                    player.sendMessage("§7Current enchantments: §e" + nonExemptCount + "/" + maxEnchants);

                    // Count exempt enchants
                    int exemptCount = currentEnchants.size() - nonExemptCount;
                    if (exemptCount > 0) {
                        player.sendMessage("§7(+§a" + exemptCount + " §7legendary enchantments)");
                    }
                }
                return;
            }
        }

        // All checks passed - create the result item
        ItemStack result = firstItem.clone();
        ItemMeta meta = result.getItemMeta();

        if (meta == null) {
            return;
        }

        // Apply lore changes FIRST, before adding enchantment
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        } else {
            lore = new ArrayList<>(lore);
        }

        lore.add("");
        lore.add(bookData.displayName);
        lore.add(bookData.description);

        // Add enchantment counter to lore
        int maxEnchants = getMaxEnchantments(firstItem);
        int nonExemptTotal = 0;
        int exemptTotal = 0;

        for (String enchant : currentEnchants) {
            if (isExemptFromEnchantmentCap(enchant)) {
                exemptTotal++;
            } else {
                nonExemptTotal++;
            }
        }

        // Add 1 to the appropriate counter
        if (isExemptFromCap) {
            exemptTotal++;
            lore.add("§8§o(+§a1 §8legendary enchantment)");
        } else {
            nonExemptTotal++;
            lore.add("§8§o(" + nonExemptTotal + "/" + maxEnchants + " custom enchants)");
        }

        meta.setLore(lore);

        // Apply special metadata changes if any (like unbreakable)
        if (bookData.metaModifier != null) {
            bookData.metaModifier.accept(meta, bookId);
        }

        // Set the meta FIRST
        result.setItemMeta(meta);

        // Now add the enchantment AFTER setItemMeta
        enchantmentManager.addEnchantment(result, bookId);

        event.setResult(result);

        // Set repair cost (experience cost)
        view.setRepairCost(bookData.xpCost);
    }

    /**
     * Check if an enchantment is exempt from the enchantment cap
     * Advanced enchantments (Legendary tier) are exempt
     */
    private boolean isExemptFromEnchantmentCap(String enchantmentId) {
        // Normalize the ID (remove _book suffix if present)
        String normalized = enchantmentId.replace("_book", "");

        // List of enchantments that DON'T count toward the cap
        return normalized.equals("advanced_looting") ||
                normalized.equals("advanced_efficiency") ||
                normalized.equals("advanced_sharpness");
    }

    /**
     * Determine maximum enchantments allowed based on item type
     * Reads from config, defaults: Armor = 1, Weapons/Tools = 2
     */
    private int getMaxEnchantments(ItemStack item) {
        String typeName = item.getType().name();

        // Check if it's armor
        if (typeName.endsWith("_HELMET") ||
                typeName.endsWith("_CHESTPLATE") ||
                typeName.endsWith("_LEGGINGS") ||
                typeName.endsWith("_BOOTS")) {
            return plugin.getConfig().getInt("enchantments.max_enchants_armor", 1);
        }

        // Check if it's a weapon or tool
        if (typeName.endsWith("_SWORD") ||
                typeName.endsWith("_AXE") ||
                typeName.endsWith("_PICKAXE") ||
                typeName.endsWith("_SHOVEL") ||
                typeName.endsWith("_HOE") ||
                typeName.equals("TRIDENT") ||
                typeName.equals("MACE") ||
                typeName.equals("BOW") ||
                typeName.equals("CROSSBOW")) {
            return plugin.getConfig().getInt("enchantments.max_enchants_weapons", 2);
        }

        // Default fallback - shouldn't normally reach here
        return plugin.getConfig().getInt("enchantments.max_enchants_default", 1);
    }

    public CustomEnchantmentManager getEnchantmentManager() {
        return enchantmentManager;
    }

    /**
     * Inner class to store enchantment book data
     */
    private static class EnchantmentBookData {
        final String displayName;
        final String description;
        final int xpCost;
        final Predicate<ItemStack> isValidTarget;
        final java.util.function.BiConsumer<ItemMeta, String> metaModifier;

        EnchantmentBookData(String displayName, String description, int xpCost,
                            Predicate<ItemStack> isValidTarget,
                            java.util.function.BiConsumer<ItemMeta, String> metaModifier) {
            this.displayName = displayName;
            this.description = description;
            this.xpCost = xpCost;
            this.isValidTarget = isValidTarget;
            this.metaModifier = metaModifier;
        }
    }
}