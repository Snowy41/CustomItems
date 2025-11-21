package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.HashMap;
import java.util.Map;

public class AutoReplantAbility implements Ability {

    private static final Map<Material, Material> CROP_TO_SEED = new HashMap<>();

    static {
        CROP_TO_SEED.put(Material.WHEAT, Material.WHEAT);
        CROP_TO_SEED.put(Material.CARROTS, Material.CARROT);
        CROP_TO_SEED.put(Material.POTATOES, Material.POTATO);
        CROP_TO_SEED.put(Material.BEETROOTS, Material.BEETROOT);
        CROP_TO_SEED.put(Material.NETHER_WART, Material.NETHER_WART);
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;

        BlockBreakEvent breakEvent = (BlockBreakEvent) event;
        Block block = breakEvent.getBlock();
        Material cropType = block.getType();

        if (!CROP_TO_SEED.containsKey(cropType)) return;

        // Check if crop is fully grown
        if (block.getBlockData() instanceof Ageable) {
            Ageable ageable = (Ageable) block.getBlockData();

            if (ageable.getAge() == ageable.getMaximumAge()) {
                // Replant the crop
                block.setType(cropType);

                Ageable newCrop = (Ageable) block.getBlockData();
                newCrop.setAge(0);
                block.setBlockData(newCrop);
            }
        }
    }
}
