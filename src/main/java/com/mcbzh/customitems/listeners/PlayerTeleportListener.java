package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.RealityAnchorAbility;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class PlayerTeleportListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey enderKey;

    public PlayerTeleportListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.enderKey = new NamespacedKey(plugin, "ender_crystal_gem");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        PlayerTeleportEvent.TeleportCause cause = event.getCause();

        // ============= ENDER CRYSTAL GEM PROTECTION =============
        // Check if player has Ender Crystal gem in armor (protects from forced teleports)
        if (cause == PlayerTeleportEvent.TeleportCause.ENDER_PEARL ||
                cause == PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT) {

            // Check all armor pieces for Ender Crystal gem
            for (ItemStack armor : player.getInventory().getArmorContents()) {
                if (armor != null && armor.hasItemMeta()) {
                    if (armor.getItemMeta().getPersistentDataContainer()
                            .has(enderKey, PersistentDataType.INTEGER)) {

                        // Has Ender Crystal gem - provide resistance
                        // Note: This gem provides teleport RESISTANCE for the wearer
                        // It doesn't prevent their own teleports, but could reduce damage
                        // or provide other benefits

                        // For now, we'll just log it - you can add effects here
                        plugin.getLogger().fine(player.getName() +
                                " has Ender Crystal protection during teleport");
                        break;
                    }
                }
            }
        }

        // ============= REALITY ANCHOR BLOCKING =============
        // Check if the teleport is from/to a location near a Reality Anchor
        boolean fromAnchor = RealityAnchorAbility.isNearAnchor(event.getFrom());
        boolean toAnchor = RealityAnchorAbility.isNearAnchor(event.getTo());

        // Block teleportation if near an anchor
        if (fromAnchor || toAnchor) {
            // Block most player-initiated teleports but allow system teleports
            if (cause == PlayerTeleportEvent.TeleportCause.ENDER_PEARL ||
                    cause == PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT ||
                    cause == PlayerTeleportEvent.TeleportCause.SPECTATE ||
                    cause == PlayerTeleportEvent.TeleportCause.UNKNOWN) {

                event.setCancelled(true);
                player.sendMessage("§c§lReality Anchor §7is blocking teleportation!");

                // Visual feedback
                player.getWorld().spawnParticle(
                        Particle.PORTAL,
                        player.getLocation().add(0, 1, 0),
                        30, // More particles
                        0.5, 0.5, 0.5,
                        0.05
                );

                player.getWorld().spawnParticle(
                        Particle.SMOKE,
                        player.getLocation().add(0, 1, 0),
                        5,
                        0.3, 0.3, 0.3,
                        0
                );

                player.playSound(player.getLocation(),
                        org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
                player.playSound(player.getLocation(),
                        org.bukkit.Sound.BLOCK_ANVIL_LAND, 0.5f, 2.0f);
            }
        }
    }
}