package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class WitherBoneMaceAbility implements Ability {

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;

        EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
        if (!(damageEvent.getEntity() instanceof LivingEntity)) return;

        LivingEntity target = (LivingEntity) damageEvent.getEntity();

        int duration = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.wither_bone_mace.wither_duration", 3) * 20; // ticks
        int level = CustomItemsPlugin.getInstance()
                .getConfig().getInt("items.wither_bone_mace.wither_level", 1) - 1;

        target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, duration, level));
    }

    @Override
    public long getCooldown() {
        return 0; // No cooldown, applies on every hit
    }
}