package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public class CustomFurnaceListener implements Listener {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey furnaceTypeKey;

    public CustomFurnaceListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.furnaceTypeKey = new NamespacedKey(plugin, "furnace_type");
    }

    @EventHandler
    public void onFurnacePlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        Block block = event.getBlockPlaced();

        // Check if it's a custom furnace
        String itemId = plugin.getItemManager().getCustomItemId(item);
        if (itemId == null) return;

        if (itemId.equals("advanced_furnace") || itemId.equals("super_furnace")) {
            // Store the furnace type in the block's persistent data
            if (block.getState() instanceof Furnace furnace) {
                furnace.getPersistentDataContainer().set(furnaceTypeKey, PersistentDataType.STRING, itemId);
                furnace.update();

                String prefix = ChatColor.translateAlternateColorCodes('&',
                        plugin.getConfig().getString("messages.prefix", ""));
                String furnaceName = itemId.equals("advanced_furnace") ? "Advanced Furnace" : "Super Furnace";

                event.getPlayer().sendMessage(prefix + ChatColor.GREEN + "Placed " + furnaceName + "!");

                // Start the custom smelting task
                startCustomSmeltingTask(block, itemId);
            }
        }
    }

    @EventHandler
    public void onFurnaceBurn(FurnaceBurnEvent event) {
        Block block = event.getBlock();

        if (!plugin.getCustomBlockManager().isCustomBlock(block.getLocation())) {
            return;
        }

        if (!(block.getState() instanceof Furnace furnace)) return;

        String furnaceType = furnace.getPersistentDataContainer().get(furnaceTypeKey, PersistentDataType.STRING);
        if (furnaceType == null) return;

        int normalBurnTime = event.getBurnTime();

        if (furnaceType.equals("advanced_furnace")) {
            // 50% less fuel usage = 2x burn time
            event.setBurnTime(normalBurnTime * 2);
        } else if (furnaceType.equals("super_furnace")) {
            // 75% less fuel usage = 4x burn time
            event.setBurnTime(normalBurnTime * 4);
        }

        // Ensure the custom smelting task is running
        startCustomSmeltingTask(block, furnaceType);
    }

    private void startCustomSmeltingTask(Block block, String furnaceType) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!(block.getState() instanceof Furnace furnace)) {
                    this.cancel();
                    return;
                }

                // Check if furnace type still matches
                String currentType = furnace.getPersistentDataContainer().get(furnaceTypeKey, PersistentDataType.STRING);
                if (currentType == null || !currentType.equals(furnaceType)) {
                    this.cancel();
                    return;
                }

                // Check if furnace is burning and has something to smelt
                if (furnace.getBurnTime() > 0 && furnace.getInventory().getSmelting() != null) {
                    short currentCookTime = furnace.getCookTime();

                    // Only modify if cooking has started (cookTime > 0)
                    if (currentCookTime > 0) {
                        if (furnaceType.equals("advanced_furnace")) {
                            // 2x faster: set cookTimeTotal to half (200 -> 100)
                            furnace.setCookTimeTotal((short) 100);
                        } else if (furnaceType.equals("super_furnace")) {
                            // 4x faster: set cookTimeTotal to quarter (200 -> 50)
                            furnace.setCookTimeTotal((short) 50);
                        }
                        furnace.update();
                    }
                }

                // If furnace is empty or not burning, cancel this task
                if (furnace.getInventory().getSmelting() == null || furnace.getBurnTime() <= 0) {
                    // Check again in 20 ticks in case items are added
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (block.getState() instanceof Furnace f) {
                                if (f.getInventory().getSmelting() != null && f.getBurnTime() > 0) {
                                    startCustomSmeltingTask(block, furnaceType);
                                }
                            }
                        }
                    }.runTaskLater(plugin, 20L);
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L); // Run every tick
    }
}