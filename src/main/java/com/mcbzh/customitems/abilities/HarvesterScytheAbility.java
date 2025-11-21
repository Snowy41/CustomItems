package com.mcbzh.customitems.abilities;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class HarvesterScytheAbility implements Ability {

    private static final Set<Material> CROPS = new HashSet<>(Arrays.asList(
            Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS,
            Material.NETHER_WART, Material.COCOA, Material.SWEET_BERRY_BUSH
    ));

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        Block clickedBlock = interactEvent.getClickedBlock();

        if (clickedBlock == null) return;

        Location center = clickedBlock.getLocation();
        int harvested = 0;

        // Harvest 3x3 area
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block block = center.clone().add(x, 0, z).getBlock();

                if (CROPS.contains(block.getType())) {
                    if (isFullyGrown(block)) {
                        harvestAndReplant(player, block);
                        harvested++;
                    }
                }
            }
        }

        if (harvested > 0) {
            player.sendMessage("§6§lHarvester Scythe §7harvested §e" + harvested + " §7crops!");
        }
    }

    private boolean isFullyGrown(Block block) {
        if (block.getBlockData() instanceof Ageable) {
            Ageable ageable = (Ageable) block.getBlockData();
            return ageable.getAge() == ageable.getMaximumAge();
        }
        return false;
    }

    private void harvestAndReplant(Player player, Block block) {
        Material cropType = block.getType();

        // Break the crop (drops items naturally)
        block.breakNaturally(player.getInventory().getItemInMainHand());

        // Find seeds/replant item in player's inventory
        Material replantMaterial = getReplantMaterial(cropType);

        if (replantMaterial != null && player.getInventory().contains(replantMaterial)) {
            // Remove one seed from inventory
            ItemStack seeds = new ItemStack(replantMaterial, 1);
            player.getInventory().removeItem(seeds);

            // Replant the crop
            block.setType(cropType);
        }
    }

    private Material getReplantMaterial(Material crop) {
        switch (crop) {
            case WHEAT:
                return Material.WHEAT_SEEDS;
            case CARROTS:
                return Material.CARROT;
            case POTATOES:
                return Material.POTATO;
            case BEETROOTS:
                return Material.BEETROOT_SEEDS;
            case NETHER_WART:
                return Material.NETHER_WART;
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
        return 0; // No cooldown
    }
}
