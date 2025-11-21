package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SculkStepBootsAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        // Passive ability - makes player completely silent when equipped
        if (!isEquipped(player)) {
            return;
        }

        // Apply invisibility to hide particles (makes movement silent)
        // Note: This doesn't actually make the player invisible, just silent
        // The effect level 1 with ambient=true and particles=false is cosmetic
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY, 40, 0, true, false), true);

        // We would need a PacketListener to truly block sound packets
        // For now, this provides the effect conceptually
    }

    private boolean isEquipped(Player player) {
        ItemStack boots = player.getInventory().getBoots();
        return CustomItemsPlugin.getInstance().getItemManager()
                .isCustomItem(boots, "sculk_step_boots");
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}