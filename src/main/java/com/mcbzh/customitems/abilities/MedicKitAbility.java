package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.RayTraceResult;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MedicKitAbility implements Ability {

    private final CustomItemsPlugin plugin;

    public MedicKitAbility(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerInteractEvent)) return;

        PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
        ItemStack medicKit = interactEvent.getItem();

        if (medicKit == null) return;

        // Get TeamsPlugin via soft dependency
        Plugin teamsPlugin = Bukkit.getPluginManager().getPlugin("TeamsPlugin");

        if (teamsPlugin == null) {
            player.sendMessage("§c§lMedic Kit §7requires the Teams plugin!");
            return;
        }

        try {
            // Get TeamManager
            Method getTeamManagerMethod = teamsPlugin.getClass().getMethod("getTeamManager");
            Object teamManager = getTeamManagerMethod.invoke(teamsPlugin);

            // Get player's team
            Method getPlayerTeamMethod = teamManager.getClass().getMethod("getPlayerTeam", UUID.class);
            Object playerTeam = getPlayerTeamMethod.invoke(teamManager, player.getUniqueId());

            if (playerTeam == null) {
                player.sendMessage("§c§lMedic Kit §7You must be in a team to use this!");
                return;
            }

            // Get uses remaining
            int usesRemaining = getUsesRemaining(medicKit);

            if (usesRemaining <= 0) {
                player.sendMessage("§c§lMedic Kit §7is depleted!");
                return;
            }

            // Find target player
            Player target = getTargetPlayer(player);

            if (target == null) {
                player.sendMessage("§cNo teammate in range!");
                return;
            }

            if (target.equals(player)) {
                player.sendMessage("§cYou cannot heal yourself!");
                return;
            }

            // Check if target is on the same team
            Object targetTeam = getPlayerTeamMethod.invoke(teamManager, target.getUniqueId());

            if (targetTeam == null || !playerTeam.equals(targetTeam)) {
                player.sendMessage("§c" + target.getName() + " §7is not on your team!");
                return;
            }

            // Heal target
            double currentHealth = target.getHealth();
            double maxHealth = target.getMaxHealth();
            double newHealth = Math.min(maxHealth, currentHealth + 8.0); // 4 hearts = 8 HP

            target.setHealth(newHealth);

            // Visual and sound effects
            target.getWorld().spawnParticle(
                    Particle.HEART,
                    target.getLocation().add(0, 2, 0),
                    10,
                    0.5, 0.5, 0.5,
                    0.1
            );
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 2.0f);

            // Messages
            player.sendMessage("§a§lMedic Kit §7healed §e" + target.getName() + " §7for §c4❤§7!");
            target.sendMessage("§a§lMedic Kit §7You were healed by §e" + player.getName() + "§7!");

            // Decrease uses
            setUsesRemaining(medicKit, usesRemaining - 1);

            interactEvent.setCancelled(true);

        } catch (Exception e) {
            player.sendMessage("§c§lMedic Kit §7Error accessing team system!");
            plugin.getLogger().severe("Error accessing TeamsPlugin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Player getTargetPlayer(Player player) {
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getLocation().getDirection(),
                5.0, // 5 block range
                entity -> entity instanceof Player && !entity.equals(player)
        );

        if (result != null && result.getHitEntity() instanceof Player) {
            return (Player) result.getHitEntity();
        }

        return null;
    }

    private int getUsesRemaining(ItemStack medicKit) {
        ItemMeta meta = medicKit.getItemMeta();
        NamespacedKey key = new NamespacedKey(plugin, "medic_uses");

        if (meta.getPersistentDataContainer().has(key, PersistentDataType.INTEGER)) {
            return meta.getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        }

        return 10; // Default uses
    }

    private void setUsesRemaining(ItemStack medicKit, int uses) {
        ItemMeta meta = medicKit.getItemMeta();
        NamespacedKey key = new NamespacedKey(plugin, "medic_uses");

        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, uses);

        // Update lore
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click teammate to heal");
        lore.add("§7them for 4 hearts");
        lore.add("");
        lore.add("§7Cooldown: §e30 seconds");
        lore.add("§7Uses: §e" + uses + "/10");
        lore.add("");
        lore.add("§c§oSupport your team!");
        meta.setLore(lore);

        medicKit.setItemMeta(meta);

        // If depleted, consume the item
        if (uses <= 0) {
            medicKit.setAmount(0);
        }
    }

    @Override
    public boolean canUse(Player player) {
        Plugin teamsPlugin = Bukkit.getPluginManager().getPlugin("TeamsPlugin");
        if (teamsPlugin == null) return false;

        try {
            Method getTeamManagerMethod = teamsPlugin.getClass().getMethod("getTeamManager");
            Object teamManager = getTeamManagerMethod.invoke(teamsPlugin);

            Method getPlayerTeamMethod = teamManager.getClass().getMethod("getPlayerTeam", UUID.class);
            Object team = getPlayerTeamMethod.invoke(teamManager, player.getUniqueId());

            return team != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public long getCooldown() {
        return 30000; // 30 seconds
    }
}