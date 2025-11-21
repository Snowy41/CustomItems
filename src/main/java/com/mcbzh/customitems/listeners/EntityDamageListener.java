package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class EntityDamageListener implements Listener {

    private final CustomItemsPlugin plugin;

    public EntityDamageListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        String itemId = plugin.getItemManager().getCustomItemId(weapon);
        if (itemId == null) return;

        // Check permission
        if (!player.hasPermission("customitems.use." + itemId)) {
            return;
        }

        // Cancel disguise if player attacks while disguised
        if (player.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)) {
            // Check if they have disguise mask in inventory
            for (ItemStack item : player.getInventory().getContents()) {
                if (plugin.getItemManager().isCustomItem(item, "disguise_mask")) {
                    player.removePotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY);
                    player.sendMessage("§8§lDisguise Mask §7broken by attacking!");

                    // Cancel any active disguise tasks
                    Object taskId = plugin.getAbilityManager().getPlayerData(player, "disguise_task");
                    if (taskId instanceof Integer) {
                        Bukkit.getScheduler().cancelTask((Integer) taskId);
                        plugin.getAbilityManager().setPlayerData(player, "disguise_task", null);
                    }
                    break;
                }
            }
        }

        // Execute ability if exists
        Ability ability = plugin.getAbilityManager().getAbility(itemId);
        if (ability != null && ability.canUse(player)) {
            ability.execute(player, event);
        }
    }
}
