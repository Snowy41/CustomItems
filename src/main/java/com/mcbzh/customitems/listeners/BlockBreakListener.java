package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.Ability;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.managers.CustomEnchantmentManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class BlockBreakListener implements Listener {

    private final CustomItemsPlugin plugin;

    public BlockBreakListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        Material blockType = event.getBlock().getType();
        String itemId = plugin.getItemManager().getCustomItemId(item);
        Block block = event.getBlock();
        Location location = block.getLocation();

        // Handle custom blocks
        if (plugin.getCustomBlockManager().isCustomBlock(block.getLocation())) {
            String customItemId = plugin.getCustomBlockManager().getCustomItemId(block.getLocation());

            if (customItemId != null) {
                event.setDropItems(false); // Prevent normal drops

                // Drop the custom item instead
                ItemStack customItem = plugin.getItemManager().getCustomItem(customItemId);
                if (customItem != null) {
                    block.getWorld().dropItemNaturally(block.getLocation(), customItem);
                    player.sendMessage("§a§lCustom Block §7mined: §e" + formatItemName(customItemId));
                }

                // Unregister the custom block
                plugin.getCustomBlockManager().unregisterCustomBlock(block.getLocation());

                plugin.getLogger().fine("Player " + player.getName() + " broke custom block: " + customItemId);
            }
            return; // Don't process any other custom item logic
        }

        // ============= ADVANCED EFFICIENCY ENCHANTMENT =============
        if (item != null && item.hasItemMeta()) {
            CustomEnchantmentManager enchantMgr = plugin.getCustomEnchantmentListener()
                    .getEnchantmentManager();
            if (enchantMgr != null && enchantMgr.hasEnchantment(item, "advanced_efficiency")) {
                handleAdvancedEfficiency(player, item, event);
            }
        }

        if (item != null && plugin.getSocketManager().hasSocketData(item)) {
            handleMiningGems(player, item, event); // ← ADD THIS
        }

        // Check for passive charms in hotbar
        checkPassiveCharms(player, event);

        if (itemId == null) return;

        // Check permission
        if (!player.hasPermission("customitems.use." + itemId)) {
            event.setCancelled(true);
            player.sendMessage("§c§lYou don't have permission to use this item!");
            return;
        }

        // Handle spawner pickaxe
        if (blockType == Material.SPAWNER && "spawner_pickaxe".equals(itemId)) {
            event.setCancelled(true); // Cancel normal break

            if (!plugin.getConfig().getBoolean("items.spawner_pickaxe.enabled", true)) {
                return;
            }

            Ability ability = plugin.getAbilityManager().getAbility("spawner_pickaxe");
            if (ability != null && ability.canUse(player)) {
                ability.execute(player, event);

                // Damage the pickaxe
                if (item.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable) {
                    org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable) item.getItemMeta();
                    damageable.setDamage(damageable.getDamage() + 1);
                    item.setItemMeta((ItemMeta) damageable);
                }
            }
            return;
        }

        // Execute tool ability
        Ability ability = plugin.getAbilityManager().getAbility(itemId);
        if (ability != null && ability.canUse(player)) {
            ability.execute(player, event);
        }
        if ("gemming_table".equals(itemId)) {
            event.setDropItems(false);

            // Drop the gemming table item
            ItemStack drop = plugin.getGemmingTableManager().createGemmingTable();
            block.getWorld().dropItemNaturally(location, drop);

            // Unregister from both managers
            plugin.getCustomBlockManager().unregisterCustomBlock(location);
            plugin.getGemmingTableManager().unregisterTable(location);

            event.getPlayer().sendMessage("§c§l✘ §7Gemming Table removed!");
            event.getPlayer().playSound(
                    location,
                    Sound.BLOCK_ANVIL_DESTROY,
                    1.0f,
                    1.0f
            );

            plugin.getLogger().info("Gemming table broken at " + location);
            return;
        }
    }

    private void handleMiningGems(Player player, ItemStack tool, BlockBreakEvent event) {
        List<GemType> gems = plugin.getSocketManager().getInstalledGems(tool);

        // Calculate TOTAL fortune bonus from all sources
        double totalFortuneBonus = 0.0;
        boolean hasAutoSmelt = false;

        // Check vanilla Fortune enchantment level
        int vanillaFortune = tool.getEnchantmentLevel(org.bukkit.enchantments.Enchantment.FORTUNE);
        if (vanillaFortune > 0) {
            // Fortune I = 10%, Fortune II = 20%, Fortune III = 30%
            totalFortuneBonus += vanillaFortune * 0.10;
        }

        // Check Advanced Looting custom enchantment
        CustomEnchantmentManager enchantMgr = plugin.getCustomEnchantmentListener().getEnchantmentManager();
        if (enchantMgr != null && enchantMgr.hasEnchantment(tool, "advanced_looting")) {
            totalFortuneBonus += 1.0; // +100% drops
        }

        // Add gem bonuses
        for (GemType gem : gems) {
            if (gem == null) continue;

            switch (gem) {
                case PRISM_SHARD:
                    hasAutoSmelt = true;
                    totalFortuneBonus += 0.30; // Fortune III equivalent
                    break;

                case SOLAR_TOPAZ:
                    totalFortuneBonus += 0.10; // 10% bonus
                    break;

                case TOPAZ:
                    // Mining speed only (handled by attribute modifier)
                    break;
            }
        }

        // Apply combined fortune bonus if mining an ore
        if (totalFortuneBonus > 0 && isOre(event.getBlock().getType())) {
            handleCombinedFortune(event, totalFortuneBonus);
        }

        // Apply auto-smelt if any gem provides it
        if (hasAutoSmelt) {
            handleGemAutoSmelt(event);
        }
    }

    /**
     * Apply combined fortune from ALL sources (vanilla + gems + custom enchants)
     */
    private void handleCombinedFortune(BlockBreakEvent event, double totalBonus) {
        Block block = event.getBlock();
        Material blockType = block.getType();

        if (!isOre(blockType)) return;

        // Get base drops
        Collection<ItemStack> baseDrops = block.getDrops(
                ((Player) event.getPlayer()).getInventory().getItemInMainHand()
        );

        // Calculate how many extra drops to give based on total fortune
        // Each 10% = chance for 1 extra drop
        int guaranteedExtra = (int) totalBonus; // 0.30 = 0, 1.50 = 1, etc.
        double remainderChance = totalBonus - guaranteedExtra; // 0.30, 0.50, etc.

        // Guaranteed extra drops
        for (int i = 0; i < guaranteedExtra; i++) {
            for (ItemStack drop : baseDrops) {
                block.getWorld().dropItemNaturally(block.getLocation(), drop.clone());
            }
        }

        // Chance-based extra drop
        if (Math.random() < remainderChance) {
            for (ItemStack drop : baseDrops) {
                block.getWorld().dropItemNaturally(block.getLocation(), drop.clone());
            }
        }

        // Visual effect if significant bonus
        if (totalBonus >= 0.20) {
            block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                    block.getLocation().add(0.5, 0.5, 0.5), 10, 0.3, 0.3, 0.3);

            if (totalBonus >= 1.0) {
                block.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING,
                        block.getLocation().add(0.5, 0.5, 0.5), 3, 0.3, 0.3, 0.3);
            }
        }
    }

    private void handleGemFortune(BlockBreakEvent event, double bonusChance) {
        Block block = event.getBlock();
        Material blockType = block.getType();

        // Only apply to ores
        if (!isOre(blockType)) return;

        // Random chance for extra drops
        if (Math.random() < bonusChance) {
            Collection<ItemStack> drops = block.getDrops(
                    ((Player) event.getPlayer()).getInventory().getItemInMainHand()
            );

            for (ItemStack drop : drops) {
                block.getWorld().dropItemNaturally(block.getLocation(), drop.clone());
            }

            // Visual effect
            block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                    block.getLocation().add(0.5, 0.5, 0.5), 5, 0.3, 0.3, 0.3);
        }
    }

    private void handleGemAutoSmelt(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material blockType = block.getType();

        // Map of smeltable blocks to their smelted result
        Map<Material, Material> smeltMap = Map.of(
                Material.IRON_ORE, Material.IRON_INGOT,
                Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT,
                Material.GOLD_ORE, Material.GOLD_INGOT,
                Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT,
                Material.COPPER_ORE, Material.COPPER_INGOT,
                Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT,
                Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP
        );

        Material smelted = smeltMap.get(blockType);
        if (smelted != null) {
            event.setDropItems(false);
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(smelted));

            // Visual effect
            block.getWorld().spawnParticle(Particle.FLAME,
                    block.getLocation().add(0.5, 0.5, 0.5), 10, 0.3, 0.3, 0.3);
            block.getWorld().playSound(block.getLocation(),
                    Sound.BLOCK_FIRE_EXTINGUISH, 0.3f, 1.5f);
        }
    }

    /**
     * Enhanced Advanced Efficiency - now checks for gem mining speed bonuses too
     */
    private void handleAdvancedEfficiency(Player player, ItemStack tool, BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("enchantments.advanced_efficiency.enabled", true)) {
            return;
        }

        Material blockType = event.getBlock().getType();

        // Calculate TOTAL mining speed bonus
        double totalSpeedBonus = 0.75; // Base from Advanced Efficiency

        // Check for gem mining speed bonuses
        if (plugin.getSocketManager().hasSocketData(tool)) {
            List<GemType> gems = plugin.getSocketManager().getInstalledGems(tool);
            for (GemType gem : gems) {
                if (gem == GemType.TOPAZ) {
                    totalSpeedBonus += 0.10;
                } else if (gem == GemType.SOLAR_TOPAZ) {
                    totalSpeedBonus += 0.20;
                } else if (gem == GemType.PRISM_SHARD) {
                    totalSpeedBonus += 0.30;
                }
            }
        }

        // Instant break soft blocks
        boolean instantBreakSoft = plugin.getConfig().getBoolean("enchantments.advanced_efficiency.instant_break_soft", true);
        if (instantBreakSoft && isSoftBlock(blockType)) {
            event.setDropItems(true);
            event.getBlock().setType(Material.AIR);
        }

        // No durability chance (scales with total speed bonus)
        double baseDurabilityChance = plugin.getConfig().getDouble("enchantments.advanced_efficiency.no_durability_chance", 0.10);
        double enhancedChance = baseDurabilityChance + (totalSpeedBonus * 0.05); // More speed = more durability save

        if (Math.random() < enhancedChance) {
            // Restore 1 durability after this break
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (tool.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable) {
                    org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable) tool.getItemMeta();
                    int currentDamage = damageable.getDamage();
                    if (currentDamage > 0) {
                        damageable.setDamage(currentDamage - 1);
                        tool.setItemMeta((ItemMeta) damageable);
                    }
                }
            }, 1L);

            // Visual feedback
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.3f, 2.0f);
            player.spawnParticle(Particle.ENCHANT, event.getBlock().getLocation().add(0.5, 0.5, 0.5), 10, 0.3, 0.3, 0.3, 0.1);
        }

        // Show total bonus if significant
        if (totalSpeedBonus >= 1.0) {
            player.sendMessage("§3§l⚡ Mining Boost: §b+" + String.format("%.0f", totalSpeedBonus * 100) + "%");
        }
    }

    /**
     * Check if a block is "soft" (easy to break)
     */
    private boolean isSoftBlock(Material material) {
        String name = material.name();
        return material == Material.DIRT ||
                material == Material.GRASS_BLOCK ||
                material == Material.SAND ||
                material == Material.GRAVEL ||
                material == Material.SOUL_SAND ||
                material == Material.SOUL_SOIL ||
                material == Material.CLAY ||
                material == Material.SNOW ||
                material == Material.SNOW_BLOCK ||
                name.contains("CORAL") ||
                name.contains("_LEAVES");
    }

    /**
     * Check for passive charms in player's hotbar and trigger them
     */
    private void checkPassiveCharms(Player player, BlockBreakEvent event) {
        // Check for Lumber Charm (affects log breaking)
        Material blockType = event.getBlock().getType();
        if (isLog(blockType)) {
            if (hasCharmInHotbar(player, "lumber_charm")) {
                Ability lumberAbility = plugin.getAbilityManager().getAbility("lumber_charm");
                if (lumberAbility != null) {
                    lumberAbility.execute(player, event);
                }
            }
        }

        // Check for Fortune Charm (affects ore breaking)
        if (isOre(blockType)) {
            if (hasCharmInHotbar(player, "fortune_charm")) {
                Ability fortuneAbility = plugin.getAbilityManager().getAbility("fortune_charm");
                if (fortuneAbility != null) {
                    fortuneAbility.execute(player, event);
                }
            }
        }
    }

    private boolean hasCharmInHotbar(Player player, String charmId) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack item = player.getInventory().getItem(slot);
            if (plugin.getItemManager().isCustomItem(item, charmId)) {
                return true;
            }
        }
        return false;
    }

    private boolean isLog(Material material) {
        String name = material.name();
        return name.contains("LOG");
    }

    private boolean isOre(Material material) {
        String name = material.name();
        return name.contains("_ORE") || material == Material.ANCIENT_DEBRIS;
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
}