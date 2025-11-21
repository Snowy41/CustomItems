package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.TrialKeyRingAbility;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class TrialKeyRingListener implements Listener {

    private final CustomItemsPlugin plugin;

    public TrialKeyRingListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(TrialKeyRingAbility.GUI_TITLE)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        TrialKeyRingAbility ability = (TrialKeyRingAbility) plugin.getAbilityManager().getAbility("trial_key_ring");
        if (ability == null) {
            return;
        }

        ItemStack keyRing = getActiveKeyRing(player);
        if (keyRing == null) {
            player.closeInventory();
            return;
        }

        Inventory gui = event.getInventory();
        int maxKeys = plugin.getConfig().getInt("items.trial_key_ring.max_keys", 27);
        Map<Material, Integer> storedKeys = new HashMap<>(ability.loadStoredKeys(keyRing));

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();
        ClickType click = event.getClick();

        if (click.isLeftClick() && current != null && TrialKeyRingAbility.isSupportedKey(current.getType())) {
            int amount = current.getAmount();
            Material type = current.getType();
            int storedAmount = storedKeys.getOrDefault(type, 0);
            if (storedAmount <= 0) {
                return;
            }

            int toWithdraw = Math.min(amount, storedAmount);
            storedAmount -= toWithdraw;
            if (storedAmount <= 0) {
                storedKeys.remove(type);
            } else {
                storedKeys.put(type, storedAmount);
            }

            ability.saveStoredKeys(keyRing, storedKeys);
            ability.refreshGui(gui, keyRing, maxKeys);

            ItemStack withdrawn = new ItemStack(type, toWithdraw);
            HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(withdrawn);
            leftovers.values().forEach(item ->
                    player.getWorld().dropItemNaturally(player.getLocation(), item)
            );

            player.playSound(player.getLocation(), Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f, 1.2f);
            player.updateInventory();
            return;
        }

        if (click == ClickType.RIGHT && (current == null || current.getType() == Material.AIR)
                && cursor != null && TrialKeyRingAbility.isSupportedKey(cursor.getType())) {
            int totalStored = storedKeys.values().stream().mapToInt(Integer::intValue).sum();
            int available = Math.max(0, maxKeys - totalStored);
            if (available <= 0) {
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.4f, 0.5f);
                player.sendMessage("§cYour key ring is full!");
                return;
            }

            int toStore = Math.min(cursor.getAmount(), available);
            storedKeys.put(cursor.getType(),
                    storedKeys.getOrDefault(cursor.getType(), 0) + toStore);

            ability.saveStoredKeys(keyRing, storedKeys);
            ability.refreshGui(gui, keyRing, maxKeys);

            ItemStack newCursor = cursor.clone();
            newCursor.setAmount(cursor.getAmount() - toStore);
            event.getView().setCursor(newCursor.getAmount() > 0 ? newCursor : null);

            player.playSound(player.getLocation(), Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f, 1.6f);
            player.updateInventory();
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().equals(TrialKeyRingAbility.GUI_TITLE)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!event.getView().getTitle().equals(TrialKeyRingAbility.GUI_TITLE)) {
            return;
        }

        if (event.getPlayer() instanceof Player player) {
            plugin.getAbilityManager().getPlayerData(player).remove("key_ring_item");
        }
    }

    private ItemStack getActiveKeyRing(Player player) {
        Object stored = plugin.getAbilityManager().getPlayerData(player, "key_ring_item");
        if (!(stored instanceof ItemStack)) {
            return null;
        }

        ItemStack keyRing = (ItemStack) stored;
        if (!CustomItemsPlugin.getInstance().getItemManager().isCustomItem(keyRing, "trial_key_ring")) {
            return null;
        }

        // Ensure the player still has the same item equipped
        if (!player.getInventory().getItemInMainHand().equals(keyRing)
                && !player.getInventory().getItemInOffHand().equals(keyRing)) {
            return null;
        }

        return keyRing;
    }
}

