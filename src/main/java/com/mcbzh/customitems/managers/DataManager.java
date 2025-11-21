package com.mcbzh.customitems.managers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.*;
import java.util.logging.Level;

/**
 * Manages persistent data storage for the CustomItems plugin
 * Stores data in JSON format in the plugin's data folder
 */
public class DataManager {

    private final CustomItemsPlugin plugin;
    private final File dataFolder;
    private final Gson gson;

    // FIXED: Cache by backpack ID instead of player UUID
    private Map<String, BackpackData> backpackCache;
    private Map<UUID, TeleportPearlData> teleportPearlCache;
    private Map<String, TrialKeyRingData> trialKeyRingCache;
    private Map<UUID, PlayerCooldowns> cooldownCache;

    public DataManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        // Create data folder if it doesn't exist
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        // Initialize caches
        this.backpackCache = new HashMap<>();
        this.teleportPearlCache = new HashMap<>();
        this.trialKeyRingCache = new HashMap<>();
        this.cooldownCache = new HashMap<>();

        // Load all data
        loadAllData();
    }

    // ==================== BACKPACK DATA ====================

    public static class BackpackData {
        public UUID playerId;
        public String backpackId; // UUID of the backpack item
        public List<String> items; // Base64 encoded ItemStacks
        public long lastAccessed;

        public BackpackData(UUID playerId, String backpackId) {
            this.playerId = playerId;
            this.backpackId = backpackId;
            this.items = new ArrayList<>();
            this.lastAccessed = System.currentTimeMillis();
        }
    }

    public void saveBackpackData(UUID playerId, String backpackId, ItemStack[] contents) {
        BackpackData data = new BackpackData(playerId, backpackId);
        data.items = serializeInventory(contents);
        data.lastAccessed = System.currentTimeMillis();

        // FIXED: Cache by backpackId, not playerId
        backpackCache.put(backpackId, data);
        saveBackpackToFile(data);

        plugin.getLogger().info("Saved backpack " + backpackId + " for player " + playerId + " with " + contents.length + " slots");
    }

    public ItemStack[] loadBackpackData(UUID playerId, String backpackId) {
        // FIXED: Load by backpackId from cache
        BackpackData data = backpackCache.get(backpackId);
        if (data == null) {
            // Try loading from file
            data = loadBackpackFromFile(backpackId);
            if (data != null) {
                backpackCache.put(backpackId, data);
                plugin.getLogger().info("Loaded backpack " + backpackId + " from file");
            } else {
                plugin.getLogger().info("No existing data for backpack " + backpackId + ", creating new");
            }
        }

        if (data != null) {
            data.lastAccessed = System.currentTimeMillis();
            return deserializeInventory(data.items);
        }

        return new ItemStack[27]; // Return empty inventory
    }

    private void saveBackpackToFile(BackpackData data) {
        // FIXED: Save by backpackId, not playerId
        File file = new File(dataFolder, "backpacks/" + data.backpackId + ".json");
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save backpack data for " + data.backpackId, e);
        }
    }

    private BackpackData loadBackpackFromFile(String backpackId) {
        // FIXED: Load by backpackId, not playerId
        File file = new File(dataFolder, "backpacks/" + backpackId + ".json");
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            BackpackData data = gson.fromJson(reader, BackpackData.class);
            plugin.getLogger().info("Loaded backpack " + backpackId + " from file with " +
                    (data.items != null ? data.items.size() : 0) + " items");
            return data;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load backpack data for " + backpackId, e);
            // FIXED: Create backup of corrupted file
            File backup = new File(dataFolder, "backpacks/corrupted_" + backpackId + "_" + System.currentTimeMillis() + ".json");
            try {
                Files.copy(file.toPath(), backup.toPath());
                plugin.getLogger().warning("Created backup of corrupted backpack: " + backup.getName());
            } catch (IOException ex) {
                plugin.getLogger().log(Level.SEVERE, "Failed to backup corrupted file", ex);
            }
            return null;
        }
    }

    // ==================== TELEPORT PEARL DATA ====================

    public static class TeleportPearlData {
        public UUID playerId;
        public String pearlId;
        public String worldName;
        public double x, y, z;
        public float yaw, pitch;
        public long lastSet;

        public TeleportPearlData(UUID playerId, String pearlId) {
            this.playerId = playerId;
            this.pearlId = pearlId;
        }
    }

    public void saveTeleportLocation(UUID playerId, String pearlId, String world, double x, double y, double z, float yaw, float pitch) {
        TeleportPearlData data = new TeleportPearlData(playerId, pearlId);
        data.worldName = world;
        data.x = x;
        data.y = y;
        data.z = z;
        data.yaw = yaw;
        data.pitch = pitch;
        data.lastSet = System.currentTimeMillis();

        teleportPearlCache.put(playerId, data);
        saveTeleportPearlToFile(data);
    }

    public TeleportPearlData loadTeleportLocation(UUID playerId, String pearlId) {
        TeleportPearlData data = teleportPearlCache.get(playerId);
        if (data == null) {
            data = loadTeleportPearlFromFile(playerId);
            if (data != null) {
                teleportPearlCache.put(playerId, data);
            }
        }

        if (data != null && data.pearlId.equals(pearlId)) {
            return data;
        }

        return null;
    }

    private void saveTeleportPearlToFile(TeleportPearlData data) {
        File file = new File(dataFolder, "teleport_pearls/" + data.playerId.toString() + ".json");
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save teleport pearl data for " + data.playerId, e);
        }
    }

    private TeleportPearlData loadTeleportPearlFromFile(UUID playerId) {
        File file = new File(dataFolder, "teleport_pearls/" + playerId.toString() + ".json");
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, TeleportPearlData.class);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load teleport pearl data for " + playerId, e);
            return null;
        }
    }

    // ==================== TRIAL KEY RING DATA ====================

    public static class TrialKeyRingData {
        public String ringId;
        public int normalKeys;
        public int ominousKeys;
        public long lastAccessed;

        public TrialKeyRingData(String ringId) {
            this.ringId = ringId;
            this.normalKeys = 0;
            this.ominousKeys = 0;
            this.lastAccessed = System.currentTimeMillis();
        }
    }

    public void saveTrialKeyRingData(String ringId, int normalKeys, int ominousKeys) {
        TrialKeyRingData data = new TrialKeyRingData(ringId);
        data.normalKeys = normalKeys;
        data.ominousKeys = ominousKeys;
        data.lastAccessed = System.currentTimeMillis();

        trialKeyRingCache.put(ringId, data);
        saveTrialKeyRingToFile(data);
    }

    public TrialKeyRingData loadTrialKeyRingData(String ringId) {
        TrialKeyRingData data = trialKeyRingCache.get(ringId);
        if (data == null) {
            data = loadTrialKeyRingFromFile(ringId);
            if (data != null) {
                trialKeyRingCache.put(ringId, data);
            } else {
                // Create new data if doesn't exist
                data = new TrialKeyRingData(ringId);
                trialKeyRingCache.put(ringId, data);
            }
        }

        data.lastAccessed = System.currentTimeMillis();
        return data;
    }

    private void saveTrialKeyRingToFile(TrialKeyRingData data) {
        File file = new File(dataFolder, "trial_key_rings/" + data.ringId + ".json");
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save trial key ring data for " + data.ringId, e);
        }
    }

    private TrialKeyRingData loadTrialKeyRingFromFile(String ringId) {
        File file = new File(dataFolder, "trial_key_rings/" + ringId + ".json");
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, TrialKeyRingData.class);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load trial key ring data for " + ringId, e);
            return null;
        }
    }

    // ==================== COOLDOWN DATA ====================

    public static class PlayerCooldowns {
        public UUID playerId;
        public Map<String, Long> cooldowns;

        public PlayerCooldowns(UUID playerId) {
            this.playerId = playerId;
            this.cooldowns = new HashMap<>();
        }
    }

    public void setCooldown(UUID playerId, String abilityId, long cooldownEnd) {
        PlayerCooldowns data = cooldownCache.computeIfAbsent(playerId, PlayerCooldowns::new);
        data.cooldowns.put(abilityId, cooldownEnd);
        saveCooldownToFile(data);
    }

    public long getCooldown(UUID playerId, String abilityId) {
        PlayerCooldowns data = cooldownCache.get(playerId);
        if (data == null) {
            data = loadCooldownFromFile(playerId);
            if (data != null) {
                cooldownCache.put(playerId, data);
            }
        }

        if (data != null && data.cooldowns.containsKey(abilityId)) {
            return data.cooldowns.get(abilityId);
        }

        return 0;
    }

    public void clearExpiredCooldowns(UUID playerId) {
        PlayerCooldowns data = cooldownCache.get(playerId);
        if (data != null) {
            long now = System.currentTimeMillis();
            data.cooldowns.entrySet().removeIf(entry -> entry.getValue() < now);
            saveCooldownToFile(data);
        }
    }

    private void saveCooldownToFile(PlayerCooldowns data) {
        File file = new File(dataFolder, "cooldowns/" + data.playerId.toString() + ".json");
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save cooldown data for " + data.playerId, e);
        }
    }

    private PlayerCooldowns loadCooldownFromFile(UUID playerId) {
        File file = new File(dataFolder, "cooldowns/" + playerId.toString() + ".json");
        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, PlayerCooldowns.class);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load cooldown data for " + playerId, e);
            return null;
        }
    }

    // ==================== UTILITY METHODS ====================

    private List<String> serializeInventory(ItemStack[] items) {
        List<String> serialized = new ArrayList<>();
        for (ItemStack item : items) {
            serialized.add(serializeItemStack(item));
        }
        return serialized;
    }

    private ItemStack[] deserializeInventory(List<String> serialized) {
        ItemStack[] items = new ItemStack[serialized.size()];
        for (int i = 0; i < serialized.size(); i++) {
            items[i] = deserializeItemStack(serialized.get(i));
        }
        return items;
    }

    private String serializeItemStack(ItemStack item) {
        if (item == null) {
            return "";
        }

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeObject(item);
            dataOutput.close();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to serialize ItemStack", e);
            return "";
        }
    }

    private ItemStack deserializeItemStack(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }

        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            ItemStack item = (ItemStack) dataInput.readObject();
            dataInput.close();
            return item;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to deserialize ItemStack", e);
            return null;
        }
    }

    private void loadAllData() {
        plugin.getLogger().info("Loading all persistent data...");

        // FIXED: Load backpacks by backpackId
        File backpackFolder = new File(dataFolder, "backpacks");
        if (backpackFolder.exists()) {
            File[] backpackFiles = backpackFolder.listFiles((dir, name) -> name.endsWith(".json"));
            if (backpackFiles != null) {
                for (File file : backpackFiles) {
                    try {
                        String backpackId = file.getName().replace(".json", "");
                        BackpackData data = loadBackpackFromFile(backpackId);
                        if (data != null) {
                            backpackCache.put(backpackId, data);
                        }
                    } catch (Exception e) {
                        plugin.getLogger().warning("Invalid backpack file: " + file.getName());
                    }
                }
                plugin.getLogger().info("Loaded " + backpackCache.size() + " backpack(s)");
            }
        }

        // Load teleport pearls
        File pearlFolder = new File(dataFolder, "teleport_pearls");
        if (pearlFolder.exists()) {
            File[] pearlFiles = pearlFolder.listFiles((dir, name) -> name.endsWith(".json"));
            if (pearlFiles != null) {
                for (File file : pearlFiles) {
                    try {
                        String fileName = file.getName().replace(".json", "");
                        UUID playerId = UUID.fromString(fileName);
                        TeleportPearlData data = loadTeleportPearlFromFile(playerId);
                        if (data != null) {
                            teleportPearlCache.put(playerId, data);
                        }
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid teleport pearl file: " + file.getName());
                    }
                }
                plugin.getLogger().info("Loaded " + teleportPearlCache.size() + " teleport pearl(s)");
            }
        }

        // Load trial key rings
        File ringFolder = new File(dataFolder, "trial_key_rings");
        if (ringFolder.exists()) {
            File[] ringFiles = ringFolder.listFiles((dir, name) -> name.endsWith(".json"));
            if (ringFiles != null) {
                for (File file : ringFiles) {
                    String ringId = file.getName().replace(".json", "");
                    TrialKeyRingData data = loadTrialKeyRingFromFile(ringId);
                    if (data != null) {
                        trialKeyRingCache.put(ringId, data);
                    }
                }
                plugin.getLogger().info("Loaded " + trialKeyRingCache.size() + " trial key ring(s)");
            }
        }

        plugin.getLogger().info("All persistent data loaded successfully!");
    }

    public void saveAllData() {
        plugin.getLogger().info("Saving all persistent data...");

        // Save all cached data
        backpackCache.values().forEach(this::saveBackpackToFile);
        teleportPearlCache.values().forEach(this::saveTeleportPearlToFile);
        trialKeyRingCache.values().forEach(this::saveTrialKeyRingToFile);
        cooldownCache.values().forEach(this::saveCooldownToFile);

        plugin.getLogger().info("All persistent data saved successfully!");
    }

    public void cleanup() {
        saveAllData();
        backpackCache.clear();
        teleportPearlCache.clear();
        trialKeyRingCache.clear();
        cooldownCache.clear();
    }
}