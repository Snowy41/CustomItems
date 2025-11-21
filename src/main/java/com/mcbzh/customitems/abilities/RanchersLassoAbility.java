package com.mcbzh.customitems.abilities;

import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import com.mcbzh.customitems.CustomItemsPlugin;

import java.util.*;

public class RanchersLassoAbility implements Ability {

    private static final Set<EntityType> CAPTURABLE_ANIMALS = new HashSet<>(Arrays.asList(
            EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN,
            EntityType.RABBIT, EntityType.HORSE, EntityType.DONKEY, EntityType.MULE,
            EntityType.LLAMA, EntityType.FOX, EntityType.GOAT, EntityType.AXOLOTL,
            EntityType.BEE, EntityType.CAT, EntityType.WOLF, EntityType.PARROT,
            EntityType.PANDA, EntityType.POLAR_BEAR, EntityType.TURTLE, EntityType.OCELOT,
            EntityType.MOOSHROOM, EntityType.STRIDER, EntityType.HOGLIN
    ));

    @Override
    public void execute(Player player, Event event) {
        ItemStack lasso = player.getInventory().getItemInMainHand();

        if (event instanceof PlayerInteractEntityEvent) {
            // Capture animal
            PlayerInteractEntityEvent entityEvent = (PlayerInteractEntityEvent) event;
            Entity entity = entityEvent.getRightClicked();

            if (!(entity instanceof Animals) && !(entity instanceof Tameable)) {
                player.sendMessage("§cYou can only capture animals!");
                return;
            }

            if (!CAPTURABLE_ANIMALS.contains(entity.getType())) {
                player.sendMessage("§cThis animal cannot be captured!");
                return;
            }

            // Check if lasso already has an animal
            if (hasStoredAnimal(lasso)) {
                player.sendMessage("§cLasso already contains an animal! Release it first.");
                return;
            }

            // Store animal data
            storeAnimal(lasso, entity);
            entity.remove();

            player.sendMessage("§e§lRancher's Lasso §7captured: §e" + formatEntityName(entity.getType()));
            entityEvent.setCancelled(true);

        } else if (event instanceof PlayerInteractEvent) {
            // Release animal
            PlayerInteractEvent interactEvent = (PlayerInteractEvent) event;

            if (!player.isSneaking()) return;

            if (!hasStoredAnimal(lasso)) {
                player.sendMessage("§cLasso is empty!");
                return;
            }

            // Release animal
            Location spawnLoc = player.getLocation().add(player.getLocation().getDirection().multiply(2));
            releaseAnimal(player.getWorld(), spawnLoc, lasso);

            player.sendMessage("§e§lRancher's Lasso §7released animal!");
            interactEvent.setCancelled(true);
        }
    }

    private boolean hasStoredAnimal(ItemStack lasso) {
        if (!lasso.hasItemMeta()) return false;
        ItemMeta meta = lasso.getItemMeta();
        NamespacedKey key = new NamespacedKey(CustomItemsPlugin.getInstance(), "stored_animal");
        return meta.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    private void storeAnimal(ItemStack lasso, Entity entity) {
        ItemMeta meta = lasso.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        NamespacedKey typeKey = new NamespacedKey(CustomItemsPlugin.getInstance(), "stored_animal");
        NamespacedKey dataKey = new NamespacedKey(CustomItemsPlugin.getInstance(), "animal_data");

        pdc.set(typeKey, PersistentDataType.STRING, entity.getType().name());

        // Store additional data (name, age, etc.)
        String animalData = serializeAnimalData(entity);
        pdc.set(dataKey, PersistentDataType.STRING, animalData);

        // Update lore
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click animal to capture it");
        lore.add("§7Shift + Right-click to release");
        lore.add("§7One animal at a time");
        lore.add("");
        lore.add("§7Status: §c§lCaptured");
        lore.add("§7Animal: §e" + formatEntityName(entity.getType()));
        lore.add("");
        lore.add("§e§oTransport animals safely!");
        meta.setLore(lore);

        lasso.setItemMeta(meta);
    }

    private void releaseAnimal(org.bukkit.World world, Location location, ItemStack lasso) {
        ItemMeta meta = lasso.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        NamespacedKey typeKey = new NamespacedKey(CustomItemsPlugin.getInstance(), "stored_animal");
        NamespacedKey dataKey = new NamespacedKey(CustomItemsPlugin.getInstance(), "animal_data");

        String typeString = pdc.get(typeKey, PersistentDataType.STRING);
        String animalData = pdc.get(dataKey, PersistentDataType.STRING);

        if (typeString != null) {
            EntityType type = EntityType.valueOf(typeString);
            Entity entity = world.spawnEntity(location, type);

            // Restore animal data
            if (animalData != null) {
                deserializeAnimalData(entity, animalData);
            }
        }

        // Clear stored data
        pdc.remove(typeKey);
        pdc.remove(dataKey);

        // Reset lore
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click animal to capture it");
        lore.add("§7Shift + Right-click to release");
        lore.add("§7One animal at a time");
        lore.add("");
        lore.add("§7Status: §aEmpty");
        lore.add("");
        lore.add("§e§oTransport animals safely!");
        meta.setLore(lore);

        lasso.setItemMeta(meta);
    }

    private String serializeAnimalData(Entity entity) {
        StringBuilder data = new StringBuilder();

        if (entity instanceof Ageable) {
            Ageable ageable = (Ageable) entity;
            data.append("age:").append(ageable.isAdult() ? "adult" : "baby").append(";");
        }

        if (entity.getCustomName() != null) {
            data.append("name:").append(entity.getCustomName()).append(";");
        }

        return data.toString();
    }

    private void deserializeAnimalData(Entity entity, String data) {
        String[] parts = data.split(";");

        for (String part : parts) {
            if (part.startsWith("age:")) {
                String age = part.substring(4);
                if (entity instanceof Ageable) {
                    Ageable ageable = (Ageable) entity;
                    if (age.equals("baby")) {
                        ageable.setBaby();
                    } else {
                        ageable.setAdult();
                    }
                }
            } else if (part.startsWith("name:")) {
                String name = part.substring(5);
                entity.setCustomName(name);
                entity.setCustomNameVisible(true);
            }
        }
    }

    private String formatEntityName(EntityType type) {
        String[] words = type.name().toLowerCase().split("_");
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
        return 0;
    }
}
