package com.mcbzh.customitems.utils;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class VisualEffectsUtil {

    /**
     * Play visual effect for Auto-Smelt Pickaxe
     */
    public static void playAutoSmeltEffect(Location location) {
        World world = location.getWorld();
        if (world == null) return;

        // Fire particles
        world.spawnParticle(Particle.FLAME, location.add(0.5, 0.5, 0.5), 15, 0.3, 0.3, 0.3, 0.02);
        world.spawnParticle(Particle.LAVA, location, 3, 0.3, 0.3, 0.3, 0);

        // Sound effect
        world.playSound(location, Sound.BLOCK_FIRE_AMBIENT, 0.5f, 1.5f);
    }

    /**
     * Play visual effect for Tree Cutter Axe
     */
    public static void playTreeCutterEffect(Location location) {
        World world = location.getWorld();
        if (world == null) return;

        // Leaf particles with upward motion
        world.spawnParticle(Particle.PALE_OAK_LEAVES, location.add(0.5, 0.5, 0.5), 30, 1.0, 2.0, 1.0, 0);
        world.spawnParticle(Particle.BLOCK_CRUMBLE, location, 20, 0.5, 0.5, 0.5, 0, Material.OAK_LOG.createBlockData());

        // Wood breaking sound
        world.playSound(location, Sound.BLOCK_WOOD_BREAK, 1.0f, 0.8f);
    }

    /**
     * Play visual effect for Vein Miner Pickaxe
     */
    public static void playVeinMinerEffect(Location location, Material blockType) {
        World world = location.getWorld();
        if (world == null) return;

        // Sparkle particles
        world.spawnParticle(Particle.CRIT, location.add(0.5, 0.5, 0.5), 25, 0.4, 0.4, 0.4, 0.1);
        world.spawnParticle(Particle.BLOCK_CRUMBLE, location, 15, 0.3, 0.3, 0.3, 0, blockType.createBlockData());

        // Magical sound
        world.playSound(location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.8f);
    }

    /**
     * Play visual effect for Magnet Ring
     */
    public static void playMagnetEffect(Player player, Location itemLocation) {
        World world = player.getWorld();

        // Draw a particle line from item to player
        Vector direction = player.getLocation().toVector().subtract(itemLocation.toVector()).normalize();
        double distance = player.getLocation().distance(itemLocation);

        for (double i = 0; i < distance; i += 0.5) {
            Location particleLoc = itemLocation.clone().add(direction.clone().multiply(i));
            world.spawnParticle(Particle.ENCHANT, particleLoc, 1, 0, 0, 0, 0,
                    new Particle.DustOptions(Color.YELLOW, 0.8f));
        }

        // Soft magnetic sound
        world.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
    }

    /**
     * Play visual effect for Grappling Hook
     */
    public static void playGrapplingHookEffect(Player player, Location hookLocation) {
        World world = player.getWorld();

        // Chain particles from player to hook point
        Vector direction = hookLocation.toVector().subtract(player.getEyeLocation().toVector()).normalize();
        double distance = player.getEyeLocation().distance(hookLocation);

        for (double i = 0; i < distance; i += 0.3) {
            Location particleLoc = player.getEyeLocation().add(direction.clone().multiply(i));
            world.spawnParticle(Particle.CRIT, particleLoc, 1, 0, 0, 0, 0);
        }

        // Hook sound
        world.playSound(hookLocation, Sound.ENTITY_FISHING_BOBBER_THROW, 1.0f, 0.8f);
    }

    /**
     * Play visual effect for Teleport Pearl
     */
    public static void playTeleportEffect(Location from, Location to) {
        World world = from.getWorld();
        if (world == null) return;

        // Particles at departure
        world.spawnParticle(Particle.PORTAL, from, 50, 0.5, 1.0, 0.5, 0.5);
        world.spawnParticle(Particle.REVERSE_PORTAL, from, 30, 0.3, 0.8, 0.3, 0.1);

        // Particles at arrival
        world.spawnParticle(Particle.PORTAL, to, 50, 0.5, 1.0, 0.5, 0.5);
        world.spawnParticle(Particle.REVERSE_PORTAL, to, 30, 0.3, 0.8, 0.3, 0.1);

        // Teleport sounds
        world.playSound(from, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        world.playSound(to, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
    }

    /**
     * Play visual effect for Speed Boots
     */
    public static void playSpeedBootsEffect(Player player) {
        Location location = player.getLocation();
        World world = player.getWorld();

        // Trail particles behind player
        Vector direction = location.getDirection().multiply(-0.5);
        Location particleLoc = location.add(direction);

        world.spawnParticle(Particle.CLOUD, particleLoc, 3, 0.1, 0, 0.1, 0);
        world.spawnParticle(Particle.CRIT, particleLoc, 1, 0.2, 0, 0.2, 0);
    }

    /**
     * Play visual effect for Night Vision Goggles
     */
    public static void playNightVisionEffect(Player player) {
        Location location = player.getEyeLocation();
        World world = player.getWorld();

        // Subtle glowing particles
        world.spawnParticle(Particle.GLOW, location, 2, 0.3, 0.3, 0.3, 0);
    }

    /**
     * Play visual effect for Auto-Replant Hoe
     */
    public static void playAutoReplantEffect(Location location) {
        World world = location.getWorld();
        if (world == null) return;

        // Growing particles
        world.spawnParticle(Particle.COMPOSTER, location.add(0.5, 0.5, 0.5), 10, 0.3, 0.3, 0.3, 0);
        world.spawnParticle(Particle.HAPPY_VILLAGER, location, 5, 0.3, 0.3, 0.3, 0);

        // Planting sound
        world.playSound(location, Sound.ITEM_HOE_TILL, 0.5f, 1.2f);
    }

    /**
     * Play visual effect for Backpack opening
     */
    public static void playBackpackOpenEffect(Player player) {
        Location location = player.getLocation();
        World world = player.getWorld();

        // Chest opening particles
        world.spawnParticle(Particle.SMOKE, location.add(0, 1, 0), 10, 0.3, 0.3, 0.3, 0.02);

        // Chest sound
        world.playSound(location, Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
    }

    /**
     * Play visual effect for Ender Backpack opening
     */
    public static void playEnderBackpackOpenEffect(Player player) {
        Location location = player.getLocation();
        World world = player.getWorld();

        // Ender particles
        world.spawnParticle(Particle.PORTAL, location.add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.5);
        world.spawnParticle(Particle.REVERSE_PORTAL, location, 10, 0.2, 0.3, 0.2, 0.1);

        // Ender chest sound
        world.playSound(location, Sound.BLOCK_ENDER_CHEST_OPEN, 1.0f, 1.0f);
    }

    /**
     * Play visual effect for Experience Orb
     */
    public static void playExperienceOrbEffect(Player player) {
        Location location = player.getLocation().add(0, 1, 0);
        World world = player.getWorld();

        // Experience particles spiraling upward
        for (int i = 0; i < 20; i++) {
            double angle = (i / 20.0) * 2 * Math.PI;
            double radius = 0.5;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);
            double y = i * 0.1;

            Location particleLoc = location.clone().add(x, y, z);
            world.spawnParticle(Particle.ENCHANT, particleLoc, 1, 0, 0, 0, 0);
        }

        // Level up sound
        world.playSound(location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
    }

    /**
     * Play visual effect for Repair Kit
     */
    public static void playRepairKitEffect(Player player) {
        Location location = player.getLocation().add(0, 1, 0);
        World world = player.getWorld();

        // Sparkle particles
        world.spawnParticle(Particle.FIREWORK, location, 30, 0.3, 0.3, 0.3, 0.1);
        world.spawnParticle(Particle.CRIT, location, 15, 0.3, 0.3, 0.3, 0);

        // Anvil sound
        world.playSound(location, Sound.BLOCK_ANVIL_USE, 0.5f, 1.5f);
    }

    /**
     * Play visual effect for Spawn Compass teleport
     */
    public static void playSpawnCompassEffect(Location from, Location to) {
        playTeleportEffect(from, to);
    }

    /**
     * Play visual effect for Eternal Torch placement
     */
    public static void playEternalTorchEffect(Location location) {
        World world = location.getWorld();
        if (world == null) return;

        // Golden glow particles
        world.spawnParticle(Particle.END_ROD, location.add(0.5, 0.5, 0.5), 15, 0.1, 0.2, 0.1, 0.02);
        world.spawnParticle(Particle.FLAME, location, 5, 0.1, 0.1, 0.1, 0);

        // Magical sound
        world.playSound(location, Sound.BLOCK_BEACON_ACTIVATE, 0.3f, 2.0f);
    }

    /**
     * Play visual effect when player receives a rare drop
     */
    public static void playRareDropEffect(Player player, Location location) {
        World world = player.getWorld();

        // Celebration particles
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, location, 20, 0.5, 0.5, 0.5, 0.1);
        world.spawnParticle(Particle.END_ROD, location, 10, 0.3, 0.5, 0.3, 0.05);

        // Victory sound
        world.playSound(location, Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.8f);
        world.playSound(location, Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 2.0f);
    }

    /**
     * Create a circular particle effect
     */
    public static void playCircleEffect(Location center, Particle particle, double radius, int points) {
        World world = center.getWorld();
        if (world == null) return;

        for (int i = 0; i < points; i++) {
            double angle = (i / (double) points) * 2 * Math.PI;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            Location particleLoc = center.clone().add(x, 0, z);
            world.spawnParticle(particle, particleLoc, 1, 0, 0, 0, 0);
        }
    }

    /**
     * Create a helix/spiral particle effect
     */
    public static void playHelixEffect(Location start, double height, Particle particle, int density) {
        World world = start.getWorld();
        if (world == null) return;

        for (int i = 0; i < density; i++) {
            double angle = (i / (double) density) * 4 * Math.PI;
            double radius = 0.5;
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);
            double y = (i / (double) density) * height;

            Location particleLoc = start.clone().add(x, y, z);
            world.spawnParticle(particle, particleLoc, 1, 0, 0, 0, 0);
        }
    }
}