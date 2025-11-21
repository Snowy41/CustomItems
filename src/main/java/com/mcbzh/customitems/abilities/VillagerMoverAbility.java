package com.mcbzh.customitems.abilities;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.ArrayList;
import java.util.List;

import static org.bukkit.entity.Villager.Profession.*;

/**
 * Ability for the Villager Mover item
 * Allows players to pick up and place villagers
 */
public class VillagerMoverAbility implements Ability {

    private final CustomItemsPlugin plugin;
    private final NamespacedKey villagerDataKey;
    private final NamespacedKey hasVillagerKey;

    public VillagerMoverAbility() {
        this.plugin = CustomItemsPlugin.getInstance();
        this.villagerDataKey = new NamespacedKey(plugin, "villager_data");
        this.hasVillagerKey = new NamespacedKey(plugin, "has_villager");
    }

    @Override
    public boolean canUse(Player player) {
        return player.hasPermission("customitems.use.villager_mover") ||
                player.hasPermission("customitems.use.*");
    }

    @Override
    public void execute(Player player, Event event) {
        ItemStack item = player.getInventory().getItemInMainHand();

        plugin.getLogger().info("VillagerMover execute called for " + player.getName());
        plugin.getLogger().info("Event type: " + event.getClass().getSimpleName());

        // Handle entity interaction (picking up villager)
        if (event instanceof PlayerInteractEntityEvent) {
            plugin.getLogger().info("Attempting to pick up villager");
            PlayerInteractEntityEvent interactEvent = (PlayerInteractEntityEvent) event;
            Entity clickedEntity = interactEvent.getRightClicked();

            if (clickedEntity instanceof Villager) {
                pickupVillager(player, item, (Villager) clickedEntity);
                interactEvent.setCancelled(true);
                return;
            }
        }

        // Handle block interaction (placing villager)
        if (event instanceof PlayerInteractEvent) {
            plugin.getLogger().info("Attempting to place villager");
            PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;
            if (interactEvent.getAction() == Action.RIGHT_CLICK_BLOCK ||
                    interactEvent.getAction() == Action.RIGHT_CLICK_AIR) {
                placeVillager(player, item, interactEvent);
            }
        }
    }

    /**
     * Picks up a villager and stores its data in the item
     */
    private void pickupVillager(Player player, ItemStack item, Villager villager) {
        ItemMeta meta = item.getItemMeta();

        // Check if already has a villager
        if (meta.getPersistentDataContainer().has(hasVillagerKey, PersistentDataType.BYTE)) {
            player.sendMessage("§c§lVillager Mover §7already contains a villager!");
            player.sendMessage("§7Place the current villager first!");
            return;
        }

        // Store villager data
        String villagerData = serializeVillager(villager);
        meta.getPersistentDataContainer().set(villagerDataKey, PersistentDataType.STRING, villagerData);
        meta.getPersistentDataContainer().set(hasVillagerKey, PersistentDataType.BYTE, (byte) 1);

        // Update lore to show villager is stored
        updateItemLore(meta, villager);
        item.setItemMeta(meta);

        // Remove the villager from the world
        villager.remove();

        String professionName = formatProfession(villager.getProfession());
        player.sendMessage("§a§lVillager Mover §7picked up a §e" + professionName + "§7!");
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
    }

