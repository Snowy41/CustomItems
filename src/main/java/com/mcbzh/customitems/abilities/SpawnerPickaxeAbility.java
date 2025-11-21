package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Ability for the Spawner Pickaxe
 * Allows players to mine and keep spawners with their mob type
 */
public class SpawnerPickaxeAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public SpawnerPickaxeAbility() {
        this.plugin = CustomItemsPlugin.getInstance();
    }

    @Override
    public boolean canUse(Player player) {
        return player.hasPermission("customitems.use.spawner_pickaxe");
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof org.bukkit.event.block.BlockBreakEvent)) return;

        org.bukkit.event.block.BlockBreakEvent breakEvent = (org.bukkit.event.block.BlockBreakEvent) event;
        Block block = breakEvent.getBlock();
        if (block.getType() != Material.SPAWNER) return;

        // Get the spawner's mob type
        CreatureSpawner spawner = (CreatureSpawner) block.getState();
        EntityType mobType = spawner.getSpawnedType();

        // Create the spawner item with mob type
        ItemStack spawnerItem = createSpawnerItem(mobType);

        // Remove the block
        block.setType(Material.AIR);

        // Give item to player or drop it
        if (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(spawnerItem);
            player.sendMessage("§6§lSpawner Pickaxe §7mined a §e" +
                    formatMobName(mobType) + " Spawner§7!");
        } else {
            block.getWorld().dropItemNaturally(block.getLocation(), spawnerItem);
            player.sendMessage("§6§lSpawner Pickaxe §7mined a §e" +
                    formatMobName(mobType) + " Spawner§7! (dropped)");
        }

        // Play sound effect
        player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.8f);

        // Add particles
        block.getWorld().spawnParticle(
                Particle.EXPLOSION,
                block.getLocation().add(0.5, 0.5, 0.5),
                20, 0.3, 0.3, 0.3, 0.05
        );
    }

    /**
     * Creates a spawner item with the specified mob type
     */
    private ItemStack createSpawnerItem(EntityType mobType) {
        ItemStack spawner = new ItemStack(Material.SPAWNER);
        BlockStateMeta meta = (BlockStateMeta) spawner.getItemMeta();

        // Set the spawner's mob type
        CreatureSpawner spawnerState = (CreatureSpawner) meta.getBlockState();
        spawnerState.setSpawnedType(mobType);
        meta.setBlockState(spawnerState);

        // Set display name
        meta.setDisplayName("§e§l" + formatMobName(mobType) + " Spawner");

        // Set lore
        List<String> lore = new ArrayList<>();
        lore.add("§7Type: §e" + formatMobName(mobType));
        lore.add("");
        lore.add("§7Place to create a spawner");
        lore.add("§7that spawns §e" + formatMobName(mobType) + "§7!");
        lore.add("");
        lore.add("§6§oMined with Spawner Pickaxe");
        meta.setLore(lore);

        // Add enchant glow
        meta.addEnchant(Enchantment.FORTUNE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        spawner.setItemMeta(meta);
        return spawner;
    }

    /**
     * Formats mob type names to be more readable
     */
    private String formatMobName(EntityType type) {
        if (type == null) return "Unknown";

        String name = type.name().toLowerCase().replace("_", " ");

        // Capitalize first letter of each word
        StringBuilder formatted = new StringBuilder();
        String[] words = name.split(" ");

        for (String word : words) {
            if (word.length() > 0) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }

    /**
     * Check if a block is a spawner
     */
    public boolean isSpawner(Block block) {
        return block != null && block.getType() == Material.SPAWNER;
    }

    /**
     * Get the mob type from a spawner block
     */
    public EntityType getSpawnerType(Block block) {
        if (!isSpawner(block)) return null;

        CreatureSpawner spawner = (CreatureSpawner) block.getState();
        return spawner.getSpawnedType();
    }
}