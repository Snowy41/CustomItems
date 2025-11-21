package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class LumberCharmAbility implements Ability {

    private static final Random random = new Random();

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Material blockType = breakEvent.getBlock().getType();

        // Check if it's a log
        if (isLog(blockType)) {
            // 25% chance for extra saplings/sticks
            if (random.nextDouble() < 0.25) {
                Material saplingType = getSaplingType(blockType);
                if (saplingType != null) {
                    breakEvent.getBlock().getWorld().dropItemNaturally(
                            breakEvent.getBlock().getLocation(),
                            new ItemStack(saplingType, 1)
                    );
                }

                // Also drop extra sticks
                breakEvent.getBlock().getWorld().dropItemNaturally(
                        breakEvent.getBlock().getLocation(),
                        new ItemStack(Material.STICK, random.nextInt(2) + 1)
                );
            }

            // Small chance (5%) for golden apple from oak
            if (blockType == Material.OAK_LOG || blockType == Material.STRIPPED_OAK_LOG) {
                if (random.nextDouble() < 0.05) {
                    breakEvent.getBlock().getWorld().dropItemNaturally(
                            breakEvent.getBlock().getLocation(),
                            new ItemStack(Material.GOLDEN_APPLE, 1)
                    );
                    player.sendMessage("§6§l✦ §eLumber Charm blessed you with a Golden Apple!");
                }
            }
        }
    }

    private boolean isLog(Material material) {
        String name = material.name();
        return name.contains("LOG") && !name.contains("STRIPPED");
    }

    private Material getSaplingType(Material logType) {
        switch (logType) {
            case OAK_LOG:
            case STRIPPED_OAK_LOG:
                return Material.OAK_SAPLING;
            case SPRUCE_LOG:
            case STRIPPED_SPRUCE_LOG:
                return Material.SPRUCE_SAPLING;
            case BIRCH_LOG:
            case STRIPPED_BIRCH_LOG:
                return Material.BIRCH_SAPLING;
            case JUNGLE_LOG:
            case STRIPPED_JUNGLE_LOG:
                return Material.JUNGLE_SAPLING;
            case ACACIA_LOG:
            case STRIPPED_ACACIA_LOG:
                return Material.ACACIA_SAPLING;
            case DARK_OAK_LOG:
            case STRIPPED_DARK_OAK_LOG:
                return Material.DARK_OAK_SAPLING;
            case MANGROVE_LOG:
            case STRIPPED_MANGROVE_LOG:
                return Material.MANGROVE_PROPAGULE;
            case CHERRY_LOG:
            case STRIPPED_CHERRY_LOG:
                return Material.CHERRY_SAPLING;
            default:
                return null;
        }
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 0;
    }
}
