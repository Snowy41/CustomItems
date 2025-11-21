package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerMoveListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final Map<UUID, Long> lastCheck = new HashMap<>();

    public PlayerMoveListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // Throttle checks to every 10 ticks (500ms)
        long now = System.currentTimeMillis();
        if (lastCheck.containsKey(uuid) && now - lastCheck.get(uuid) < 500) {
            return;
        }
        lastCheck.put(uuid, now);

        // Check for lily pad sandals
        if (plugin.getItemManager().isCustomItem(player.getInventory().getBoots(), "lily_pad_sandals")) {
            Ability ability = plugin.getAbilityManager().getAbility("lily_pad_sandals");
            if (ability != null) {
                ability.execute(player, event);
            }
        }

        // Check for tier 2 talismans in BOTH main hand and offhand
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

        // Phantom membrane glider
        if (plugin.getItemManager().isCustomItem(mainHand, "phantom_membrane_glider") ||
                plugin.getItemManager().isCustomItem(offHand, "phantom_membrane_glider")) {
            Ability ability = plugin.getAbilityManager().getAbility("phantom_membrane_glider");
            if (ability != null) {
                ability.execute(player, event);
            }
        }

        // Fire resist charm
        if (plugin.getItemManager().isCustomItem(mainHand, "fire_resist_charm") ||
                plugin.getItemManager().isCustomItem(offHand, "fire_resist_charm")) {
            Ability ability = plugin.getAbilityManager().getAbility("fire_resist_charm");
            if (ability != null) {
                ability.execute(player, event);
            }
        }
    }
}
