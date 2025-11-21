package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BeeSaddleAbility implements Ability {

    private static final Map<UUID, UUID> playerBees = new HashMap<>();
    private static final long COOLDOWN_MS = 30000; // 30 seconds

    @Override
    public void execute(Player player, org.bukkit.event.Event event) {
        CustomItemsPlugin plugin = CustomItemsPlugin.getInstance();

        if (!(event instanceof PlayerInteractEvent)) {
            return;
        }

        // First, do a safety check: find and clean up any orphaned bees owned by this player
        cleanupOrphanedBees(player, plugin);

        // Check if player already has a bee in the map
        if (playerBees.containsKey(player.getUniqueId())) {
            UUID beeId = playerBees.get(player.getUniqueId());
            Entity entity = Bukkit.getEntity(beeId);

            if (entity != null && entity.isValid() && entity instanceof Bee) {
                // Despawn the bee
                Bee bee = (Bee) entity;

                // Eject passenger if any
                for (Entity passenger : bee.getPassengers()) {
                    bee.removePassenger(passenger);
                }

                // Play despawn effects
                bee.getWorld().spawnParticle(Particle.CLOUD, bee.getLocation(), 20, 0.5, 0.5, 0.5, 0.05);
                bee.getWorld().playSound(bee.getLocation(), Sound.ENTITY_BEE_DEATH, 0.5f, 1.5f);

                bee.remove();
                playerBees.remove(player.getUniqueId());

                player.sendMessage("§e§lBee Saddle §7» §aBee despawned!");

                // Set cooldown
                plugin.getAbilityManager().setCooldown(player, "bee_saddle", COOLDOWN_MS);
                return;

            } else {
                // Bee is dead or invalid, remove from map
                playerBees.remove(player.getUniqueId());
            }
        }

        // Player doesn't have a bee, spawn one
        // Final safety check: ensure no bee exists for this player
        if (playerBees.containsKey(player.getUniqueId())) {
            return; // Should not happen, but safety check
        }

        {
            // Check cooldown
            if (plugin.getAbilityManager().hasCooldown(player, "bee_saddle")) {
                long remaining = plugin.getAbilityManager().getRemainingCooldown(player, "bee_saddle");
                player.sendMessage("§e§lBee Saddle §7» §cCooldown: §e" + (remaining / 1000) + "s");
                return;
            }

            // Spawn a new bee
            Location spawnLoc = player.getLocation().add(player.getLocation().getDirection().multiply(2));
            spawnLoc.setY(player.getLocation().getY()); // Same Y level as player

            Bee bee = (Bee) player.getWorld().spawnEntity(spawnLoc, EntityType.BEE);

            // Configure the bee
            bee.setCustomName("§e" + player.getName() + "'s Bee");
            bee.setCustomNameVisible(true);
            bee.setRemoveWhenFarAway(false);
            bee.setCanPickupItems(false);
            bee.setHasNectar(false);
            bee.setHasStung(false);
            bee.setAnger(0);

            // Make bee faster
            double speed = plugin.getConfig().getDouble("items.bee_saddle.speed_multiplier", 0.5);
            Attribute flyingSpeedAttr = resolveAttribute("GENERIC_FLYING_SPEED");
            if (flyingSpeedAttr != null && bee.getAttribute(flyingSpeedAttr) != null) {
                bee.getAttribute(flyingSpeedAttr).setBaseValue(speed);
            }

            // Mark bee with persistent data
            NamespacedKey ownerKey = new NamespacedKey(plugin, "bee_owner");
            bee.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());

            // Store bee reference
            playerBees.put(player.getUniqueId(), bee.getUniqueId());

            // Play spawn effects
            bee.getWorld().spawnParticle(Particle.HEART, bee.getLocation(), 10, 0.5, 0.5, 0.5, 0.05);
            bee.getWorld().playSound(bee.getLocation(), Sound.ENTITY_BEE_LOOP, 1.0f, 1.2f);

            // Auto-mount player after short delay
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (bee.isValid() && player.isOnline()) {
                        bee.addPassenger(player);
                        player.sendMessage("§e§lBee Saddle §7» §aBee spawned! Use item again to despawn.");
                        player.sendMessage("§e§lBee Saddle §7» §7Look around to steer, §eSPRINT §7for speed, §eSNEAK §7to slow/descend!");
                    }
                }
            }.runTaskLater(plugin, 10L);

            // Start movement control and cleanup task
            startBeeControlTask(plugin, player, bee);
        }
    }

    private void startBeeControlTask(CustomItemsPlugin plugin, Player player, Bee bee) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Cleanup checks
                if (!bee.isValid()) {
                    playerBees.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                if (!player.isOnline()) {
                    bee.remove();
                    playerBees.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                // Check if player is still mounted on the bee
                if (!bee.getPassengers().contains(player)) {
                    // Player dismounted, but bee still exists - don't remove, just stop controlling
                    return;
                }

                // Movement control - apply velocity based on player input
                controlBeeMovement(player, bee, plugin);

                // Remove if too far from player (50+ blocks) - but only if not mounted
                if (bee.getPassengers().isEmpty() && bee.getLocation().distance(player.getLocation()) > 50) {
                    bee.getWorld().spawnParticle(Particle.CLOUD, bee.getLocation(), 20, 0.5, 0.5, 0.5, 0.05);
                    bee.remove();
                    playerBees.remove(player.getUniqueId());
                    player.sendMessage("§e§lBee Saddle §7» §cYour bee wandered too far and returned home!");
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L); // Run every tick for smooth movement
    }

    private void controlBeeMovement(Player player, Bee bee, CustomItemsPlugin plugin) {
        // Get movement speed from config
        double baseSpeed = plugin.getConfig().getDouble("items.bee_saddle.movement_speed", 0.5);
        double sprintMultiplier = plugin.getConfig().getDouble("items.bee_saddle.sprint_multiplier", 2.0);

        // Get player's look direction (includes pitch for vertical control)
        org.bukkit.util.Vector lookDirection = player.getLocation().getDirection();
        
        // Calculate movement speed based on sprint/sneak
        double movementSpeed = baseSpeed;
        if (player.isSprinting()) {
            movementSpeed *= sprintMultiplier;
        } else if (player.isSneaking()) {
            movementSpeed *= 0.15; // Very slow when sneaking (almost hover)
        }

        // Calculate velocity vector - bee moves in the exact direction player is looking
        org.bukkit.util.Vector velocity = lookDirection.multiply(movementSpeed);

        // Override vertical movement if player is sneaking (force down)
        if (player.isSneaking() && player.getLocation().getPitch() > -30) {
            // Sneak = go down (unless looking way up)
            velocity.setY(-0.3);
        }

        // Apply velocity to bee
        bee.setVelocity(velocity);

        // Make bee face the direction of movement for better visuals
        if (velocity.lengthSquared() > 0.01) {
            org.bukkit.util.Vector moveDir = velocity.clone().normalize();
            Location beeLoc = bee.getLocation();
            beeLoc.setDirection(moveDir);
            bee.teleport(beeLoc);
        }
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    public static void removeBee(UUID playerId) {
        if (playerBees.containsKey(playerId)) {
            UUID beeId = playerBees.get(playerId);
            Entity entity = Bukkit.getEntity(beeId);
            if (entity != null) {
                entity.remove();
            }
            playerBees.remove(playerId);
        }
    }

    public static void cleanupAllBees() {
        for (UUID beeId : playerBees.values()) {
            Entity entity = Bukkit.getEntity(beeId);
            if (entity != null) {
                entity.remove();
            }
        }
        playerBees.clear();
    }

    /**
     * Safety check: Find and remove any bees owned by this player that aren't in the map
     * This prevents duplicate bees if the map gets out of sync
     */
    private void cleanupOrphanedBees(Player player, CustomItemsPlugin plugin) {
        NamespacedKey ownerKey = new NamespacedKey(plugin, "bee_owner");
        String playerId = player.getUniqueId().toString();

        for (Entity entity : player.getWorld().getEntities()) {
            if (entity instanceof Bee) {
                Bee bee = (Bee) entity;
                if (bee.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
                    String ownerId = bee.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
                    if (playerId.equals(ownerId)) {
                        // Found a bee owned by this player
                        UUID beeId = bee.getUniqueId();
                        // Check if it's in our map
                        if (!playerBees.containsKey(player.getUniqueId()) || 
                            !playerBees.get(player.getUniqueId()).equals(beeId)) {
                            // Orphaned bee - remove it
                            for (Entity passenger : bee.getPassengers()) {
                                bee.removePassenger(passenger);
                            }
                            bee.remove();
                        }
                    }
                }
            }
        }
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