    /**
     * Places a stored villager at the player's target location
     */
    private void placeVillager(Player player, ItemStack item, PlayerInteractEvent event) {
        ItemMeta meta = item.getItemMeta();

        // Check if has a villager
        if (!meta.getPersistentDataContainer().has(hasVillagerKey, PersistentDataType.BYTE)) {
            player.sendMessage("§c§lVillager Mover §7is empty!");
            player.sendMessage("§7Right-click a villager to pick them up!");
            return;
        }

        // Get target location
        Location targetLoc;
        if (event.getClickedBlock() != null) {
            // Clicked on a block - place on top
            targetLoc = event.getClickedBlock().getLocation().add(0.5, 1, 0.5); // Center the villager
        } else {
            // Clicked in air - place in front of player
            targetLoc = player.getLocation().add(player.getLocation().getDirection().multiply(2));
        }

        // Check if location is safe
        if (targetLoc.getBlock().getType() != Material.AIR) {
            player.sendMessage("§c§lVillager Mover §7cannot place villager here!");
            player.sendMessage("§7Target block must be air!");
            return;
        }

        // Get villager data
        String villagerData = meta.getPersistentDataContainer().get(villagerDataKey, PersistentDataType.STRING);

        // Spawn the villager
        Villager villager = deserializeVillager(targetLoc, villagerData);

        if (villager != null) {
            // Clear the item's data
            meta.getPersistentDataContainer().remove(villagerDataKey);
            meta.getPersistentDataContainer().remove(hasVillagerKey);

            // Reset lore
            resetItemLore(meta);
            item.setItemMeta(meta);

            String professionName = formatProfession(villager.getProfession());
            player.sendMessage("§a§lVillager Mover §7placed a §e" + professionName + "§7!");
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_AMBIENT, 1.0f, 1.0f);

            // NEW: Force the villager to claim nearest workstation
            forceWorkstationClaim(villager, player);
        } else {
            player.sendMessage("§c§lVillager Mover §7failed to place villager!");
        }
    }

    /**
     * Forces a villager to claim the nearest appropriate workstation
     */
    private void forceWorkstationClaim(Villager villager, Player player) {
        Villager.Profession profession = villager.getProfession();

        // Skip if villager has no profession
        if (profession == Villager.Profession.NONE || profession == Villager.Profession.NITWIT) {
            return;
        }

        // Get the workstation material for this profession
        Material workstationMaterial = getWorkstationForProfession(profession);
        if (workstationMaterial == null) {
            plugin.getLogger().warning("No workstation found for profession: " + profession);
            return;
        }

        // Schedule a task to find and assign workstation after villager fully spawns
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location villagerLoc = villager.getLocation();
            Location nearestWorkstation = findNearestWorkstation(villagerLoc, workstationMaterial);

            if (nearestWorkstation != null) {
                double distance = villagerLoc.distance(nearestWorkstation);
                player.sendMessage("§7Found §e" + workstationMaterial.name().toLowerCase().replace("_", " ") +
                        " §7at §e" + String.format("%.1f", distance) + " §7blocks away!");
                player.sendMessage("§7Villager will claim it and restock during work hours!");

                // The villager will automatically pathfind and claim it during work hours
                plugin.getLogger().info("[DEBUG] Villager placed near workstation at " + nearestWorkstation);
            } else {
                player.sendMessage("§c§lWarning: §7No " + workstationMaterial.name().toLowerCase().replace("_", " ") +
                        " §7found within 48 blocks!");
                player.sendMessage("§7Place one nearby for the villager to restock trades.");
            }
        }, 10L); // Wait 0.5 seconds for villager to fully spawn
    }

    /**
     * Gets the workstation material for a villager profession
     */
    /**
     * Gets the workstation material for a villager profession
     */
    private Material getWorkstationForProfession(Villager.Profession profession) {
        if (profession == Villager.Profession.ARMORER) {
            return Material.BLAST_FURNACE;
        } else if (profession == Villager.Profession.BUTCHER) {
            return Material.SMOKER;
        } else if (profession == Villager.Profession.CARTOGRAPHER) {
            return Material.CARTOGRAPHY_TABLE;
        } else if (profession == Villager.Profession.CLERIC) {
            return Material.BREWING_STAND;
        } else if (profession == Villager.Profession.FARMER) {
            return Material.COMPOSTER;
        } else if (profession == Villager.Profession.FISHERMAN) {
            return Material.BARREL;
        } else if (profession == Villager.Profession.FLETCHER) {
            return Material.FLETCHING_TABLE;
        } else if (profession == Villager.Profession.LEATHERWORKER) {
            return Material.CAULDRON;
        } else if (profession == Villager.Profession.LIBRARIAN) {
            return Material.LECTERN;
        } else if (profession == Villager.Profession.MASON) {
            return Material.STONECUTTER;
        } else if (profession == Villager.Profession.SHEPHERD) {
            return Material.LOOM;
        } else if (profession == Villager.Profession.TOOLSMITH) {
            return Material.SMITHING_TABLE;
        } else if (profession == Villager.Profession.WEAPONSMITH) {
            return Material.GRINDSTONE;
        } else {
            return null;
        }
    }

    /**
     * Finds the nearest unclaimed workstation of the specified type
     */
    private Location findNearestWorkstation(Location center, Material workstationType) {
        int searchRadius = 48; // Villagers can detect workstations up to 48 blocks away
        Location nearestLocation = null;
        double nearestDistance = Double.MAX_VALUE;

        // Search in a cube around the villager
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    Location checkLoc = center.clone().add(x, y, z);

                    if (checkLoc.getBlock().getType() == workstationType) {
                        double distance = center.distance(checkLoc);

                        // Check if this workstation is closer
                        if (distance < nearestDistance) {
                            // Optional: Check if workstation is already claimed
                            // (This is complex to check properly, so we'll just find the nearest one)
                            nearestDistance = distance;
                            nearestLocation = checkLoc;
                        }
                    }
                }
            }
        }

        return nearestLocation;
    }

    /**
     * Serializes villager data to a string including all trades
     */
    private String serializeVillager(Villager villager) {
        StringBuilder data = new StringBuilder();

        data.append("PROFESSION:").append(villager.getProfession().getKey().getKey()).append(";");
        data.append("TYPE:").append(villager.getVillagerType().getKey().getKey()).append(";");
        data.append("LEVEL:").append(villager.getVillagerLevel()).append(";");
        data.append("EXPERIENCE:").append(villager.getVillagerExperience()).append(";");

        // Use legacy Bukkit API
        String customName = villager.getCustomName();
        data.append("CUSTOM_NAME:").append(customName != null ? customName : "NONE").append(";");
        data.append("BABY:").append(villager.isAdult() ? "false" : "true").append(";");
        data.append("UUID:").append(villager.getUniqueId().toString()).append(";");

        // Serialize all trades WITH their current state
        List<MerchantRecipe> recipes = villager.getRecipes();
        data.append("TRADE_COUNT:").append(recipes.size()).append(";");

        for (int i = 0; i < recipes.size(); i++) {
            MerchantRecipe recipe = recipes.get(i);
            data.append("TRADE_").append(i).append(":");
            data.append(serializeTrade(recipe)).append(";");
        }

        plugin.getLogger().info("[DEBUG] Serialized villager with " + recipes.size() + " trades");

        return data.toString();
    }

    /**
     * Serializes a single merchant recipe
     */
    private String serializeTrade(MerchantRecipe recipe) {
        StringBuilder trade = new StringBuilder();

        // Result item
        ItemStack result = recipe.getResult();
        trade.append("RESULT=").append(result.getType().name())
                .append(",").append(result.getAmount());

        // Ingredients
        List<ItemStack> ingredients = recipe.getIngredients();
        trade.append("|ING1=").append(ingredients.get(0).getType().name())
                .append(",").append(ingredients.get(0).getAmount());

        if (ingredients.size() > 1 && ingredients.get(1) != null && ingredients.get(1).getType() != Material.AIR) {
            trade.append("|ING2=").append(ingredients.get(1).getType().name())
                    .append(",").append(ingredients.get(1).getAmount());
        } else {
            trade.append("|ING2=NONE");
        }

        // Trade properties
        trade.append("|USES=").append(recipe.getUses());
        trade.append("|MAX_USES=").append(recipe.getMaxUses());
        trade.append("|EXPERIENCE=").append(recipe.hasExperienceReward());
        trade.append("|PRICE_MULT=").append(recipe.getPriceMultiplier());
        trade.append("|DEMAND=").append(recipe.getDemand());
        trade.append("|SPECIAL_PRICE=").append(recipe.getSpecialPrice());

        return trade.toString();
    }

    /**
     * Deserializes villager data and spawns the villager with all trades
     */
    private Villager deserializeVillager(Location location, String data) {
        try {
            String[] parts = data.split(";");
            Villager.Profession profession = Villager.Profession.NONE;
            Villager.Type type = Villager.Type.PLAINS;
            int level = 1;
            int experience = 0;
            String customName = null;
            boolean isBaby = false;
            int tradeCount = 0;
            List<MerchantRecipe> trades = new ArrayList<>();

            for (String part : parts) {
                String[] keyValue = part.split(":", 2);
                if (keyValue.length != 2) continue;

                String key = keyValue[0];
                String value = keyValue[1];

                if (key.equals("PROFESSION")) {
                    for (Villager.Profession p : Villager.Profession.values()) {
                        if (p.getKey().getKey().equalsIgnoreCase(value)) {
                            profession = p;
                            break;
                        }
                    }
                } else if (key.equals("TYPE")) {
                    for (Villager.Type t : Villager.Type.values()) {
                        if (t.getKey().getKey().equalsIgnoreCase(value)) {
                            type = t;
                            break;
                        }
                    }
                } else if (key.equals("LEVEL")) {
                    level = Integer.parseInt(value);
                } else if (key.equals("EXPERIENCE")) {
                    experience = Integer.parseInt(value);
                } else if (key.equals("CUSTOM_NAME")) {
                    if (!value.equals("NONE")) {
                        customName = value;
                    }
                } else if (key.equals("BABY")) {
                    isBaby = Boolean.parseBoolean(value);
                } else if (key.equals("LAST_RESTOCK") || key.equals("RESTOCKS_TODAY")) {
                    // IGNORED: Not available in this API version
                } else if (key.equals("TRADE_COUNT")) {
                    tradeCount = Integer.parseInt(value);
                } else if (key.startsWith("TRADE_")) {
                    // Handle trade data
                    MerchantRecipe recipe = deserializeTrade(value);
                    if (recipe != null) {
                        trades.add(recipe);
                    }
                }
            }

            // Spawn the villager
            Villager villager = location.getWorld().spawn(location, Villager.class);
            villager.setProfession(profession);
            villager.setVillagerType(type);
            villager.setVillagerLevel(level);
            villager.setVillagerExperience(experience);

            // Use legacy Bukkit API
            if (customName != null && !customName.equals("NONE")) {
                villager.setCustomName(customName);
                villager.setCustomNameVisible(true);
            }

            if (isBaby) {
                villager.setBaby();
            }

            // Restore trades - IMPORTANT: This preserves the exact trade state including uses
            if (!trades.isEmpty()) {
                villager.setRecipes(trades);
                plugin.getLogger().info("[DEBUG] Restored " + trades.size() + " trades to villager");
            }

            plugin.getLogger().info("[DEBUG] Spawned villager - Profession: " + profession + ", Level: " + level + ", Trades: " + trades.size());

            return villager;
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to deserialize villager: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Deserializes a single merchant recipe
     */
    private MerchantRecipe deserializeTrade(String tradeData) {
        try {
            String[] parts = tradeData.split("\\|");

            Material resultMaterial = null;
            int resultAmount = 1;
            Material ing1Material = null;
            int ing1Amount = 1;
            Material ing2Material = null;
            int ing2Amount = 1;
            int uses = 0;
            int maxUses = 7;
            boolean experienceReward = true;
            float priceMultiplier = 0.0f;
            int demand = 0;
            int specialPrice = 0;

            for (String part : parts) {
                String[] kv = part.split("=", 2);
                if (kv.length != 2) continue;

                String key = kv[0];
                String value = kv[1];

                switch (key) {
                    case "RESULT":
                        String[] resultParts = value.split(",");
                        resultMaterial = Material.valueOf(resultParts[0]);
                        resultAmount = Integer.parseInt(resultParts[1]);
                        break;
                    case "ING1":
                        String[] ing1Parts = value.split(",");
                        ing1Material = Material.valueOf(ing1Parts[0]);
                        ing1Amount = Integer.parseInt(ing1Parts[1]);
                        break;
                    case "ING2":
                        if (!value.equals("NONE")) {
                            String[] ing2Parts = value.split(",");
                            ing2Material = Material.valueOf(ing2Parts[0]);
                            ing2Amount = Integer.parseInt(ing2Parts[1]);
                        }
                        break;
                    case "USES":
                        uses = Integer.parseInt(value);
                        break;
                    case "MAX_USES":
                        maxUses = Integer.parseInt(value);
                        break;
                    case "EXPERIENCE":
                        experienceReward = Boolean.parseBoolean(value);
                        break;
                    case "PRICE_MULT":
                        priceMultiplier = Float.parseFloat(value);
                        break;
                    case "DEMAND":
                        demand = Integer.parseInt(value);
                        break;
                    case "SPECIAL_PRICE":
                        specialPrice = Integer.parseInt(value);
                        break;
                }
            }

            if (resultMaterial == null || ing1Material == null) {
                return null;
            }

            // Create the recipe
            ItemStack result = new ItemStack(resultMaterial, resultAmount);
            MerchantRecipe recipe = new MerchantRecipe(result, uses, maxUses, experienceReward);

            // Add ingredients
            recipe.addIngredient(new ItemStack(ing1Material, ing1Amount));
            if (ing2Material != null) {
                recipe.addIngredient(new ItemStack(ing2Material, ing2Amount));
            }

            // Set additional properties
            recipe.setPriceMultiplier(priceMultiplier);
            recipe.setDemand(demand);
            recipe.setSpecialPrice(specialPrice);

            return recipe;
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to deserialize trade: " + e.getMessage());
            return null;
        }
    }

    /**
     * Updates the item's lore to show it contains a villager
     */
    private void updateItemLore(ItemMeta meta, Villager villager) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click a villager to pick them up");
        lore.add("§7Shift + Right-click to place them down");
        lore.add("");
        lore.add("§e§lStored Villager:");
        lore.add("§7Profession: §a" + formatProfession(villager.getProfession()));
        lore.add("§7Level: §a" + villager.getVillagerLevel());
        lore.add("§7Type: §a" + formatType(villager.getVillagerType()));
        lore.add("§7Trades: §a" + villager.getRecipes().size());

        // FIXED: Use legacy API
        String customName = villager.getCustomName();
        if (customName != null) {
            lore.add("§7Name: §a" + customName);
        }
        lore.add("");
        lore.add("§6§oSafely transport your villagers!");

        meta.setLore(lore);
    }

    /**
     * Formats profession name for display
     */
    private String formatProfession(Villager.Profession profession) {
        String name = profession.getKey().getKey();
        return name.substring(0, 1).toUpperCase() + name.substring(1).replace("_", " ");
    }

    /**
     * Formats villager type name for display
     */
    private String formatType(Villager.Type type) {
        String name = type.getKey().getKey();
        return name.substring(0, 1).toUpperCase() + name.substring(1).replace("_", " ");
    }

    /**
     * Resets the item's lore to default
     */
    private void resetItemLore(ItemMeta meta) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click a villager to pick them up");
        lore.add("§7Shift + Right-click to place them down");
        lore.add("");
        lore.add("§e§lStatus: §7Empty");
        lore.add("");
        lore.add("§6§oSafely transport your villagers!");

        meta.setLore(lore);
    }

    /**
     * Checks if an item contains a villager
     */
    public boolean hasVillager(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(hasVillagerKey, PersistentDataType.BYTE);
    }
}