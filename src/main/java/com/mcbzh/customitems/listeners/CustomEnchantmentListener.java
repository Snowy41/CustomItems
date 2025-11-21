package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.managers.CustomEnchantmentManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;
import java.util.List;


public class CustomEnchantmentListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final CustomEnchantmentManager enchantmentManager;
    private final Random random = new Random();

    // Tracking for enchantment effects
    private final Map<UUID, Long> lastStandCooldowns = new HashMap<>();
    private final Map<UUID, Integer> armorShredStacks = new HashMap<>();
    private final Map<UUID, Long> armorShredExpiry = new HashMap<>();
    private final Map<UUID, Long> lastDamageTaken = new HashMap<>();
    private final Set<UUID> bleedingEntities = new HashSet<>();

    public CustomEnchantmentListener(CustomItemsPlugin plugin, CustomEnchantmentManager enchantmentManager) {
        this.plugin = plugin;
        this.enchantmentManager = enchantmentManager;
        plugin.getLogger().info("[CustomEnchantments] Listener initialized!");
    }

    // ==================== COMBAT ENCHANTMENTS (ATTACKER) ====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Handle attacker enchantments
        if (event.getDamager() instanceof Player) {
            handleAttackerEnchantments(event);
            handleAttackerGems(event); // ← ADD THIS
        }

        // Handle victim armor enchantments
        if (event.getEntity() instanceof Player) {
            handleVictimEnchantments(event);
            handleVictimGems(event); // ← ADD THIS
        }
    }

    public CustomEnchantmentManager getEnchantmentManager() { return enchantmentManager; }

    private void handleAttackerEnchantments(EntityDamageByEntityEvent event) {
        Player attacker = (Player) event.getDamager();
        if (!(event.getEntity() instanceof LivingEntity)) return;

        LivingEntity victim = (LivingEntity) event.getEntity();
        ItemStack weapon = attacker.getInventory().getItemInMainHand();

        if (weapon == null || !weapon.hasItemMeta()) return;

        List<String> enchants = enchantmentManager.getEnchantments(weapon);
        if (enchants.isEmpty()) return;

        double damage = event.getDamage();
        boolean executeTriggered = false;

        // Process each enchantment
        for (String enchantId : enchants) {
            String configKey = getConfigKey(enchantId);
            boolean enabled = plugin.getConfig().getBoolean("enchantments." + configKey + ".enabled", true);

            if (!enabled) continue;

            switch (enchantId) {
                case "frost_aspect":
                    handleFrostAspect(attacker, victim);
                    break;

                case "poison_aspect":
                    handlePoisonAspect(attacker, victim);
                    break;

                case "wither_touch":
                    handleWitherTouch(attacker, victim);
                    break;

                case "critical_strike":
                    double critResult = handleCriticalStrike(attacker, victim, damage);
                    if (critResult > damage) {
                        damage = critResult;
                    }
                    break;

                case "execute":
                    if (handleExecute(attacker, victim)) {
                        executeTriggered = true;
                    }
                    break;

                case "lifesteal":
                    handleLifesteal(attacker, victim, damage);
                    break;

                case "armor_shred":
                    handleArmorShred(attacker, victim);
                    break;

                case "bleeding_edge":
                    handleBleedingEdge(attacker, victim);
                    break;
                case "advanced_sharpness":
                    damage = handleAdvancedSharpness(event, attacker, victim, damage);
                    break;

                case "advanced_looting":
                    // This is handled in EntityDeathListener
                    break;

                case "advanced_efficiency":
                    // This is passive, handled in BlockBreakListener
                    break;
            }
        }

        // If execute triggered, kill the entity instantly
        if (executeTriggered) {
            event.setCancelled(true);
            victim.setHealth(0);
            return;
        }

        // Apply modified damage
        if (damage != event.getDamage()) {
            event.setDamage(damage);
        }
    }

    private void handleVictimEnchantments(EntityDamageByEntityEvent event) {
        Player victim = (Player) event.getEntity();

        // Check for Evasion
        ItemStack leggings = victim.getInventory().getLeggings();
        if (leggings != null && enchantmentManager.hasEnchantment(leggings, "evasion")) {
            if (plugin.getConfig().getBoolean("enchantments.evasion.enabled", true)) {
                if (handleEvasion(victim, event)) {
                    return; // Damage was dodged
                }
            }
        }

        // Check for Last Stand
        ItemStack chestplate = victim.getInventory().getChestplate();
        if (chestplate != null && enchantmentManager.hasEnchantment(chestplate, "last_stand")) {
            if (plugin.getConfig().getBoolean("enchantments.last_stand.enabled", true)) {
                handleLastStand(victim);
            }
        }

        // Check for Counter Strike
        if (chestplate != null && enchantmentManager.hasEnchantment(chestplate, "counter_strike")) {
            if (plugin.getConfig().getBoolean("enchantments.counter_strike.enabled", true)) {
                handleCounterStrike(victim);
            }
        }

        // Check for Stone Skin (damage reduction)
        if (chestplate != null && enchantmentManager.hasEnchantment(chestplate, "stone_skin")) {
            if (plugin.getConfig().getBoolean("enchantments.stone_skin.enabled", true)) {
                handleStoneSkin(event);
            }
        }

        // Track last damage time for Regeneration enchantment
        lastDamageTaken.put(victim.getUniqueId(), System.currentTimeMillis());
    }

    // ==================== GEM EFFECTS (ATTACKER) ====================

    private void handleAttackerGems(EntityDamageByEntityEvent event) {
        Player attacker = (Player) event.getDamager();
        if (!(event.getEntity() instanceof LivingEntity)) return;

        LivingEntity victim = (LivingEntity) event.getEntity();
        ItemStack weapon = attacker.getInventory().getItemInMainHand();

        if (weapon == null || !plugin.getSocketManager().hasSocketData(weapon)) return;

        List<GemType> gems = plugin.getSocketManager().getInstalledGems(weapon);
        double damage = event.getDamage();
        double totalLifesteal = 0.0; // Accumulate lifesteal from all sources

        for (GemType gem : gems) {
            if (gem == null) continue;

            switch (gem) {
                case ENDER_CRYSTAL:
                    if (random.nextDouble() < 0.10) {
                        teleportBehindEnemy(attacker, victim);
                    }
                    break;

                case DRAGON_HEART:
                    // 5% crit chance from Dragon Heart (STACKS with Critical Strike enchant)
                    if (random.nextDouble() < 0.05) {
                        damage = handleGemCriticalStrike(attacker, victim, damage);
                    }
                    // Fire aspect is already applied via enchantment
                    break;

                case BLOOD_RUBY:
                    // 3% lifesteal (will stack with Lifesteal enchantment)
                    totalLifesteal += 0.03;
                    break;

                case WITHER_SOUL:
                    // 10% lifesteal (will stack with other sources)
                    totalLifesteal += 0.10;

                    // Apply wither effect
                    applyWitherEffect(victim);

                    // +20% damage vs undead (multiplicative bonus)
                    if (isUndeadMob(victim)) {
                        damage *= 1.20;
                        attacker.sendMessage("§c§l💀 Undead Slayer! §e+" +
                                String.format("%.1f", damage * 0.20) + " bonus damage!");
                    }
                    break;
            }
        }

        // Check for Lifesteal custom enchantment and ADD to gem lifesteal
        if (enchantmentManager.hasEnchantment(weapon, "lifesteal")) {
            double enchantLifesteal = plugin.getConfig().getDouble("enchantments.lifesteal.heal_percent", 0.25);
            totalLifesteal += enchantLifesteal;
        }

        // Apply combined lifesteal if any exists
        if (totalLifesteal > 0) {
            handleCombinedLifesteal(attacker, victim, event.getFinalDamage(), totalLifesteal);
        }

        // Apply modified damage if changed
        if (damage != event.getDamage()) {
            event.setDamage(damage);
        }
    }
    /**
     * Combined lifesteal from ALL sources (gems + enchantments)
     */
    private void handleCombinedLifesteal(Player attacker, LivingEntity victim, double damage, double totalPercent) {
        double healAmount = damage * totalPercent;

        // Heal the attacker
        double newHealth = Math.min(attacker.getHealth() + healAmount,
                attacker.getAttribute(Attribute.MAX_HEALTH).getValue());
        attacker.setHealth(newHealth);

        // Visual effects - blood particles
        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.CRIMSON_SPORE, loc, 20, 0.3, 0.5, 0.3, 0.1,
                org.bukkit.Material.REDSTONE_BLOCK.createBlockData());

        // Healing effect on attacker
        Location attackerLoc = attacker.getLocation().add(0, 1, 0);
        attacker.getWorld().spawnParticle(Particle.HEART, attackerLoc, 5, 0.3, 0.3, 0.3, 0);
        attacker.getWorld().playSound(attackerLoc, Sound.ENTITY_PLAYER_BURP, 0.5f, 1.5f);

        // Show lifesteal amount if significant
        if (totalPercent >= 0.20) {
            attacker.sendMessage("§c§l♥ Lifesteal: §a+" + String.format("%.1f", healAmount) + " HP §7(" +
                    String.format("%.0f", totalPercent * 100) + "%)");
        }
    }
    // ADD THIS METHOD:
    private boolean isUndeadMob(LivingEntity entity) {
        String type = entity.getType().name();
        return type.contains("ZOMBIE") ||
                type.contains("SKELETON") ||
                type.equals("WITHER") ||
                type.equals("PHANTOM") ||
                type.equals("DROWNED");
    }
    private void spawnLifestealParticles(Location location) {
        // Create red dust options for blood-like particles
        Particle.DustOptions dustOptions = new Particle.DustOptions(
                org.bukkit.Color.fromRGB(220, 20, 20), // Red color
                1.0f // Size
        );

        // Spawn particles with proper data type
        location.getWorld().spawnParticle(
                Particle.DUST, // Changed from REDSTONE to DUST in 1.20.5+
                location,
                10, // count
                0.5, 0.5, 0.5, // offset x, y, z
                0, // extra (speed)
                dustOptions // Correct data type for DUST
        );
    }
    private void handleVictimGems(EntityDamageByEntityEvent event) {
        Player victim = (Player) event.getEntity();

        // Check all armor pieces for gems
        ItemStack[] armor = {
                victim.getInventory().getHelmet(),
                victim.getInventory().getChestplate(),
                victim.getInventory().getLeggings(),
                victim.getInventory().getBoots()
        };

        for (ItemStack piece : armor) {
            if (piece == null || !plugin.getSocketManager().hasSocketData(piece)) continue;

            List<GemType> gems = plugin.getSocketManager().getInstalledGems(piece);

            for (GemType gem : gems) {
                if (gem == null) continue;

                switch (gem) {
                    case ENDER_CRYSTAL:
                        // Teleport resistance already handled by PDC check
                        break;

                    // Add any defensive gem effects here
                }
            }
        }
    }

