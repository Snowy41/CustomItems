package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class BiomeCompassAbility implements Ability {

    private static final List<Biome> TRACKABLE_BIOMES = Arrays.asList(
            Biome.PLAINS, Biome.FOREST, Biome.DESERT, Biome.TAIGA, Biome.SWAMP,
            Biome.JUNGLE, Biome.SAVANNA, Biome.BADLANDS, Biome.MUSHROOM_FIELDS,
            Biome.ICE_SPIKES, Biome.DARK_FOREST, Biome.BIRCH_FOREST,
            Biome.CHERRY_GROVE, Biome.MANGROVE_SWAMP, Biome.DEEP_DARK
    );

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        ItemStack compass = interactEvent.getItem();

        if (compass == null) return;

        // Get current biome index
        ItemMeta meta = compass.getItemMeta();
        NamespacedKey key = new NamespacedKey(CustomItemsPlugin.getInstance(), "biome_index");

        int currentIndex = 0;
        if (meta.getPersistentDataContainer().has(key, PersistentDataType.INTEGER)) {
            currentIndex = meta.getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        }

        // Cycle to next biome
        currentIndex = (currentIndex + 1) % TRACKABLE_BIOMES.size();
        Biome targetBiome = TRACKABLE_BIOMES.get(currentIndex);

        // Save new index
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, currentIndex);

        // Update lore
        List<String> lore = new ArrayList<>();
        lore.add("§7Points to nearest specific biome");
        lore.add("§7Right-click to cycle biomes");
        lore.add("");
        lore.add("§7Current: §e" + formatBiomeName(targetBiome));
        lore.add("");
        lore.add("§3§oExplore the world!");
        meta.setLore(lore);

        compass.setItemMeta(meta);

        // Find and point to nearest biome
        findNearestBiome(player, targetBiome);

        player.sendMessage("§3§lBiome Compass §7now tracking: §e" + formatBiomeName(targetBiome));
    }

    private void findNearestBiome(Player player, Biome targetBiome) {
        Location playerLoc = player.getLocation();
        Location nearestBiome = null;
        double nearestDistance = Double.MAX_VALUE;

        // Search in a spiral pattern
        int searchRadius = 500; // blocks
        int step = 50; // Check every 50 blocks

        for (int x = -searchRadius; x <= searchRadius; x += step) {
            for (int z = -searchRadius; z <= searchRadius; z += step) {
                Location checkLoc = playerLoc.clone().add(x, 0, z);
                Biome biome = checkLoc.getBlock().getBiome();

                if (biome == targetBiome) {
                    double distance = playerLoc.distance(checkLoc);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearestBiome = checkLoc;
                    }
                }
            }
        }

        if (nearestBiome != null) {
            player.setCompassTarget(nearestBiome);
            int distance = (int) nearestDistance;
            player.sendMessage("§7Nearest §e" + formatBiomeName(targetBiome) + " §7is §e" + distance + " blocks §7away!");
        } else {
            player.sendMessage("§cNo §e" + formatBiomeName(targetBiome) + " §cfound within " + searchRadius + " blocks!");
        }
    }

    private String formatBiomeName(Biome biome) {
        String[] words = biome.name().toLowerCase().split("_");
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

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public long getCooldown() {
        return 2000; // 2 seconds
    }
}
