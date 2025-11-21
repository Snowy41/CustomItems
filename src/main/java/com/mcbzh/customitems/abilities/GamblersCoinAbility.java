package com.mcbzh.customitems.abilities;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Random;

public class GamblersCoinAbility implements Ability {

    private static final Random random = new Random();

    // Good effects pool
    private static final PotionEffectType[] GOOD_EFFECTS = {
            PotionEffectType.STRENGTH,
            PotionEffectType.SPEED,
            PotionEffectType.REGENERATION,
            PotionEffectType.RESISTANCE,
            PotionEffectType.FIRE_RESISTANCE,
            PotionEffectType.JUMP_BOOST
    };

    // Bad effects pool
    private static final PotionEffectType[] BAD_EFFECTS = {
            PotionEffectType.SLOWNESS,
            PotionEffectType.WEAKNESS,
            PotionEffectType.POISON,
            PotionEffectType.HUNGER,
            PotionEffectType.MINING_FATIGUE
    };

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

        // 50/50 chance
        boolean lucky = random.nextBoolean();

        if (lucky) {
            // Pick one random good effect
            PotionEffectType effect = GOOD_EFFECTS[random.nextInt(GOOD_EFFECTS.length)];
            int amplifier = random.nextInt(2); // Level I or II
            int duration = 600; // 30 seconds

            player.addPotionEffect(new PotionEffect(effect, duration, amplifier, false, true, true));

            // Visual feedback
            player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);

            String effectName = formatEffectName(effect.getName());
            String level = (amplifier == 0) ? "I" : "II";
            player.sendMessage("§a§l✓ §6Gambler's Coin §7- §aYou got lucky!");
            player.sendMessage("§a+ " + effectName + " " + level + " (30s)");

        } else {
            // Pick one random bad effect
            PotionEffectType effect = BAD_EFFECTS[random.nextInt(BAD_EFFECTS.length)];
            int amplifier = random.nextInt(2); // Level I or II
            int duration = 300; // 15 seconds

            player.addPotionEffect(new PotionEffect(effect, duration, amplifier, false, true, true));

            // Visual feedback
            player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.8f);

            String effectName = formatEffectName(effect.getName());
            String level = (amplifier == 0) ? "I" : "II";
            player.sendMessage("§c§l✘ §6Gambler's Coin §7- §cBad luck!");
            player.sendMessage("§c- " + effectName + " " + level + " (15s)");
        }

        interactEvent.setCancelled(true);
    }

    private String formatEffectName(String name) {
        // Convert SLOW_DIGGING to "Mining Fatigue", etc.
        if (name.equals("SLOW_DIGGING")) return "Mining Fatigue";

        String[] words = name.split("_");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 45000; // 45 seconds
    }
}
