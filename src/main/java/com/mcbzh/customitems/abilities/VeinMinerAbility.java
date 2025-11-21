package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.*;

public class VeinMinerAbility implements Ability {

    private static final Set<Material> ORE_TYPES = new HashSet<>(Arrays.asList(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.NETHER_GOLD_ORE, Material.NETHER_QUARTZ_ORE,
            Material.ANCIENT_DEBRIS
    ));

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Block block = breakEvent.getBlock();

        if (!ORE_TYPES.contains(block.getType())) return;

        Material targetOre = block.getType();
        Set<Block> vein = new HashSet<>();
        findVein(block, targetOre, vein, 0);

        // Track total XP to give
        int totalXP = 0;

        // First block is already being broken by the event, so skip it
        for (Block oreBlock : vein) {
            if (oreBlock.equals(block)) continue; // Skip the original block

            if (oreBlock.getType() == targetOre) {
                // Calculate XP for this ore block
                int xp = getOreExperience(targetOre);
                totalXP += xp;

                // Break the block naturally to drop items
                oreBlock.breakNaturally(player.getInventory().getItemInMainHand());
            }
        }

        // Add XP from the original block (the one from the event)
        totalXP += getOreExperience(targetOre);

        // Give all accumulated XP to the player
        if (totalXP > 0) {
            player.giveExp(totalXP);
        }
    }

    private void findVein(Block block, Material targetOre, Set<Block> found, int depth) {
        if (depth > 50 || found.size() > 50) return;
        if (found.contains(block)) return;
        if (block.getType() != targetOre) return;

        found.add(block);

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    Block relative = block.getRelative(x, y, z);
                    findVein(relative, targetOre, found, depth + 1);
                }
            }
        }
    }

    /**
     * Get the experience points that should be dropped for mining this ore
     * Based on vanilla Minecraft XP values
     */
    private int getOreExperience(Material ore) {
        switch (ore) {
            // Coal: 0-2 XP (average 1)
            case COAL_ORE:
            case DEEPSLATE_COAL_ORE:
                return randomRange(0, 2);

            // Diamond: 3-7 XP (average 5)
            case DIAMOND_ORE:
            case DEEPSLATE_DIAMOND_ORE:
                return randomRange(3, 7);

            // Emerald: 3-7 XP (average 5)
            case EMERALD_ORE:
            case DEEPSLATE_EMERALD_ORE:
                return randomRange(3, 7);

            // Lapis: 2-5 XP (average 3.5)
            case LAPIS_ORE:
            case DEEPSLATE_LAPIS_ORE:
                return randomRange(2, 5);

            // Redstone: 1-5 XP (average 3)
            case REDSTONE_ORE:
            case DEEPSLATE_REDSTONE_ORE:
                return randomRange(1, 5);

            // Nether Gold: 0-1 XP (average 0.5)
            case NETHER_GOLD_ORE:
                return randomRange(0, 1);

            // Nether Quartz: 2-5 XP (average 3.5)
            case NETHER_QUARTZ_ORE:
                return randomRange(2, 5);

            // Ancient Debris: No XP in vanilla
            case ANCIENT_DEBRIS:
                return 0;

            // Iron, Gold, Copper: No XP (need to be smelted)
            case IRON_ORE:
            case DEEPSLATE_IRON_ORE:
            case GOLD_ORE:
            case DEEPSLATE_GOLD_ORE:
            case COPPER_ORE:
            case DEEPSLATE_COPPER_ORE:
                return 0;

            default:
                return 0;
        }
    }

    /**
     * Get a random integer between min and max (inclusive)
     */
    private int randomRange(int min, int max) {
        if (min == max) return min;
        return min + (int) (Math.random() * ((max - min) + 1));
    }
}