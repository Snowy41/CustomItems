// PlayerInteractListener.java - FIXED
package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import com.mcbzh.customitems.gui.GemmingTableGUI;
import com.mcbzh.customitems.managers.DataManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;

import java.util.*;

public class PlayerInteractListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey backpackIdKey;
    private final NamespacedKey pearlIdKey;

    // Items that should use Minecraft's native attack cooldown indicator
    private static final Set<String> COOLDOWN_ITEMS = new HashSet<>(Arrays.asList(
            "grappling_hook",
            "crimson_grappling_hook",
            "breeze_rod_dash",
            "amethyst_reveal",
            "prismarine_shard_sonar",
            "teleport_pearl",
            "spawn_compass",
            "sleeping_bag",
            "lightning_conductor_trident",
            "biome_compass",
            "medic_kit",
            "bards_lute",
            "swap_orb",
            "gamblers_coin",
            "disguise_mask",
            "chorus_fruit_staff",
            "reality_anchor",
            "firework_crossbow",
            "web_slinger_gloves",
            "anchor_chain",
            "sniffer_egg_tracker"
    ));

    public PlayerInteractListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.backpackIdKey = new NamespacedKey(plugin, "backpack_id");
        this.pearlIdKey = new NamespacedKey(plugin, "pearl_id");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();

        // ============ FIX #1: Check for gemming table FIRST, regardless of held item ============
        if (block != null && (event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            if (plugin.getCustomBlockManager().isCustomBlock(block.getLocation())) {
                String customBlockId = plugin.getCustomBlockManager().getCustomItemId(block.getLocation());

                if ("gemming_table".equals(customBlockId)) {
                    event.setCancelled(true); // Prevent vanilla smithing table GUI

                    // Open custom gemming table GUI
                    GemmingTableGUI gui = new GemmingTableGUI(plugin);
                    gui.open(player);

                    player.playSound(
                            player.getLocation(),
                            Sound.BLOCK_ENCHANTMENT_TABLE_USE,
                            1.0f,
                            1.0f
                    );

                    plugin.getLogger().info(
                            player.getName() + " opened gemming table at " + block.getLocation()
                    );

                    return; // Exit early - gemming table interaction handled
                }
            }
        }

        // Now check for item in hand
        ItemStack item = event.getItem();
        if (item == null) return;

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        Action action = event.getAction();

        // CRITICAL: Don't handle fishing rod events here - let PlayerFishListener handle them
        if (itemId.equals("grappling_hook") || itemId.equals("crimson_grappling_hook") || itemId.equals("neptunes_rod")) {
            return; // Let PlayerFishListener handle this
        }

        // Check if item is enabled
        if (!plugin.getConfig().getBoolean("items." + itemId + ".enabled", true)) {
            return;
        }

        // Check permission
        if (!player.hasPermission("customitems.use." + itemId)) {
            // Special cases
            if (!itemId.equals("villager_mover") || player.isSneaking()) {
                if (!itemId.equals("ranchers_lasso")) {
                    event.setCancelled(true);
                    player.sendMessage("§c§lYou don't have permission to use this item!");
                    return;
                }
            }
        }

        // Check cooldown using Minecraft's native cooldown system
        if (COOLDOWN_ITEMS.contains(itemId)) {
            if (player.hasCooldown(item.getType())) {
                event.setCancelled(true);
                return; // Minecraft will show the cooldown indicator
            }
        }

        // Handle specific items
        if (event.getAction() == Action.RIGHT_CLICK_AIR ||
                event.getAction() == Action.RIGHT_CLICK_BLOCK) {

            switch (itemId) {
                case "portable_backpack":
                    event.setCancelled(true);
                    openBackpack(player, item);
                    break;

                case "ender_backpack":
                    event.setCancelled(true);
                    player.openInventory(player.getEnderChest());
                    player.sendMessage("§5§lEnder Storage §7opened!");
                    break;

                // FIXED: Ender Pouch now uses ability (team stash), not ender chest
                case "ender_pouch":
                    event.setCancelled(true);
                    handleActiveAbility(player, item, itemId, event);
                    break;

                case "teleport_pearl":
                    event.setCancelled(true);
                    handleTeleportPearl(player, item);
                    break;

                case "saturation_bread":
                    event.setCancelled(true);
                    handleFoodItem(player, itemId, item);
                    break;

                case "repair_kit":
                    event.setCancelled(true);
                    handleRepairKit(player);
                    break;

                case "villager_mover":
                    // Only handle PLACING (shift + right-click) here
                    // Picking up is handled in PlayerInteractEntityListener
                    if (player.isSneaking()) {
                        event.setCancelled(true);
                        Ability ability = plugin.getAbilityManager().getAbility("villager_mover");
                        if (ability != null && ability.canUse(player)) {
                            ability.execute(player, event);
                        } else if (ability != null && !ability.canUse(player)) {
                            player.sendMessage("§c§lYou don't have permission to use the Villager Mover!");
                        }
                    }
                    break;

                case "experience_orb":
                    event.setCancelled(true);
                    handleExperienceOrb(player, item);
                    break;

                case "spawn_compass":
                    event.setCancelled(true);
                    handleSpawnCompass(player, item);
                    break;

                case "portable_crafting_table":
                    event.setCancelled(true);
                    player.openWorkbench(null, true);
                    break;

                case "sleeping_bag":
                    event.setCancelled(true);
                    handleSleepingBag(player, item);
                    break;

                case "wind_spear":
                    // Check if on cooldown FIRST
                    if (player.hasCooldown(item.getType())) {
                        event.setCancelled(true);
                        return;
                    }

                    // DON'T cancel the event - let Minecraft start the charge animation
                    // Start a repeating task to set swimming during charge
                    final int[] taskId = new int[1];
                    taskId[0] = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
                        int ticks = 0;

                        @Override
                        public void run() {
                            // Stop after 2 seconds (40 ticks) or if player isn't charging anymore
                            if (!player.isValid() || !player.isHandRaised() || ticks >= 40) {
                                Bukkit.getScheduler().cancelTask(taskId[0]);
                                player.setSwimming(false);
                                return;
                            }

                            // Keep player in swimming state while charging
                            player.setSwimming(true);
                            ticks++;
                        }
                    }, 1L, 1L); // Run every tick

                    plugin.getLogger().info("Wind spear charging started for " + player.getName());
                    break;

                case "firework_crossbow":
                    // Cancel ALL crossbow interactions
                    event.setCancelled(true);

                    // Clear loaded state from crossbow (prevent persistent charging)
                    clearCrossbowLoadedState(item);

                    // Check if already on cooldown
                    if (player.hasCooldown(item.getType())) {
                        return; // Don't do anything, cooldown indicator will show
                    }

                    // Execute the ability
                    Ability fireworkAbility = plugin.getAbilityManager().getAbility(itemId);
                    if (fireworkAbility != null && fireworkAbility.canUse(player)) {
                        fireworkAbility.execute(player, event);

                        // Set cooldown
                        long cooldownMs = fireworkAbility.getCooldown();
                        if (cooldownMs > 0) {
                            int cooldownTicks = (int) (cooldownMs / 50);
                            player.setCooldown(item.getType(), cooldownTicks);
                            plugin.getAbilityManager().setCooldown(player, itemId, cooldownMs);
                        }
                    }
                    break;
                case "web_slinger_gloves":
                case "anchor_chain":
                case "sniffer_egg_tracker":
                    plugin.getLogger().info("Handling ability: " + itemId + " for player: " + player.getName());
                    event.setCancelled(true);

                    // Execute ability FIRST to check if it should trigger cooldown
                    Ability ability = plugin.getAbilityManager().getAbility(itemId);
                    if (ability == null) return;

                    if (!ability.canUse(player)) {
                        player.sendMessage("§c§lYou cannot use this ability right now!");
                        return;
                    }

                    // For web_slinger_gloves, we need special handling
                    if (itemId.equals("web_slinger_gloves")) {
                        // Check if there's a valid target BEFORE applying cooldown
                        RayTraceResult blockResult = player.rayTraceBlocks(20);
                        RayTraceResult entityResult = player.getWorld().rayTraceEntities(
                                player.getEyeLocation(),
                                player.getEyeLocation().getDirection(),
                                20,
                                entity -> entity instanceof org.bukkit.entity.LivingEntity && entity != player
                        );

                        // If nothing hit, don't execute or apply cooldown
                        if (blockResult == null && entityResult == null) {
                            player.sendMessage("§c§lNo target in range!");
                            return; // Exit without cooldown
                        }
                    }

                    // Execute ability
                    ability.execute(player, event);

                    // Set cooldown only if we got this far
                    long cooldownMs = ability.getCooldown();
                    if (cooldownMs > 0) {
                        int cooldownTicks = (int) (cooldownMs / 50);
                        player.setCooldown(item.getType(), cooldownTicks);
                        plugin.getAbilityManager().setCooldown(player, itemId, cooldownMs);
                    }
                    break;
                case "breeze_rod_dash":
                case "amethyst_reveal":
                case "prismarine_shard_sonar":
                case "trial_key_ring":
                case "biome_compass":
                case "medic_kit":
                case "bards_lute":
                case "swap_orb":
                case "gamblers_coin":
                case "disguise_mask":
                case "chorus_fruit_staff":
                case "reality_anchor":
                    // DEBUG: Add logging to see if this is being reached
                    plugin.getLogger().info("Handling ability: " + itemId + " for player: " + player.getName());
                    event.setCancelled(true);
                    handleActiveAbility(player, item, itemId, event);
                    break;

                case "honey_regeneration_potion":
                    event.setCancelled(true);
                    Ability ability1 = plugin.getAbilityManager().getAbility(itemId);
                    if (ability1 != null) {
                        ability1.execute(player, event);
                    }
                    break;
            }
        }

        // Execute ability if exists (but NOT for fishing rods or items already handled above)
        if (!isAlreadyHandled(itemId)) {
            Ability ability = plugin.getAbilityManager().getAbility(itemId);
            if (ability != null && ability.canUse(player)) {

                // Check cooldown for non-visual cooldown items
                if (!COOLDOWN_ITEMS.contains(itemId) && plugin.getAbilityManager().hasCooldown(player, itemId)) {
                    long remaining = plugin.getAbilityManager().getRemainingCooldown(player, itemId) / 1000;
                    player.sendMessage("§c§lCooldown: " + remaining + " seconds remaining!");
                    event.setCancelled(true);
                    return;
                }

                ability.execute(player, event);

                if (ability.getCooldown() > 0) {
                    plugin.getAbilityManager().setCooldown(player, itemId, ability.getCooldown());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerConsumeItem(org.bukkit.event.player.PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) return;

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        // Prevent consuming custom items that shouldn't be eaten
        if (itemId.equals("web_slinger_gloves") ||
                itemId.equals("spider_eye_pendant") ||
                itemId.equals("gamblers_coin")) {  // Add any other items that shouldn't be consumed
            event.setCancelled(true);
            player.sendMessage("§c§lThis item cannot be consumed!");
        }
    }

    /**
     * Clear the loaded state from a crossbow to prevent persistent charging
     */
    private void clearCrossbowLoadedState(ItemStack crossbow) {
        if (crossbow == null || crossbow.getType() != Material.CROSSBOW) return;

        ItemMeta meta = crossbow.getItemMeta();
        if (meta instanceof org.bukkit.inventory.meta.CrossbowMeta) {
            org.bukkit.inventory.meta.CrossbowMeta crossbowMeta = (org.bukkit.inventory.meta.CrossbowMeta) meta;

            // Clear all charged projectiles
            if (crossbowMeta.hasChargedProjectiles()) {
                crossbowMeta.setChargedProjectiles(new java.util.ArrayList<>());
                crossbow.setItemMeta(crossbowMeta);
            }
        }
    }

    private boolean isAlreadyHandled(String itemId) {
        return itemId.equals("portable_backpack") ||
                itemId.equals("ender_backpack") ||
                itemId.equals("ender_pouch") ||
                itemId.equals("teleport_pearl") ||
                itemId.equals("saturation_bread") ||
                itemId.equals("repair_kit") ||
                itemId.equals("experience_orb") ||
                itemId.equals("villager_mover") ||
                itemId.equals("spawn_compass") ||
                itemId.equals("eternal_torch") ||
                itemId.equals("portable_crafting_table") ||
                itemId.equals("sleeping_bag") ||
                itemId.equals("breeze_rod_dash") ||
                itemId.equals("amethyst_reveal") ||
                itemId.equals("prismarine_shard_sonar") ||
                itemId.equals("trial_key_ring") ||
                itemId.equals("honey_regeneration_potion") ||
                itemId.equals("grappling_hook") ||
                itemId.equals("crimson_grappling_hook") ||
                itemId.equals("neptunes_rod") ||
                itemId.equals("biome_compass") ||
                itemId.equals("medic_kit") ||
                itemId.equals("bards_lute") ||
                itemId.equals("swap_orb") ||
                itemId.equals("gamblers_coin") ||
                itemId.equals("disguise_mask") ||
                itemId.equals("chorus_fruit_staff") ||
                itemId.equals("reality_anchor") ||
                itemId.equals("firework_crossbow") ||
                itemId.equals("web_slinger_gloves") ||
                itemId.equals("anchor_chain") ||
                itemId.equals("sniffer_egg_tracker") ||
                itemId.equals("wind_spear");
    }

    private void handleActiveAbility(Player player, ItemStack item, String itemId, PlayerInteractEvent event) {
        Ability ability = plugin.getAbilityManager().getAbility(itemId);
        if (ability == null) return;

        if (!ability.canUse(player)) {
            player.sendMessage("§c§lYou cannot use this ability right now!");
            return;
        }

        // Execute ability
        ability.execute(player, event);

        // Set cooldown using Minecraft's native system
        long cooldownMs = ability.getCooldown();
        if (cooldownMs > 0) {
            int cooldownTicks = (int) (cooldownMs / 50); // Convert ms to ticks
            player.setCooldown(item.getType(), cooldownTicks);

            // Also set in ability manager for tracking
            plugin.getAbilityManager().setCooldown(player, itemId, cooldownMs);
        }
    }

    @EventHandler
    public void onPlayerItemHeld(org.bukkit.event.player.PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());

        if (newItem != null && "firework_crossbow".equals(plugin.getItemManager().getCustomItemId(newItem))) {
            clearCrossbowLoadedState(newItem);
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
        ItemStack mainHand = event.getMainHandItem();
        ItemStack offHand = event.getOffHandItem();

        // Clear crossbow loaded state when switching
        if (mainHand != null && "firework_crossbow".equals(plugin.getItemManager().getCustomItemId(mainHand))) {
            clearCrossbowLoadedState(mainHand);
        }
        if (offHand != null && "firework_crossbow".equals(plugin.getItemManager().getCustomItemId(offHand))) {
            clearCrossbowLoadedState(offHand);
        }
    }

    // ==================== BACKPACK IMPLEMENTATION ====================

    private void openBackpack(Player player, ItemStack backpackItem) {
        // FIXED: Check if player already has a backpack open
        if (player.hasMetadata("current_backpack_id")) {
            player.sendMessage("§c§lPlease close your current backpack first!");
            return;
        }

        // FIXED: Ensure backpack ID is set BEFORE opening
        String backpackId = getOrCreateBackpackId(backpackItem);

        // Update the item in player's hand to ensure ID is saved
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand != null && itemInHand.isSimilar(backpackItem)) {
            player.getInventory().setItemInMainHand(backpackItem);
        } else {
            ItemStack itemInOffHand = player.getInventory().getItemInOffHand();
            if (itemInOffHand != null && itemInOffHand.isSimilar(backpackItem)) {
                player.getInventory().setItemInOffHand(backpackItem);
            }
        }

        DataManager dataManager = plugin.getDataManager();
        ItemStack[] contents = dataManager.loadBackpackData(player.getUniqueId(), backpackId);

        Inventory backpack = Bukkit.createInventory(player, 27, "§e§lPortable Backpack");
        backpack.setContents(contents);

        player.setMetadata("current_backpack_id", new org.bukkit.metadata.FixedMetadataValue(plugin, backpackId));
        player.openInventory(backpack);

        plugin.getLogger().info("Opened backpack " + backpackId + " for player " + player.getName());
    }

    private String getOrCreateBackpackId(ItemStack backpack) {
        if (backpack == null || !backpack.hasItemMeta()) {
            String newId = UUID.randomUUID().toString();
            plugin.getLogger().warning("Creating backpack without item meta: " + newId);
            return newId;
        }

        ItemMeta meta = backpack.getItemMeta();

        if (meta.getPersistentDataContainer().has(backpackIdKey, PersistentDataType.STRING)) {
            String existingId = meta.getPersistentDataContainer().get(backpackIdKey, PersistentDataType.STRING);
            plugin.getLogger().info("Using existing backpack ID: " + existingId);
            return existingId;
        } else {
            String newId = UUID.randomUUID().toString();
            meta.getPersistentDataContainer().set(backpackIdKey, PersistentDataType.STRING, newId);
            backpack.setItemMeta(meta);
            plugin.getLogger().info("Created new backpack ID: " + newId);
            return newId;
        }
    }

    // ==================== TELEPORT PEARL ====================

    private void handleTeleportPearl(Player player, ItemStack item) {
        String pearlId = getOrCreatePearlId(item);
        DataManager dataManager = plugin.getDataManager();

        if (player.isSneaking()) {
            DataManager.TeleportPearlData data = dataManager.loadTeleportLocation(player.getUniqueId(), pearlId);

            if (data == null) {
                player.sendMessage("§c§lNo home location set!");
                return;
            }

            org.bukkit.World world = Bukkit.getWorld(data.worldName);
            if (world == null) {
                player.sendMessage("§c§lHome world no longer exists!");
                return;
            }

            Location loc = new Location(world, data.x, data.y, data.z, data.yaw, data.pitch);
            player.teleport(loc);
            player.sendMessage("§a§lTeleported to home!");

            long cooldownMs = plugin.getConfig().getLong("items.teleport_pearl.cooldown", 30) * 1000;
            int cooldownTicks = (int) (cooldownMs / 50);
            player.setCooldown(item.getType(), cooldownTicks);
            plugin.getAbilityManager().setCooldown(player, "teleport_pearl", cooldownMs);
        } else {
            Location loc = player.getLocation();
            dataManager.saveTeleportLocation(player.getUniqueId(), pearlId, loc.getWorld().getName(),
                    loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
            player.sendMessage("§a§lHome location set!");
        }
    }

    private String getOrCreatePearlId(ItemStack pearl) {
        if (pearl == null || !pearl.hasItemMeta()) {
            return UUID.randomUUID().toString();
        }

        ItemMeta meta = pearl.getItemMeta();

        if (meta.getPersistentDataContainer().has(pearlIdKey, PersistentDataType.STRING)) {
            return meta.getPersistentDataContainer().get(pearlIdKey, PersistentDataType.STRING);
        } else {
            String newId = UUID.randomUUID().toString();
            meta.getPersistentDataContainer().set(pearlIdKey, PersistentDataType.STRING, newId);
            pearl.setItemMeta(meta);
            return newId;
        }
    }

    @EventHandler
    public void onPlayerDropItem(org.bukkit.event.player.PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        if ("firework_crossbow".equals(plugin.getItemManager().getCustomItemId(item))) {
            clearCrossbowLoadedState(item);
        }
    }

    // ==================== OTHER HANDLERS ====================

    private void handleFoodItem(Player player, String itemId, ItemStack item) {
        if (itemId.equals("saturation_bread")) {
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
            player.sendMessage("§a§lYou feel full!");
            consumeItem(player, item);
        }
    }

    private void handleRepairKit(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand == null || itemInHand.getType() == Material.AIR) {
            player.sendMessage("§c§lHold an item to repair!");
            return;
        }

        ItemMeta meta = itemInHand.getItemMeta();
        if (meta instanceof Damageable) {
            Damageable damageable = (Damageable) meta;
            if (damageable.getDamage() == 0) {
                player.sendMessage("§c§lThis item is already at full durability!");
                return;
            }

            damageable.setDamage(0);
            itemInHand.setItemMeta(meta);
            player.sendMessage("§a§lItem repaired!");
        } else {
            player.sendMessage("§c§lThis item cannot be repaired!");
        }
    }

    private void handleExperienceOrb(Player player, ItemStack item) {
        player.giveExpLevels(10);
        player.sendMessage("§a§lYou gained 10 experience levels!");
        consumeItem(player, item);
    }

    private void handleSpawnCompass(Player player, ItemStack item) {
        Location spawn = player.getWorld().getSpawnLocation();
        if (player.isSneaking()) {
            player.teleport(spawn);
            player.sendMessage("§a§lTeleported to spawn!");

            long cooldownMs = 10000;
            int cooldownTicks = (int) (cooldownMs / 50);
            player.setCooldown(item.getType(), cooldownTicks);
            plugin.getAbilityManager().setCooldown(player, "spawn_compass", cooldownMs);
        } else {
            player.setCompassTarget(spawn);
            player.sendMessage("§a§lCompass now points to spawn!");
        }
    }

    private void handleSleepingBag(Player player, ItemStack item) {
        if (player.getWorld().getTime() >= 0 && player.getWorld().getTime() < 12300) {
            player.sendMessage("§c§lYou can only sleep at night!");
            return;
        }

        player.getWorld().setTime(0);
        player.sendMessage("§a§lYou slept and skipped the night!");

        long cooldownMs = plugin.getConfig().getLong("items.sleeping_bag.cooldown", 5) * 1000;
        int cooldownTicks = (int) (cooldownMs / 50);
        player.setCooldown(item.getType(), cooldownTicks);
        plugin.getAbilityManager().setCooldown(player, "sleeping_bag", cooldownMs);
    }

    private void consumeItem(Player player, ItemStack item) {
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
    }
}