package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class FortuneCharmAbility implements Ability {

    private static final Random random = new Random();

    private static final Set<Material> ORES = new HashSet<>(Arrays.asList(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.NETHER_GOLD_ORE, Material.NETHER_QUARTZ_ORE,
            Material.ANCIENT_DEBRIS
    ));

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Material blockType = breakEvent.getBlock().getType();

        // Check if it's an ore
        if (!ORES.contains(blockType)) return;

        // 15% chance for double drops
        if (random.nextDouble() < 0.15) {
            // Get the drops that would normally occur
            Collection<ItemStack> drops = breakEvent.getBlock().getDrops(player.getInventory().getItemInMainHand());

            // Drop duplicate items
            for (ItemStack drop : drops) {
                breakEvent.getBlock().getWorld().dropItemNaturally(
                        breakEvent.getBlock().getLocation(),
                        drop.clone()
                );
            }

            player.sendMessage("§b§l✦ §eFortune Charm doubled your ore drops!");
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
