package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;

public class BlockPlaceListener implements Listener {

    private final CustomItemsPlugin plugin;

    public BlockPlaceListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        Block block = event.getBlockPlaced();

        // Handle spawner placement specially - spawners use BlockStateMeta
        if (item.getType() == Material.SPAWNER && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof BlockStateMeta) {
                BlockStateMeta blockMeta = (BlockStateMeta) meta;
                if (blockMeta.getBlockState() instanceof CreatureSpawner) {
                    CreatureSpawner spawnerState = (CreatureSpawner) blockMeta.getBlockState();
                    EntityType mobType = spawnerState.getSpawnedType();

                    // Apply the mob type to the placed spawner
                    if (block.getState() instanceof CreatureSpawner) {
                        CreatureSpawner placedSpawner = (CreatureSpawner) block.getState();
                        placedSpawner.setSpawnedType(mobType);
                        placedSpawner.setDelay(20);
                        placedSpawner.setMinSpawnDelay(200);
                        placedSpawner.setMaxSpawnDelay(800);
                        placedSpawner.update(true, false);

                        String formattedMobName = formatMobName(mobType.name());
                        player.sendMessage("§a§lSpawner §7placed: §e" + formattedMobName);
                        plugin.getLogger().info("Player " + player.getName() + " placed " + formattedMobName + " spawner");
                    }
                }
            }
            // Don't register spawners as custom blocks - they handle themselves via BlockStateMeta
            return;
        }

        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        // Prevent placing certain items as blocks
        if (itemId.equals("portable_backpack") ||
                itemId.equals("ender_backpack") ||
                itemId.equals("magnet_ring") ||
                itemId.equals("teleport_pearl") ||
                itemId.equals("grappling_hook") ||
                itemId.equals("villager_mover") ||
                itemId.equals("spawner_pickaxe") ||
                itemId.equals("guardian_golem_core") ||
                itemId.equals("bee_saddle") ||
                itemId.equals("wither_bone_mace") ||
                itemId.equals("lightning_conductor_trident") ||
                itemId.equals("web_slinger_gloves") ||
                itemId.equals("anchor_chain") ||
                itemId.equals("sniffer_egg_tracker")) {
            event.setCancelled(true);
            player.sendMessage("§cThis item cannot be placed as a block!");
            return;
        }

        // Register custom block if it's a placeable custom item
        if (plugin.getCustomBlockManager().isPlaceableCustomItem(itemId)) {
            plugin.getCustomBlockManager().registerCustomBlock(block.getLocation(), itemId);
            player.sendMessage("§a§lCustom Block §7placed: §e" + formatItemName(itemId));
            plugin.getLogger().info("Player " + player.getName() + " placed custom block: " + itemId);
        }

        // Check permission
        if (!player.hasPermission("customitems.use." + itemId)) {
            return;
        }

        // Handle eternal torch - prevent item consumption
        if (itemId.equals("eternal_torch")) {
            Block placedBlock = event.getBlockPlaced();
            if (placedBlock.getType() == Material.TORCH ||
                    placedBlock.getType() == Material.WALL_TORCH ||
                    placedBlock.getType() == Material.REDSTONE_TORCH ||
                    placedBlock.getType() == Material.REDSTONE_WALL_TORCH) {

                // Mark the block as placed by eternal torch
                placedBlock.setMetadata("eternal_torch", new FixedMetadataValue(plugin, true));

                // Prevent item consumption by restoring it
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    ItemStack handItem = player.getInventory().getItemInMainHand();
                    if (handItem == null || handItem.getType() == Material.AIR) {
                        // Item was consumed, restore it
                        player.getInventory().setItemInMainHand(plugin.getItemManager().getCustomItem("eternal_torch"));
                    } else if (handItem.getAmount() < item.getAmount()) {
                        // Item amount decreased, restore it
                        handItem.setAmount(item.getAmount());
                    }
                });
            }
        }
        if ("gemming_table".equals(itemId)) {
            Block block1 = event.getBlockPlaced();

            // Register as custom block
            plugin.getCustomBlockManager().registerCustomBlock(
                    block1.getLocation(),
                    "gemming_table"
            );

            // Also register with GemmingTableManager
            plugin.getGemmingTableManager().registerTable(block1.getLocation());

            event.getPlayer().sendMessage("§a§l✓ §7Gemming Table placed!");
            event.getPlayer().playSound(
                    block1.getLocation(),
                    Sound.BLOCK_ANVIL_PLACE,
                    1.0f,
                    1.0f
            );

            plugin.getLogger().info("Gemming table placed at " + block.getLocation());
            return;
        }
    }

    private String formatItemName(String itemId) {
        String[] words = itemId.split("_");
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

    private String formatMobName(String mobType) {
        String[] words = mobType.toLowerCase().split("_");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }
}
