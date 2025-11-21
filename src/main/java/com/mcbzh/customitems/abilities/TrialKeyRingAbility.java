package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;

public class TrialKeyRingAbility implements Ability {

    public static final String GUI_TITLE = "§e§lTrial Key Ring";
    private static final int GUI_SIZE = 27;
    private static final int INFO_SLOT = 26;
    private static final String STORED_KEYS_KEY = "stored_keys";

    @Override
    public void execute(Player player, Event event) {
        // Open GUI for managing trial keys
        openKeyRingGUI(player);
    }

    private void openKeyRingGUI(Player player) {
        ItemStack keyRing = player.getInventory().getItemInMainHand();

        if (!CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(keyRing, "trial_key_ring")) {
            keyRing = player.getInventory().getItemInOffHand();
        }

        if (!CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(keyRing, "trial_key_ring")) {
            return;
        }

        int maxKeys = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.trial_key_ring.max_keys", 27);

        Inventory gui = Bukkit.createInventory(null, GUI_SIZE, GUI_TITLE);

        refreshGui(gui, keyRing, maxKeys);

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);

        // Store reference for inventory click handler
        CustomItemsPlugin.getInstance().getAbilityManager()
                .setPlayerData(player, "key_ring_item", keyRing);
    }

    public void refreshGui(Inventory gui, ItemStack keyRing, int maxKeys) {
        // Clear inventory
        for (int i = 0; i < GUI_SIZE; i++) {
            gui.setItem(i, null);
        }

        Map<Material, Integer> stored = loadStoredKeys(keyRing);

        int slot = 0;
        for (Map.Entry<Material, Integer> entry : stored.entrySet()) {
            if (slot >= maxKeys) break;
            Material type = entry.getKey();
            int remaining = entry.getValue();

            while (remaining > 0 && slot < maxKeys) {
                int amount = Math.min(remaining, type.getMaxStackSize());
                gui.setItem(slot++, new ItemStack(type, amount));
                remaining -= amount;
            }
        }

        gui.setItem(INFO_SLOT, buildInfoItem(keyRing, maxKeys));
    }

    public Map<Material, Integer> loadStoredKeys(ItemStack keyRing) {
        Map<Material, Integer> stored = new LinkedHashMap<>();
        ItemMeta meta = keyRing.getItemMeta();
        if (meta == null) return stored;

        PersistentDataContainer container = meta.getPersistentDataContainer();
        String storedData = container.get(getStoredKeysKey(), PersistentDataType.STRING);

        if (storedData == null || storedData.isEmpty()) {
            return stored;
        }

        String[] keyPairs = storedData.split(",");
        for (String pair : keyPairs) {
            String[] parts = pair.split(":");
            if (parts.length == 2) {
                try {
                    Material material = Material.valueOf(parts[0]);
                    int amount = Integer.parseInt(parts[1]);
                    if (amount > 0) {
                        stored.put(material, amount);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Skip invalid entries
                }
            }
        }

        return stored;
    }

    public void saveStoredKeys(ItemStack keyRing, Map<Material, Integer> stored) {
        ItemMeta meta = keyRing.getItemMeta();
        if (meta == null) return;

        PersistentDataContainer container = meta.getPersistentDataContainer();

        // Clean zero or negative
        stored.entrySet().removeIf(entry -> entry.getValue() == null || entry.getValue() <= 0);

        String serialized = stored.entrySet().stream()
                .map(entry -> entry.getKey().name() + ":" + entry.getValue())
                .collect(Collectors.joining(","));

        if (serialized.isEmpty()) {
            container.remove(getStoredKeysKey());
        } else {
            container.set(getStoredKeysKey(), PersistentDataType.STRING, serialized);
        }

        updateLore(meta, stored.values().stream().mapToInt(Integer::intValue).sum());
        keyRing.setItemMeta(meta);
    }

    public int countStoredKeys(ItemStack keyRing) {
        return loadStoredKeys(keyRing).values().stream().mapToInt(Integer::intValue).sum();
    }

    public static boolean isSupportedKey(Material material) {
        return material == Material.TRIAL_KEY || material == Material.OMINOUS_TRIAL_KEY;
    }

    @Override
    public long getCooldown() {
        return 0;
    }

    private NamespacedKey getStoredKeysKey() {
        return new NamespacedKey(CustomItemsPlugin.getInstance(), STORED_KEYS_KEY);
    }

    private ItemStack buildInfoItem(ItemStack keyRing, int maxKeys) {
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta == null) {
            return info;
        }

        infoMeta.setDisplayName("§e§lKey Ring Info");
        List<String> lore = new ArrayList<>();
        lore.add("§7Left-click keys to withdraw");
        lore.add("§7Right-click empty slot with keys");
        lore.add("§7to deposit them");
        lore.add("");
        lore.add("§7Capacity: §e" + countStoredKeys(keyRing) + "/" + maxKeys);
        infoMeta.setLore(lore);
        info.setItemMeta(infoMeta);
        return info;
    }

    private void updateLore(ItemMeta meta, int storedTotal) {
        List<String> lore = meta.hasLore() ? new ArrayList<>(Objects.requireNonNull(meta.getLore())) : new ArrayList<>();
        boolean updated = false;

        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);
            if (line.contains("Stored keys")) {
                lore.set(i, "§7Stored keys: §e" + storedTotal);
                updated = true;
                break;
            }
        }

        if (!updated) {
            if (lore.size() < 3) {
                while (lore.size() < 2) {
                    lore.add("");
                }
                lore.add("§7Stored keys: §e" + storedTotal);
            } else {
                lore.add(2, "§7Stored keys: §e" + storedTotal);
            }
        }

        meta.setLore(lore);
    }
}