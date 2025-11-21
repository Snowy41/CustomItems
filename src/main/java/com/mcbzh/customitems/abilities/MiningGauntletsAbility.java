package com.mcbzh.customitems.abilities;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

public class MiningGauntletsAbility implements Ability {

    private static final UUID REACH_MODIFIER_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");

    @Override
    public void execute(Player player, Event event) {
        // Apply Haste II effect
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.HASTE,
                40, // 2 seconds (20 ticks per second)
                1, // Haste II
                true,
                false,
                false
        ));

        // Apply reach distance boost
        applyReachBoost(player);
    }

    private void applyReachBoost(Player player) {
        try {
            // Try to get the block interaction range attribute (1.20.5+)
            AttributeInstance reachAttr = player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);

            if (reachAttr != null) {
                // Remove old modifier if exists
                reachAttr.getModifiers().stream()
                        .filter(mod -> mod.getUniqueId().equals(REACH_MODIFIER_UUID))
                        .findFirst()
                        .ifPresent(reachAttr::removeModifier);

                // Add +1 block reach
                AttributeModifier reachModifier = new AttributeModifier(
                        REACH_MODIFIER_UUID,
                        "mining_gauntlets_reach",
                        1.0,
                        AttributeModifier.Operation.ADD_NUMBER
                );
                reachAttr.addModifier(reachModifier);
            }
        } catch (Exception e) {
            // Attribute not available in this version, silently ignore
        }
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}
