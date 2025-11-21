package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GuardianGolemAbility implements Ability {

    private static final Map<UUID, GolemData> playerGolems = new HashMap<>();
    private static final Map<UUID, Long> spawnCooldowns = new HashMap<>();
    private static final long SPAWN_COOLDOWN_MS = 1000; // 1 second cooldown to prevent spam

    private static class GolemData {
        UUID golemId;
        Location guardLocation;
        long lastCombat;

        GolemData(UUID golemId, Location guardLocation) {
            this.golemId = golemId;
            this.guardLocation = guardLocation;
            this.lastCombat = 0;
        }
    }

    @Override
    public void execute(Player player, org.bukkit.event.Event event) {
        CustomItemsPlugin plugin = CustomItemsPlugin.getInstance();

        if (!(event instanceof PlayerInteractEvent)) {
            return;
        }

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

        // Check for spam clicking cooldown
        long currentTime = System.currentTimeMillis();
        Long lastSpawn = spawnCooldowns.get(player.getUniqueId());
        if (lastSpawn != null && (currentTime - lastSpawn) < SPAWN_COOLDOWN_MS) {
            player.sendMessage("§6§lGuardian Golem §7» §cPlease wait before using this again!");
            return;
        }

        if (interactEvent.getClickedBlock() != null) {
            Block block = interactEvent.getClickedBlock();
            Location guardLoc = block.getLocation().add(0, 1, 0);

            // Check if player already has a golem
            if (playerGolems.containsKey(player.getUniqueId())) {
                GolemData data = playerGolems.get(player.getUniqueId());
                Entity entity = Bukkit.getEntity(data.golemId);

                if (entity != null && entity.isValid() && entity instanceof IronGolem) {
                    // Despawn existing golem
                    IronGolem golem = (IronGolem) entity;
                    golem.getWorld().spawnParticle(Particle.BLOCK, golem.getLocation(), 30, 0.5, 1, 0.5, 0.1, Material.IRON_BLOCK.createBlockData());
                    golem.getWorld().playSound(golem.getLocation(), Sound.ENTITY_IRON_GOLEM_DEATH, 1.0f, 0.8f);
                    golem.remove();
                    playerGolems.remove(player.getUniqueId());
                    spawnCooldowns.put(player.getUniqueId(), currentTime); // Set cooldown after despawn
                    player.sendMessage("§6§lGuardian Golem §7» §cGolem despawned!");
                    return;
                } else {
                    // Golem is dead, remove from map
                    playerGolems.remove(player.getUniqueId());
                }
            }

            // Set spawn cooldown BEFORE spawning to prevent double-spawns during lag
            spawnCooldowns.put(player.getUniqueId(), currentTime);

            // Spawn new golem
            IronGolem golem = (IronGolem) guardLoc.getWorld().spawnEntity(guardLoc, EntityType.IRON_GOLEM);

            // Get config values
            double healthMultiplier = plugin.getConfig().getDouble("items.guardian_golem_core.health_multiplier", 2.0);
            double damageMultiplier = plugin.getConfig().getDouble("items.guardian_golem_core.damage_multiplier", 1.5);
            double regenAmount = plugin.getConfig().getDouble("items.guardian_golem_core.regen_amount", 1.0);
            int regenDelay = plugin.getConfig().getInt("items.guardian_golem_core.regen_delay_seconds", 5);
            int guardRadius = plugin.getConfig().getInt("items.guardian_golem_core.guard_radius", 16);

            // Configure the golem
            golem.setCustomName("§6" + player.getName() + "'s Guardian");
            golem.setCustomNameVisible(true);
            golem.setRemoveWhenFarAway(false);
            golem.setPlayerCreated(false); // Prevent natural spawning behavior

            // Enhanced stats
            Attribute maxHealthAttr = resolveAttribute("GENERIC_MAX_HEALTH");
            if (maxHealthAttr != null && golem.getAttribute(maxHealthAttr) != null) {
                double maxHealth = golem.getAttribute(maxHealthAttr).getBaseValue() * healthMultiplier;
                golem.getAttribute(maxHealthAttr).setBaseValue(maxHealth);
                golem.setHealth(maxHealth);
            }

            Attribute attackDamageAttr = resolveAttribute("GENERIC_ATTACK_DAMAGE");
            if (attackDamageAttr != null && golem.getAttribute(attackDamageAttr) != null) {
                double damage = golem.getAttribute(attackDamageAttr).getBaseValue() * damageMultiplier;
                golem.getAttribute(attackDamageAttr).setBaseValue(damage);
            }

            // Mark golem with persistent data
            NamespacedKey ownerKey = new NamespacedKey(plugin, "golem_owner");
            NamespacedKey guardKey = new NamespacedKey(plugin, "guard_location");
            golem.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());
            golem.getPersistentDataContainer().set(guardKey, PersistentDataType.STRING,
                    guardLoc.getX() + "," + guardLoc.getY() + "," + guardLoc.getZ());

            // Store golem reference IMMEDIATELY after spawning to prevent race conditions
            GolemData data = new GolemData(golem.getUniqueId(), guardLoc);
            playerGolems.put(player.getUniqueId(), data);

            // Play spawn effects
            golem.getWorld().spawnParticle(Particle.FIREWORK, golem.getLocation(), 50, 0.5, 1, 0.5, 0.1);
            golem.getWorld().spawnParticle(Particle.ENCHANT, guardLoc, 30, 2, 0.5, 2, 0.5);
            golem.getWorld().playSound(golem.getLocation(), Sound.ENTITY_IRON_GOLEM_REPAIR, 1.0f, 0.8f);
            golem.getWorld().playSound(guardLoc, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.2f);

            player.sendMessage("§6§lGuardian Golem §7» §aGolem spawned at §e" +
                    guardLoc.getBlockX() + ", " + guardLoc.getBlockY() + ", " + guardLoc.getBlockZ());
            player.sendMessage("§6§lGuardian Golem §7» §7Guard radius: §e" + guardRadius + " blocks");

            // Start golem AI tasks
            startGolemTasks(plugin, player, golem, data, guardRadius, regenAmount, regenDelay);
        } else {
            player.sendMessage("§6§lGuardian Golem §7» §cYou must right-click a block to set guard location!");
        }
    }

    private void startGolemTasks(CustomItemsPlugin plugin, Player player, IronGolem golem,
                                 GolemData data, int guardRadius, double regenAmount, int regenDelay) {

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!golem.isValid() || golem.isDead()) {
                    playerGolems.remove(player.getUniqueId());
                    if (player.isOnline()) {
                        player.sendMessage("§6§lGuardian Golem §7» §cYour golem has been destroyed!");
                    }
                    this.cancel();
                    return;
                }

                // Return to guard location if too far
                if (golem.getLocation().distance(data.guardLocation) > guardRadius + 5) {
                    golem.teleport(data.guardLocation);
                    golem.getWorld().spawnParticle(Particle.PORTAL, golem.getLocation(), 20, 0.5, 1, 0.5, 0.1);
                }

                // Check if in combat
                boolean inCombat = false;
                if (golem.getTarget() != null && golem.getTarget() instanceof LivingEntity) {
                    LivingEntity target = (LivingEntity) golem.getTarget();
                    if (target.isValid() && !target.isDead()) {
                        inCombat = true;
                        data.lastCombat = System.currentTimeMillis();
                    }
                }

                // Regeneration when not in combat
                long timeSinceCombat = System.currentTimeMillis() - data.lastCombat;
                if (!inCombat && timeSinceCombat > (regenDelay * 1000L)) {
                    double currentHealth = golem.getHealth();
                    Attribute maxHealthAttr = resolveAttribute("GENERIC_MAX_HEALTH");
                    double maxHealth = maxHealthAttr != null && golem.getAttribute(maxHealthAttr) != null
                            ? golem.getAttribute(maxHealthAttr).getBaseValue()
                            : golem.getMaxHealth();

                    if (currentHealth < maxHealth) {
                        double newHealth = Math.min(currentHealth + regenAmount, maxHealth);
                        golem.setHealth(newHealth);

                        // Show regen particles
                        golem.getWorld().spawnParticle(Particle.HEART,
                                golem.getLocation().add(0, 2, 0), 1, 0.3, 0.3, 0.3, 0);
                    }
                }

                // Show guard radius particles occasionally
                if (Math.random() < 0.1) {
                    showGuardRadius(data.guardLocation, guardRadius);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // Run every second
    }

    private void showGuardRadius(Location center, int radius) {
        World world = center.getWorld();
        if (world == null) return;

        // Show circular particles at ground level
        for (int i = 0; i < 8; i++) {
            double angle = (2 * Math.PI * i) / 8;
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            Location particleLoc = new Location(world, x, center.getY(), z);
            world.spawnParticle(Particle.END_ROD, particleLoc, 1, 0, 0, 0, 0);
        }
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    public static void removeGolem(UUID playerId) {
        if (playerGolems.containsKey(playerId)) {
            GolemData data = playerGolems.get(playerId);
            Entity entity = Bukkit.getEntity(data.golemId);
            if (entity != null) {
                entity.remove();
            }
            playerGolems.remove(playerId);
        }
    }

    public static void cleanupAllGolems() {
        for (GolemData data : playerGolems.values()) {
            Entity entity = Bukkit.getEntity(data.golemId);
            if (entity != null) {
                entity.remove();
            }
        }
        playerGolems.clear();
        spawnCooldowns.clear();
    }

    private Attribute resolveAttribute(String name) {
        try {
            for (Attribute attribute : Attribute.values()) {
                if (attribute.name().equals(name)) {
                    return attribute;
                }
            }
        } catch (Exception e) {
            // Attribute enum might be deprecated, try valueOf
            try {
                return Attribute.valueOf(name);
            } catch (Exception ex) {
                return null;
            }
        }
        return null;
    }
}
