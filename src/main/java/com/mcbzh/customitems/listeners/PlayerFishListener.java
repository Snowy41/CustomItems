package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerFishListener implements Listener {

    private final CustomItemsPlugin plugin;

    public PlayerFishListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null) {
            return;
        }

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        // Handle grappling hooks (normal and crimson)
        if (itemId.equals("grappling_hook") || itemId.equals("crimson_grappling_hook")) {
            handleGrapplingHook(player, event, itemId);
            return;
        }

        // Handle Neptune's Rod
        if (itemId.equals("neptunes_rod")) {
            handleNeptunesRod(player, event);
            return;
        }
    }

    private void handleGrapplingHook(Player player, PlayerFishEvent event, String itemId) {
        // Check cooldown BEFORE allowing any use
        if (plugin.getAbilityManager().hasCooldown(player, itemId)) {
            event.setCancelled(true);
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, itemId) / 1000;
            player.sendMessage("§cGrappling Hook is on cooldown: " + remaining + " seconds remaining!");

            ItemStack item = player.getInventory().getItemInMainHand();
            player.setCooldown(item.getType(), (int) (plugin.getAbilityManager().getRemainingCooldown(player, itemId) / 50));
            return;
        }

        // Only process REEL_IN state for actual pulling
        if (event.getState() != PlayerFishEvent.State.REEL_IN) {
            return;
        }

        // Check permission
        if (!player.hasPermission("customitems.use." + itemId)) {
            event.setCancelled(true);
            player.sendMessage("§cYou don't have permission to use this item!");
            return;
        }

        // Execute ability
        Ability ability = plugin.getAbilityManager().getAbility(itemId);
        if (ability == null) return;

        if (!ability.canUse(player)) return;

        ability.execute(player, event);

        if (ability.getCooldown() > 0) {
            plugin.getAbilityManager().setCooldown(player, itemId, ability.getCooldown());
            ItemStack item = player.getInventory().getItemInMainHand();
            player.setCooldown(item.getType(), (int) (ability.getCooldown() / 50));
        }
    }

    private void handleNeptunesRod(Player player, PlayerFishEvent event) {
        // Check permission
        if (!player.hasPermission("customitems.use.neptunes_rod")) {
            return;
        }

        // Execute ability (handles double fish chance)
        Ability ability = plugin.getAbilityManager().getAbility("neptunes_rod");
        if (ability != null && ability.canUse(player)) {
            ability.execute(player, event);
        }

        // The fishing speed boost is handled by enchantments on the rod itself (Lure V)
    }
}
