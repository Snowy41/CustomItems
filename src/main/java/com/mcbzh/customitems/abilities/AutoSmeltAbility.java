package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class AutoSmeltAbility implements Ability {

    private static final Map<Material, Material> SMELT_MAP = new HashMap<>();

    static {
        // Ores
        SMELT_MAP.put(Material.IRON_ORE, Material.IRON_INGOT);
        SMELT_MAP.put(Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT);
        SMELT_MAP.put(Material.GOLD_ORE, Material.GOLD_INGOT);
        SMELT_MAP.put(Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT);
        SMELT_MAP.put(Material.COPPER_ORE, Material.COPPER_INGOT);
        SMELT_MAP.put(Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT);
        SMELT_MAP.put(Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP);

        // Stone variants - mining stone drops cobblestone, which smelts to stone
        SMELT_MAP.put(Material.STONE, Material.STONE); // Stone drops cobblestone → stone
        SMELT_MAP.put(Material.COBBLESTONE, Material.STONE); // For consistency if cobblestone is mined
        SMELT_MAP.put(Material.COBBLED_DEEPSLATE, Material.DEEPSLATE);
        SMELT_MAP.put(Material.DEEPSLATE, Material.DEEPSLATE); // Deepslate drops cobbled deepslate → deepslate

        // Other smeltable blocks
        SMELT_MAP.put(Material.SAND, Material.GLASS);
        SMELT_MAP.put(Material.CLAY, Material.TERRACOTTA);
        SMELT_MAP.put(Material.NETHERRACK, Material.NETHER_BRICK);
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Material blockType = breakEvent.getBlock().getType();

        if (SMELT_MAP.containsKey(blockType)) {
            breakEvent.setDropItems(false);

            Material smeltedMaterial = SMELT_MAP.get(blockType);
            ItemStack smeltedItem = new ItemStack(smeltedMaterial, 1);

            breakEvent.getBlock().getWorld().dropItemNaturally(
                    breakEvent.getBlock().getLocation(),
                    smeltedItem
            );
        }
    }
}
