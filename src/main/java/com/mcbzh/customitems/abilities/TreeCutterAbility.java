package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.*;

public class TreeCutterAbility implements Ability {

    // Overworld logs
    private static final Set<Material> LOG_TYPES = new HashSet<>(Arrays.asList(
            Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG,
            Material.JUNGLE_LOG, Material.ACACIA_LOG, Material.DARK_OAK_LOG,
            Material.MANGROVE_LOG, Material.CHERRY_LOG,
            Material.STRIPPED_OAK_LOG, Material.STRIPPED_SPRUCE_LOG,
            Material.STRIPPED_BIRCH_LOG, Material.STRIPPED_JUNGLE_LOG,
            Material.STRIPPED_ACACIA_LOG, Material.STRIPPED_DARK_OAK_LOG,
            Material.STRIPPED_MANGROVE_LOG, Material.STRIPPED_CHERRY_LOG
    ));

    // Nether stems (logs)
    private static final Set<Material> STEM_TYPES = new HashSet<>(Arrays.asList(
            Material.CRIMSON_STEM, Material.WARPED_STEM,
            Material.STRIPPED_CRIMSON_STEM, Material.STRIPPED_WARPED_STEM
    ));

    // Overworld leaves
    private static final Set<Material> LEAF_TYPES = new HashSet<>(Arrays.asList(
            Material.OAK_LEAVES, Material.SPRUCE_LEAVES, Material.BIRCH_LEAVES,
            Material.JUNGLE_LEAVES, Material.ACACIA_LEAVES, Material.DARK_OAK_LEAVES,
            Material.MANGROVE_LEAVES, Material.CHERRY_LEAVES, Material.AZALEA_LEAVES,
            Material.FLOWERING_AZALEA_LEAVES
    ));

    // Nether "leaves" (wart blocks)
    private static final Set<Material> WART_TYPES = new HashSet<>(Arrays.asList(
            Material.NETHER_WART_BLOCK, Material.WARPED_WART_BLOCK,
            Material.SHROOMLIGHT  // Often part of huge fungi
    ));

    // Combined set of all tree materials
    private static final Set<Material> ALL_TREE_MATERIALS = new HashSet<>();

    static {
        ALL_TREE_MATERIALS.addAll(LOG_TYPES);
        ALL_TREE_MATERIALS.addAll(STEM_TYPES);
        ALL_TREE_MATERIALS.addAll(LEAF_TYPES);
        ALL_TREE_MATERIALS.addAll(WART_TYPES);
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Block block = breakEvent.getBlock();

        // Check if breaking a log/stem
        if (!LOG_TYPES.contains(block.getType()) && !STEM_TYPES.contains(block.getType())) {
            return;
        }

        // Find all connected tree blocks
        Set<Block> treeBlocks = new HashSet<>();
        findTreeBlocks(block, treeBlocks, 0);

        // Break all found blocks
        for (Block treeBlock : treeBlocks) {
            if (treeBlock.getType() != Material.AIR) {
                treeBlock.breakNaturally(player.getInventory().getItemInMainHand());
            }
        }
    }

    private void findTreeBlocks(Block block, Set<Block> found, int depth) {
        // Safety limits to prevent infinite recursion and lag
        if (depth > 150 || found.size() > 150) return;
        if (found.contains(block)) return;

        Material type = block.getType();

        // Check if this block is part of a tree
        if (!ALL_TREE_MATERIALS.contains(type)) return;

        found.add(block);

        // Search all 26 adjacent blocks (3x3x3 cube around current block)
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    Block relative = block.getRelative(x, y, z);
                    findTreeBlocks(relative, found, depth + 1);
                }
            }
        }
    }
}