// ==================== GEM EFFECT IMPLEMENTATIONS ====================

    private void applyWitherEffect(LivingEntity victim) {
        victim.addPotionEffect(new PotionEffect(
                PotionEffectType.WITHER, 60, 0, false, true
        ));
    }

    private void teleportBehindEnemy(Player attacker, LivingEntity victim) {
        Location victimLoc = victim.getLocation();
        Vector direction = victimLoc.getDirection().normalize();
        Location behindLoc = victimLoc.clone().subtract(direction.multiply(2));
        behindLoc.setYaw(victimLoc.getYaw());
        behindLoc.setPitch(victimLoc.getPitch());

        attacker.teleport(behindLoc);
        attacker.sendMessage("§d§lEnder Crystal: §7Teleported behind enemy!");
        attacker.getWorld().playSound(attacker.getLocation(),
                Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
    }

    private double handleGemCriticalStrike(Player attacker, LivingEntity victim, double baseDamage) {
        double critDamage = baseDamage * 1.5; // 50% more damage from gem crit

        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.FLAME, loc, 30, 0.5, 0.5, 0.5, 0.1);
        victim.getWorld().playSound(loc, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.2f);

        attacker.sendMessage("§c§l🔥 GEM CRIT! §e" + String.format("%.1f", critDamage) + " damage!");

        return critDamage;
    }

    private void handleGemLifesteal(Player attacker, LivingEntity victim, double damage, double percent) {
        double healAmount = damage * percent;
        double newHealth = Math.min(attacker.getHealth() + healAmount,
                attacker.getAttribute(Attribute.MAX_HEALTH).getValue());
        attacker.setHealth(newHealth);

        // Blood particles
        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.CRIMSON_SPORE, loc, 10, 0.3, 0.5, 0.3);
    }

    // ==================== LIFESTEAL ====================


    /**
     * Enhanced lifesteal handler - now checks for gem lifesteal too
     * This is called when ONLY custom enchantment lifesteal is present (no gems)
     */
    private void handleLifesteal(Player attacker, LivingEntity victim, double damage) {
        // Check if weapon has gem lifesteal
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        double totalLifesteal = plugin.getConfig().getDouble("enchantments.lifesteal.heal_percent", 0.25);

        if (weapon != null && plugin.getSocketManager().hasSocketData(weapon)) {
            List<GemType> gems = plugin.getSocketManager().getInstalledGems(weapon);
            for (GemType gem : gems) {
                if (gem == GemType.BLOOD_RUBY) {
                    totalLifesteal += 0.03;
                } else if (gem == GemType.WITHER_SOUL) {
                    totalLifesteal += 0.10;
                }
            }
        }

        // Use combined lifesteal
        handleCombinedLifesteal(attacker, victim, damage, totalLifesteal);
    }

    // ==================== ARMOR SHRED ====================

    private void handleArmorShred(Player attacker, LivingEntity victim) {
        UUID victimId = victim.getUniqueId();
        long currentTime = System.currentTimeMillis();
        int duration = plugin.getConfig().getInt("enchantments.armor_shred.duration", 8) * 1000;
        int maxStacks = plugin.getConfig().getInt("enchantments.armor_shred.max_stacks", 3);
        double reductionPerStack = plugin.getConfig().getDouble("enchantments.armor_shred.reduction_per_stack", 0.25);

        // Check if existing debuff expired
        if (armorShredExpiry.containsKey(victimId) && currentTime > armorShredExpiry.get(victimId)) {
            armorShredStacks.remove(victimId);
        }

        // Add stack
        int stacks = armorShredStacks.getOrDefault(victimId, 0);
        if (stacks < maxStacks) {
            stacks++;
            armorShredStacks.put(victimId, stacks);
            armorShredExpiry.put(victimId, currentTime + duration);

            // Apply weakness effect to represent armor reduction
            int weaknessLevel = stacks - 1;
            victim.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS,
                    duration / 50, weaknessLevel, false, true));

            // Visual effects
            Location loc = victim.getLocation().add(0, 1, 0);
            victim.getWorld().spawnParticle(Particle.EGG_CRACK, loc, 15, 0.3, 0.5, 0.3, 0.05,
                    new org.bukkit.inventory.ItemStack(org.bukkit.Material.IRON_CHESTPLATE));
            victim.getWorld().playSound(loc, Sound.ITEM_SHIELD_BREAK, 0.5f, 1.0f);

            // Message to attacker
            attacker.sendMessage("§e⚔ Armor Shred: §7" + stacks + "/" + maxStacks + " stacks");
        }

        // Schedule removal after duration
        new BukkitRunnable() {
            @Override
            public void run() {
                if (armorShredExpiry.get(victimId) != null &&
                        System.currentTimeMillis() >= armorShredExpiry.get(victimId)) {
                    armorShredStacks.remove(victimId);
                    armorShredExpiry.remove(victimId);
                }
            }
        }.runTaskLater(plugin, (duration / 50) + 20);
    }

    // ==================== BLEEDING EDGE ====================

    private void handleBleedingEdge(Player attacker, LivingEntity victim) {
        UUID victimId = victim.getUniqueId();

        // Don't apply if already bleeding
        if (bleedingEntities.contains(victimId)) {
            return;
        }

        double damagePerTick = plugin.getConfig().getDouble("enchantments.bleeding_edge.damage_per_tick", 0.5);
        int duration = plugin.getConfig().getInt("enchantments.bleeding_edge.duration", 6);

        bleedingEntities.add(victimId);

        // Blood particles
        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.CRIMSON_SPORE, loc, 30, 0.5, 0.5, 0.5, 0.1,
                org.bukkit.Material.REDSTONE_BLOCK.createBlockData());
        victim.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT, 0.5f, 0.8f);

        // Apply bleeding damage over time
        new BukkitRunnable() {
            int ticksLeft = duration * 20; // Convert seconds to ticks

            @Override
            public void run() {
                if (ticksLeft <= 0 || victim.isDead() || !victim.isValid()) {
                    bleedingEntities.remove(victimId);
                    this.cancel();
                    return;
                }

                // Deal damage
                victim.damage(damagePerTick);

                // Blood trail particles
                Location loc = victim.getLocation().add(0, 0.5, 0);
                victim.getWorld().spawnParticle(Particle.CRIMSON_SPORE, loc, 5, 0.2, 0.2, 0.2, 0,
                        org.bukkit.Material.REDSTONE_BLOCK.createBlockData());

                ticksLeft -= 20; // Damage every second
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // ==================== REGENERATION ====================

    private void checkRegeneration(Player player) {
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null || !enchantmentManager.hasEnchantment(chestplate, "regeneration")) {
            return;
        }

        if (!plugin.getConfig().getBoolean("enchantments.regeneration.enabled", true)) {
            return;
        }

        long pauseAfterDamage = plugin.getConfig().getLong("enchantments.regeneration.pause_after_damage", 3) * 1000;
        UUID playerId = player.getUniqueId();

        // Check if recently took damage
        if (lastDamageTaken.containsKey(playerId)) {
            long timeSinceDamage = System.currentTimeMillis() - lastDamageTaken.get(playerId);
            if (timeSinceDamage < pauseAfterDamage) {
                return; // Still in pause period
            }
        }

        // Apply Regeneration I
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 0, true, false));
    }

    // ==================== STONE SKIN ====================

    private void handleStoneSkin(EntityDamageByEntityEvent event) {
        double damageReduction = plugin.getConfig().getDouble("enchantments.stone_skin.damage_reduction", 0.15);
        double newDamage = event.getDamage() * (1.0 - damageReduction);
        event.setDamage(newDamage);

        // Stone particles
        Player player = (Player) event.getEntity();
        Location loc = player.getLocation().add(0, 1, 0);
        player.getWorld().spawnParticle(Particle.NAUTILUS, loc, 10, 0.3, 0.5, 0.3, 0,
                org.bukkit.Material.STONE.createBlockData());
    }

    // ==================== EVASION ====================

    private boolean handleEvasion(Player player, EntityDamageByEntityEvent event) {
        double dodgeChance = plugin.getConfig().getDouble("enchantments.evasion.dodge_chance", 0.12);

        if (random.nextDouble() < dodgeChance) {
            // Dodge the attack!
            event.setCancelled(true);

            // Visual effects
            Location loc = player.getLocation().add(0, 1, 0);
            player.getWorld().spawnParticle(Particle.CLOUD, loc, 20, 0.5, 0.5, 0.5, 0.1);
            player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 3, 0.5, 0.5, 0.5, 0);
            player.getWorld().playSound(loc, Sound.ENTITY_BREEZE_WIND_BURST, 0.5f, 1.5f);

            // Message
            player.sendMessage("§f§l💨 DODGED!");

            return true;
        }

        return false;
    }

    // ==================== LAST STAND ====================

    private void handleLastStand(Player player) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        // Check cooldown
        if (lastStandCooldowns.containsKey(playerId)) {
            long cooldownEnd = lastStandCooldowns.get(playerId);
            if (currentTime < cooldownEnd) {
                return; // Still on cooldown
            }
        }

        double healthThreshold = plugin.getConfig().getDouble("enchantments.last_stand.health_threshold", 6.0);
        int absorptionHearts = plugin.getConfig().getInt("enchantments.last_stand.absorption_hearts", 3);
        int resistanceDuration = plugin.getConfig().getInt("enchantments.last_stand.resistance_duration", 6);
        int cooldown = plugin.getConfig().getInt("enchantments.last_stand.cooldown", 90);

        // Check if health is below threshold
        if (player.getHealth() <= healthThreshold) {
            // Apply effects
            player.setAbsorptionAmount(absorptionHearts * 2.0); // Each heart is 2.0
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,
                    resistanceDuration * 20, 1, false, true));

            // Visual effects
            Location loc = player.getLocation().add(0, 1, 0);
            player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 50, 0.5, 1, 0.5, 0.1);
            player.getWorld().spawnParticle(Particle.FLASH, loc, 3, 0, 0, 0, 0);
            player.getWorld().playSound(loc, Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);

            // Message
            player.sendMessage("§e§l⚡ LAST STAND ACTIVATED!");

            // Set cooldown
            lastStandCooldowns.put(playerId, currentTime + (cooldown * 1000L));
        }
    }

    // ==================== COUNTER STRIKE ====================

    private void handleCounterStrike(Player player) {
        double triggerChance = plugin.getConfig().getDouble("enchantments.counter_strike.trigger_chance", 0.30);
        int duration = plugin.getConfig().getInt("enchantments.counter_strike.duration", 3);

        if (random.nextDouble() < triggerChance) {
            // Grant Strength I
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,
                    duration * 20, 0, false, true));

            // Visual effects
            Location loc = player.getLocation().add(0, 1, 0);
            player.getWorld().spawnParticle(Particle.ANGRY_VILLAGER, loc, 10, 0.3, 0.5, 0.3, 0);
            player.getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 0.5f, 1.2f);

            // Message
            player.sendMessage("§6⚔ Counter Strike! +Strength");
        }
    }

    // ==================== FALL DAMAGE (FEATHERWEIGHT) ====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        ItemStack boots = player.getInventory().getBoots();

        if (boots != null && enchantmentManager.hasEnchantment(boots, "featherweight")) {
            if (!plugin.getConfig().getBoolean("enchantments.featherweight.enabled", true)) {
                return;
            }

            event.setCancelled(true);

            // Visual effect on landing
            Location loc = player.getLocation();
            player.getWorld().spawnParticle(Particle.CLOUD, loc, 15, 0.3, 0.1, 0.3, 0.05);
            player.getWorld().playSound(loc, Sound.ENTITY_BREEZE_LAND, 0.5f, 1.2f);
        }
    }

    // ==================== OTHER ENCHANTMENT HANDLERS ====================

    private void handleFrostAspect(Player attacker, LivingEntity victim) {
        int slownessDuration = plugin.getConfig().getInt("enchantments.frost_aspect.slowness_duration", 60);
        double freezeChance = plugin.getConfig().getDouble("enchantments.frost_aspect.freeze_chance", 0.30);
        int freezeDuration = plugin.getConfig().getInt("enchantments.frost_aspect.freeze_duration", 20);

        victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, slownessDuration, 1, false, true));

        if (random.nextDouble() < freezeChance) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, freezeDuration, 10, false, false));
            victim.getWorld().playSound(victim.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.5f, 1.5f);
        }

        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.SNOWFLAKE, loc, 15, 0.3, 0.5, 0.3, 0.05);
    }

    private void handlePoisonAspect(Player attacker, LivingEntity victim) {
        int poisonDuration = plugin.getConfig().getInt("enchantments.poison_aspect.poison_duration", 200);
        int poisonLevel = plugin.getConfig().getInt("enchantments.poison_aspect.poison_level", 3);
        int nauseaDuration = plugin.getConfig().getInt("enchantments.poison_aspect.nausea_duration", 100);

        victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, poisonDuration, poisonLevel - 1, false, true));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, nauseaDuration, 0, false, true));

        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.ITEM_SLIME, loc, 20, 0.3, 0.5, 0.3, 0.05);
    }

    private void handleWitherTouch(Player attacker, LivingEntity victim) {
        int witherDuration = plugin.getConfig().getInt("enchantments.wither_touch.wither_duration", 160);
        int witherLevel = plugin.getConfig().getInt("enchantments.wither_touch.wither_level", 2);
        int weaknessDuration = plugin.getConfig().getInt("enchantments.wither_touch.weakness_duration", 100);

        victim.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, witherDuration, witherLevel - 1, false, true));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, weaknessDuration, 0, false, true));

        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.SMOKE, loc, 20, 0.3, 0.5, 0.3, 0.05);
    }

    private double handleCriticalStrike(Player attacker, LivingEntity victim, double baseDamage) {
        double triggerChance = plugin.getConfig().getDouble("enchantments.critical_strike.trigger_chance", 0.20);
        double damageMultiplier = plugin.getConfig().getDouble("enchantments.critical_strike.damage_multiplier", 2.5);

        if (random.nextDouble() < triggerChance) {
            double critDamage = baseDamage * damageMultiplier;

            Location loc = victim.getLocation().add(0, 1, 0);
            victim.getWorld().spawnParticle(Particle.CRIT, loc, 30, 0.5, 0.5, 0.5, 0.1);
            victim.getWorld().playSound(victim.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);

            victim.setVelocity(victim.getVelocity().add(
                    attacker.getLocation().getDirection().multiply(0.5).setY(0.3)
            ));

            attacker.sendMessage("§6§l✦ CRITICAL HIT! §e" + String.format("%.1f", critDamage) + " damage!");

            return critDamage;
        }

        return baseDamage;
    }

    private boolean handleExecute(Player attacker, LivingEntity victim) {
        double healthThreshold = plugin.getConfig().getDouble("enchantments.execute.health_threshold", 0.20);
        double triggerChance = plugin.getConfig().getDouble("enchantments.execute.trigger_chance", 0.15);

        double maxHealth = victim.getAttribute(Attribute.MAX_HEALTH).getValue();
        double currentHealth = victim.getHealth();
        double healthPercent = currentHealth / maxHealth;

        if (healthPercent <= healthThreshold && random.nextDouble() < triggerChance) {
            Location loc = victim.getLocation().add(0, 1, 0);
            victim.getWorld().spawnParticle(Particle.EXPLOSION, loc, 1);
            victim.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.5f, 2.0f);

            String victimName = victim instanceof Player ? ((Player) victim).getName() : victim.getType().name();
            attacker.sendMessage("§4§l💀 EXECUTED! §c" + victimName);

            return true;
        }

        return false;
    }

    // ==================== PASSIVE ENCHANTMENT CHECKS ====================

    public void startPassiveChecks() {
        plugin.getLogger().info("[CustomEnchantments] Starting passive checks task...");

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    checkBerserker(player);
                    checkFeatherweight(player);
                    checkRegeneration(player);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);

        plugin.getLogger().info("[CustomEnchantments] Passive checks task started!");
    }

    private void checkBerserker(Player player) {
        ItemStack weapon = player.getInventory().getItemInMainHand();
        if (weapon == null || !enchantmentManager.hasEnchantment(weapon, "berserker")) {
            return;
        }

        if (!plugin.getConfig().getBoolean("enchantments.berserker.enabled", true)) {
            return;
        }

        double maxHealth = player.getAttribute(Attribute.MAX_HEALTH).getValue();
        double currentHealth = player.getHealth();
        double healthPercent = currentHealth / maxHealth;

        double tier1 = plugin.getConfig().getDouble("enchantments.berserker.health_thresholds.tier1", 0.50);
        double tier2 = plugin.getConfig().getDouble("enchantments.berserker.health_thresholds.tier2", 0.25);
        double tier3 = plugin.getConfig().getDouble("enchantments.berserker.health_thresholds.tier3", 0.10);

        if (healthPercent <= tier3) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 2, true, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false));
        } else if (healthPercent <= tier2) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1, true, false));
        } else if (healthPercent <= tier1) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 0, true, false));
        }
    }

    /**
     * Handle Advanced Sharpness enchantment
     * This method is already defined but not being called - just ensure it's connected
     */
    private double handleAdvancedSharpness(EntityDamageByEntityEvent event, Player attacker, LivingEntity victim, double baseDamage) {
        // Base damage increase
        double bonusDamage = plugin.getConfig().getDouble("enchantments.advanced_sharpness.bonus_damage", 8.0);
        double newDamage = baseDamage + bonusDamage;

        // Double damage chance
        double doubleDamageChance = plugin.getConfig().getDouble("enchantments.advanced_sharpness.double_damage_chance", 0.10);
        if (random.nextDouble() < doubleDamageChance) {
            newDamage *= 2;

            // Visual effect for double damage
            Location loc = victim.getLocation().add(0, 1, 0);
            victim.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 3, 0.3, 0.3, 0.3, 0.1);
            victim.getWorld().spawnParticle(Particle.CRIT, loc, 20, 0.5, 0.5, 0.5, 0.2);
            victim.getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 0.8f);

            attacker.sendMessage("§4§l⚔ ADVANCED STRIKE! §c" + String.format("%.1f", newDamage) + " damage!");
        }

        // Visual effects
        Location loc = victim.getLocation().add(0, 1, 0);
        victim.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, loc, 5, 0.3, 0.5, 0.3, 0.1);

        return newDamage;
    }


    private void checkFeatherweight(Player player) {
        ItemStack boots = player.getInventory().getBoots();
        if (boots == null || !enchantmentManager.hasEnchantment(boots, "featherweight")) {
            return;
        }

        if (!plugin.getConfig().getBoolean("enchantments.featherweight.enabled", true)) {
            return;
        }

        int jumpBoostLevel = plugin.getConfig().getInt("enchantments.featherweight.jump_boost_level", 2);

        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 40, jumpBoostLevel - 1, true, false));

        if (!player.isOnGround() && player.getVelocity().getY() < 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 5, 0, true, false));
        }
    }

    // ==================== HELPER METHODS ====================

    private String getConfigKey(String enchantmentId) {
        if (enchantmentId.endsWith("_book")) {
            return enchantmentId.substring(0, enchantmentId.length() - 5);
        }
        return enchantmentId;
    }
}