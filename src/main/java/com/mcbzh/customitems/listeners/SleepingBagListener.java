package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SleepingBagListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final Map<UUID, Long> cooldowns;
    private final Map<UUID, SleepingTask> activeSleepTasks;

    public SleepingBagListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.cooldowns = new HashMap<>();
        this.activeSleepTasks = new HashMap<>();
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Check if player moved (not just looked around)
        if (event.getFrom().getX() != event.getTo().getX() ||
                event.getFrom().getY() != event.getTo().getY() ||
                event.getFrom().getZ() != event.getTo().getZ()) {

            // Cancel sleeping task if player moved
            if (activeSleepTasks.containsKey(player.getUniqueId())) {
                SleepingTask task = activeSleepTasks.remove(player.getUniqueId());
                task.cancel();

                String prefix = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.prefix", ""));
                player.sendMessage(prefix + ChatColor.RED + "You moved! Sleep cancelled.");
                player.removePotionEffect(PotionEffectType.SLOWNESS);
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) return;

        // Check if it's the sleeping bag
        if (!plugin.getItemManager().isCustomItem(item, "sleeping_bag")) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);

            String prefix = ChatColor.translateAlternateColorCodes('&',
                    plugin.getConfig().getString("messages.prefix", ""));

            // Check permission
            if (!player.hasPermission("customitems.use.sleeping_bag")) {
                String noPermMsg = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.no_permission", "&cYou don't have permission!"));
                player.sendMessage(prefix + noPermMsg);
                return;
            }

            // Check if already trying to sleep
            if (activeSleepTasks.containsKey(player.getUniqueId())) {
                player.sendMessage(prefix + ChatColor.RED + "You're already trying to sleep!");
                return;
            }

            // Check cooldown (5 seconds)
            long currentTime = System.currentTimeMillis();
            if (cooldowns.containsKey(player.getUniqueId())) {
                long timeSinceLastUse = currentTime - cooldowns.get(player.getUniqueId());
                if (timeSinceLastUse < 5000) {
                    long remaining = (5000 - timeSinceLastUse) / 1000;
                    player.sendMessage(prefix + ChatColor.RED + "Please wait " + remaining + " seconds before using the sleeping bag again!");
                    return;
                }
            }

            World world = player.getWorld();

            // Check if it's night or thundering
            if (world.getTime() < 12541 || world.getTime() >= 23458) {
                if (!world.isThundering()) {
                    player.sendMessage(prefix + ChatColor.RED + "You can only sleep at night or during thunderstorms!");
                    return;
                }
            }

            // Check if monsters are nearby (within 10 blocks)
            if (!player.getWorld().getNearbyEntities(player.getLocation(), 10, 10, 10).stream()
                    .filter(entity -> entity instanceof org.bukkit.entity.Monster)
                    .toList().isEmpty()) {
                player.sendMessage(prefix + ChatColor.RED + "You cannot sleep, there are monsters nearby!");
                return;
            }

            // Start the 2-second sleeping process
            player.sendMessage(prefix + ChatColor.YELLOW + "Stand still for 2 seconds to sleep...");

            // Apply slowness to prevent movement
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 10, false, false));

            Location startLocation = player.getLocation().clone();

            SleepingTask task = new SleepingTask(player, startLocation, currentTime);
            activeSleepTasks.put(player.getUniqueId(), task);
            task.runTaskTimer(plugin, 0L, 5L); // Check every 5 ticks (0.25 seconds)
        }
    }

    private class SleepingTask extends BukkitRunnable {
        private final Player player;
        private final Location startLocation;
        private final long startTime;
        private int ticksElapsed = 0;

        public SleepingTask(Player player, Location startLocation, long startTime) {
            this.player = player;
            this.startLocation = startLocation;
            this.startTime = startTime;
        }

        @Override
        public void run() {
            ticksElapsed += 5;

            // Show particles around player
            player.getWorld().spawnParticle(Particle.ENCHANT,
                    player.getLocation().add(0, 1, 0), 5, 0.3, 0.5, 0.3, 0);

            // Check if 2 seconds (40 ticks) have passed
            if (ticksElapsed >= 40) {
                // Remove from active tasks
                activeSleepTasks.remove(player.getUniqueId());

                // Remove slowness effect
                player.removePotionEffect(PotionEffectType.SLOWNESS);

                // Skip night/weather
                World world = player.getWorld();
                world.setTime(0);
                world.setStorm(false);
                world.setThundering(false);

                // Add cooldown
                cooldowns.put(player.getUniqueId(), startTime);

                // Success message
                String prefix = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.prefix", ""));
                player.sendMessage(prefix + ChatColor.GREEN + "You slept well! The night has passed.");

                // Play sleep effects
                player.playSound(player.getLocation(), org.bukkit.Sound.BLOCK_WOOL_PLACE, 1.0f, 1.0f);
                player.getWorld().spawnParticle(Particle.CLOUD,
                        player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.05);

                this.cancel();
            }
        }

        @Override
        public synchronized void cancel() throws IllegalStateException {
            super.cancel();
            activeSleepTasks.remove(player.getUniqueId());
        }
    }
}