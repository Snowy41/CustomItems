package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.managers.CustomEnchantmentManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class EntityDeathListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final Random random;

    public EntityDeathListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();

        // Skip if player (players don't drop custom items on death)
        if (entity instanceof Player) {
            return;
        }

        // Check if mob drops are enabled
        if (!plugin.getConfig().getBoolean("mob_drops.enabled", true)) {
            return;
        }

        // ============= BOSS DROPS (TIER 3 COMPONENTS) =============

        // Ender Dragon - Always drops Dragon Scale Shards
        if (entity instanceof EnderDragon) {
            if (plugin.getConfig().getBoolean("mob_drops.dragon_scale_shard.enabled", true)) {
                int amount = 3 + random.nextInt(3); // 3-5 shards
                for (int i = 0; i < amount; i++) {
                    ItemStack component = plugin.getComponentManager().getComponent("dragon_scale_shard");
                    if (component != null) {
                        event.getDrops().add(component);
                    }
                }

                // Bonus message for dragon kill
                if (entity.getKiller() != null) {
                    Player killer = entity.getKiller();
                    killer.sendMessage("§d§l§kI§r §5§l✦ LEGENDARY DROP ✦ §d§l§kI");
                    killer.sendMessage("§7You obtained §d§l" + amount + " Dragon Scale Shards§7!");
                }
            }
        }

        // Socket Scroll drops
        if (plugin.getConfig().getBoolean("gem_system.sockets.enabled", true)) {
            double socketScrollChance = plugin.getConfig().getDouble(
                    "gem_system.sockets.socket_scroll_chance", 0.005);

            if (Math.random() < socketScrollChance) {
                ItemStack socketScroll = plugin.getItemManager().getCustomItem("socket_scroll");
                if (socketScroll != null) {
                    event.getEntity().getWorld().dropItemNaturally(
                            event.getEntity().getLocation(), socketScroll);
                }
            }
        }

        // Wither - Always drops Wither Essence
        if (entity instanceof Wither) {
            if (plugin.getConfig().getBoolean("mob_drops.wither_essence.enabled", true)) {
                int amount = 2 + random.nextInt(2); // 2-3 essence
                for (int i = 0; i < amount; i++) {
                    ItemStack component = plugin.getComponentManager().getComponent("wither_essence");
                    if (component != null) {
                        event.getDrops().add(component);
                    }
                }

                // Bonus message for wither kill
                if (entity.getKiller() != null) {
                    Player killer = entity.getKiller();
                    killer.sendMessage("§8§l§kI§r §0§l✦ LEGENDARY DROP ✦ §8§l§kI");
                    killer.sendMessage("§7You obtained §8§l" + amount + " Wither Essence§7!");
                }
            }
        }

        // ============= COMBINED LOOTING SYSTEM (NEW!) =============

        // Check if killed by player and apply COMBINED looting from all sources
        if (entity.getKiller() != null) {
            Player killer = entity.getKiller();
            ItemStack weapon = killer.getInventory().getItemInMainHand();

            if (weapon != null && weapon.hasItemMeta()) {
                // Calculate TOTAL looting from vanilla + custom enchants + gems
                double totalLooting = calculateTotalLootingBonus(killer, weapon);

                // Apply combined looting bonus to ALL drops
                if (totalLooting > 0) {
                    applyCombinedLooting(event, killer, totalLooting);
                }

                // Handle Advanced Looting special effects (mob heads, etc.)
                CustomEnchantmentManager enchantMgr = plugin.getCustomEnchantmentListener().getEnchantmentManager();
                if (enchantMgr != null && enchantMgr.hasEnchantment(weapon, "advanced_looting")) {
                    handleAdvancedLooting(event, killer);
                }
            }
        }

        // ============= REGULAR MOB DROPS (CUSTOM DROPS MANAGER) =============

        // Check if this mob has custom drops
        if (!plugin.getCustomDropsManager().hasCustomDrops(entity.getType())) {
            return;
        }

        // Get custom drops for this mob
        List<ItemStack> customDrops = plugin.getCustomDropsManager().getDropsForMob(entity.getType());

        // Add custom drops to the mob's drops
        if (!customDrops.isEmpty()) {
            event.getDrops().addAll(customDrops);

            // Note: Looting bonuses are already applied above via applyCombinedLooting()
            // This affects both vanilla drops AND custom drops from CustomDropsManager
        }
    }

    private void handleAdvancedLooting(EntityDeathEvent event, Player killer) {
        ItemStack weapon = killer.getInventory().getItemInMainHand();

        if (weapon == null || !plugin.getCustomEnchantmentListener().getEnchantmentManager()
                .hasEnchantment(weapon, "advanced_looting")) {
            return;
        }

        if (!plugin.getConfig().getBoolean("enchantments.advanced_looting.enabled", true)) {
            return;
        }

        LivingEntity entity = event.getEntity();

        // Extra item drops (2-4 random items from existing drops)
        int extraDrops = 2 + random.nextInt(3); // 2-4 extra
        List<ItemStack> currentDrops = new ArrayList<>(event.getDrops());

        if (!currentDrops.isEmpty()) {
            for (int i = 0; i < extraDrops; i++) {
                ItemStack extraDrop = currentDrops.get(random.nextInt(currentDrops.size())).clone();
                extraDrop.setAmount(1 + random.nextInt(2)); // 1-2 items
                event.getDrops().add(extraDrop);
            }
        }

        // Mob head drop chance
        double headDropChance = plugin.getConfig().getDouble("enchantments.advanced_looting.head_drop_chance", 0.05);
        if (random.nextDouble() < headDropChance) {
            ItemStack head = getMobHead(entity);
            if (head != null) {
                event.getDrops().add(head);

                // Special message
                killer.sendMessage("§6§l✦ RARE DROP! §e" + head.getItemMeta().getDisplayName());
                killer.getWorld().playSound(killer.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
            }
        }

        // Increase rare drop chance
        double rareDropBonus = plugin.getConfig().getDouble("enchantments.advanced_looting.rare_drop_bonus", 0.50);
        // This affects custom drops from your CustomDropsManager

        // Visual feedback
        Location loc = entity.getLocation().add(0, 1, 0);
        entity.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 20, 0.5, 0.5, 0.5, 0.1);
    }

    private ItemStack getMobHead(LivingEntity entity) {
        Material headType = null;
        String displayName = null;

        switch (entity.getType()) {
            case ZOMBIE:
                headType = Material.ZOMBIE_HEAD;
                displayName = "§2Zombie Head";
                break;
            case SKELETON:
                headType = Material.SKELETON_SKULL;
                displayName = "§7Skeleton Skull";
                break;
            case WITHER_SKELETON:
                headType = Material.WITHER_SKELETON_SKULL;
                displayName = "§8Wither Skeleton Skull";
                break;
            case CREEPER:
                headType = Material.CREEPER_HEAD;
                displayName = "§aCreeper Head";
                break;
            case PIGLIN:
                headType = Material.PIGLIN_HEAD;
                displayName = "§dPiglin Head";
                break;
            case PLAYER:
                headType = Material.PLAYER_HEAD;
                displayName = "§e" + ((Player) entity).getName() + "'s Head";
                break;
            case ENDER_DRAGON:
                headType = Material.DRAGON_HEAD;
                displayName = "§5Dragon Head";
                break;
            default:
                // For other mobs, give player head with custom texture/name
                headType = Material.PLAYER_HEAD;
                displayName = "§6" + formatMobName(entity.getType()) + " Head";
                break;
        }

        if (headType != null) {
            ItemStack head = new ItemStack(headType);
            ItemMeta meta = head.getItemMeta();
            meta.setDisplayName(displayName);
            meta.setLore(Arrays.asList(
                    "§7A rare trophy from battle",
                    "§8Obtained with Advanced Looting"
            ));
            head.setItemMeta(meta);
            return head;
        }

        return null;
    }

    private String formatMobName(EntityType type) {
        String name = type.name().replace("_", " ");
        StringBuilder formatted = new StringBuilder();
        for (String word : name.split(" ")) {
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1).toLowerCase())
                    .append(" ");
        }
        return formatted.toString().trim();
    }

    /**
     * Get appropriate rarity message based on item/component tier
     */
    private String getRarityMessage(String itemId, String componentId) {
        // Check if it's a component
        if (componentId != null) {
            int tier = plugin.getComponentManager().getComponentTier(componentId);
            switch (tier) {
                case 1:
                    return "§a§l✦ §7Rare Drop: §r";
                case 2:
                    return "§6§l✦ §7Epic Drop: §r";
                case 3:
                    return "§d§l✦ §7Legendary Drop: §r";
                default:
                    return "§6§l✦ §7Rare Drop: §r";
            }
        }

        // Check if it's a custom item (non-component)
        if (itemId != null) {
            // Legendary tier items
            if (itemId.equals("vein_miner_pickaxe") ||
                    itemId.equals("spawner_pickaxe") ||
                    itemId.equals("unbreakable_book") ||
                    itemId.equals("chorus_fruit_staff") ||
                    itemId.equals("reality_anchor")) {
                return "§d§l✦ §7Legendary Drop: §r";
            }

            // Epic tier items
            if (itemId.equals("ender_backpack") ||
                    itemId.equals("teleport_pearl") ||
                    itemId.equals("crimson_grappling_hook") ||
                    itemId.equals("guardian_golem_core") ||
                    itemId.equals("bee_saddle")) {
                return "§5§l✦ §7Epic Drop: §r";
            }

            // Rare tier items
            if (itemId.equals("speed_boots") ||
                    itemId.equals("night_vision_goggles") ||
                    itemId.equals("auto_smelt_pickaxe") ||
                    itemId.equals("tree_cutter_axe")) {
                return "§6§l✦ §7Rare Drop: §r";
            }
        }

        // Default for common items
        return "§a§l✦ §7Item Drop: §r";
    }

    /**
     * Calculate total looting bonus from ALL sources
     * Vanilla Looting + Advanced Looting enchant + Emerald/Forest Emerald gems
     */
    private double calculateTotalLootingBonus(Player killer, ItemStack weapon) {
        double totalBonus = 0.0;

        // 1. Vanilla Looting enchantment
        int vanillaLooting = weapon.getEnchantmentLevel(org.bukkit.enchantments.Enchantment.LOOTING);
        if (vanillaLooting > 0) {
            // Looting I = 33%, Looting II = 66%, Looting III = 100%
            totalBonus += vanillaLooting * 0.33;
        }

        // 2. Advanced Looting custom enchantment
        CustomEnchantmentManager enchantMgr = plugin.getCustomEnchantmentListener().getEnchantmentManager();
        if (enchantMgr != null && enchantMgr.hasEnchantment(weapon, "advanced_looting")) {
            double advancedBonus = plugin.getConfig().getDouble("enchantments.advanced_looting.drop_multiplier", 2.0);
            totalBonus += advancedBonus - 1.0; // Convert multiplier to additive bonus (2.0x = +100%)
        }

        // 3. Gem luck bonuses (Emerald and Forest Emerald)
        if (plugin.getSocketManager().hasSocketData(weapon)) {
            List<com.mcbzh.customitems.gems.GemType> gems = plugin.getSocketManager().getInstalledGems(weapon);
            for (com.mcbzh.customitems.gems.GemType gem : gems) {
                if (gem == null) continue;

                switch (gem) {
                    case EMERALD:
                        totalBonus += 0.10; // +10% luck
                        break;
                    case FOREST_EMERALD:
                        totalBonus += 0.20; // +20% luck
                        break;
                }
            }
        }

        return totalBonus;
    }


    /**
     * Apply combined looting bonus to mob drops
     * Call this in your existing onEntityDeath handler
     */
    private void applyCombinedLooting(org.bukkit.event.entity.EntityDeathEvent event, Player killer, double totalBonus) {
        if (totalBonus <= 0) return;

        List<ItemStack> drops = event.getDrops();
        List<ItemStack> bonusDrops = new ArrayList<>();

        // For each drop, chance to duplicate based on total bonus
        for (ItemStack drop : drops) {
            // Calculate how many extra drops
            int guaranteedExtra = (int) totalBonus; // 1.5 bonus = 1 guaranteed extra
            double remainderChance = totalBonus - guaranteedExtra; // 0.5 = 50% chance for one more

            // Add guaranteed extras
            for (int i = 0; i < guaranteedExtra; i++) {
                bonusDrops.add(drop.clone());
            }

            // Roll for remainder
            if (Math.random() < remainderChance) {
                bonusDrops.add(drop.clone());
            }
        }

        // Add all bonus drops
        drops.addAll(bonusDrops);

        // Visual feedback if significant bonus
        if (totalBonus >= 0.50) {
            Location loc = event.getEntity().getLocation().add(0, 1, 0);
            event.getEntity().getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 20, 0.5, 0.5, 0.5);

            if (totalBonus >= 1.0) {
                event.getEntity().getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 5, 0.3, 0.3, 0.3);
                killer.sendMessage("§6§l✦ Mega Looting! §e+" + String.format("%.0f", totalBonus * 100) + "% drops!");
            }
        }

        // Bonus XP based on looting
        int bonusXP = (int) (event.getDroppedExp() * totalBonus * 0.5); // 50% of bonus applies to XP
        event.setDroppedExp(event.getDroppedExp() + bonusXP);
    }
}