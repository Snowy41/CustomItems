package com.mcbzh.customitems;

import com.mcbzh.customitems.abilities.BeeSaddleAbility;
import com.mcbzh.customitems.abilities.GuardianGolemAbility;
import com.mcbzh.customitems.abilities.SpiderEyePendantAbility;
import com.mcbzh.customitems.commands.BackpackAdminCommand;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.listeners.CustomItemsCommand;
import com.mcbzh.customitems.listeners.*;
import com.mcbzh.customitems.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

public class CustomItemsPlugin extends JavaPlugin {

    private static CustomItemsPlugin instance;
    private ItemManager itemManager;
    private ComponentManager componentManager;
    private ComponentRecipeManager componentRecipeManager;
    private AbilityManager abilityManager;
    private RecipeManager recipeManager;
    private CustomItemsGUIListener guiListener;
    private CustomDropsManager customDropsManager;
    private ChestLootManager chestLootManager;
    private DataManager dataManager;
    private CustomBlockManager customBlockManager;
    private CustomEnchantmentListener customEnchantmentListener;
    private GemManager gemManager;
    private SocketManager socketManager;
    private GemmingTableManager gemmingTableManager;
    private GemRecipeManager gemRecipeManager;
    private MiningSpeedListener miningSpeedListener;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize DataManager FIRST for persistent storage
        dataManager = new DataManager(this);

        // Initialize ComponentManager BEFORE ItemManager
        componentManager = new ComponentManager(this);
        getLogger().info("Registered " + componentManager.getAllComponentIds().size() + " components");

        // Initialize managers
        itemManager = new ItemManager(this);
        abilityManager = new AbilityManager(this);
        componentRecipeManager = new ComponentRecipeManager(this, componentManager);
        recipeManager = new RecipeManager(this);
        customDropsManager = new CustomDropsManager(this);
        chestLootManager = new ChestLootManager(this);
        customBlockManager = new CustomBlockManager(this);
        if (getConfig().getBoolean("gem_system.enabled", true)) {
            gemManager = new GemManager(this);
            socketManager = new SocketManager(this);
            gemmingTableManager = new GemmingTableManager(this);
            gemRecipeManager = new GemRecipeManager(this, gemManager);

            getLogger().info("Gem system initialized!");
            getLogger().info("- " + GemType.values().length + " gem types registered");
            getLogger().info("- Socket system enabled");
            getLogger().info("- Gemming tables enabled");
        }

        // Register listeners
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractEntityListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerItemHeldListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(this), this);
        guiListener = new CustomItemsGUIListener(this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(guiListener, this);
        getServer().getPluginManager().registerEvents(new EntityDamageListener(this), this);
        getServer().getPluginManager().registerEvents(new ProjectileListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerFishListener(this), this);
        getServer().getPluginManager().registerEvents(chestLootManager, this);
        AnvilListener anvilListener = new AnvilListener(this);
        getServer().getPluginManager().registerEvents(anvilListener, this);
        customEnchantmentListener = new CustomEnchantmentListener(this, anvilListener.getEnchantmentManager());
        getServer().getPluginManager().registerEvents(customEnchantmentListener, this);
        customEnchantmentListener.startPassiveChecks();
        getServer().getPluginManager().registerEvents(new CustomCraftingListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerTeleportListener(this), this);
        getServer().getPluginManager().registerEvents(new CrossbowListener(this), this);
        getServer().getPluginManager().registerEvents(new PortableCraftingTableListener(this), this);
        getServer().getPluginManager().registerEvents(new SleepingBagListener(this), this);
        getServer().getPluginManager().registerEvents(new CustomFurnaceListener(this), this);
        getServer().getPluginManager().registerEvents(new TrialKeyRingListener(this), this);
        getServer().getPluginManager().registerEvents(new VillagerTradeListener(this), this);
        getServer().getPluginManager().registerEvents(new RiptideListener(this), this);
        // FIXED: Register PlayerStateListener for disconnect/death handling
        getServer().getPluginManager().registerEvents(new PlayerStateListener(this), this);
        MiningSpeedListener miningSpeedListener = new MiningSpeedListener(this);
        getServer().getPluginManager().registerEvents(miningSpeedListener, this);
        this.miningSpeedListener = miningSpeedListener;
        getServer().getPluginManager().registerEvents(new CustomFurnaceHopperListener(this), this);
        getServer().getPluginManager().registerEvents(new SpeedBootsListener(this), this);


        if (gemManager != null) {
            getServer().getPluginManager().registerEvents(
                    new GemmingTableListener(this), this);

            // Register gem persistence listener to ensure gems survive restarts
            getServer().getPluginManager().registerEvents(
                    new GemPersistenceListener(this), this);

            getLogger().info("Gem persistence system enabled - gems will survive restarts!");
        }

        // Register commands - FIXED: Register both executor AND tab completer
        CustomItemsCommand commandHandler = new CustomItemsCommand(this);
        getCommand("customitems").setExecutor(commandHandler);
        getCommand("customitems").setTabCompleter(commandHandler);

        // FIXED: Register backpack admin command
        BackpackAdminCommand backpackAdminCommand = new BackpackAdminCommand(this);
        getCommand("backpackadmin").setExecutor(backpackAdminCommand);


        getLogger().info("CustomItems plugin has been enabled!");
        getLogger().info("=== REGISTERED ABILITIES ===");

        if (abilityManager.getAbility("grappling_hook") != null) {
            getLogger().info("✓ grappling_hook is registered");
        } else {
            getLogger().warning("✗ grappling_hook is NOT registered!");
        }

        if (abilityManager.getAbility("magnet_ring") != null) {
            getLogger().info("✓ magnet_ring is registered");
        } else {
            getLogger().warning("✗ magnet_ring is NOT registered!");
        }

        getLogger().info("=== CUSTOM DROPS ===");
        getLogger().info("Mob drops: " + (getConfig().getBoolean("mob_drops.enabled", true) ? "ENABLED" : "DISABLED"));
        getLogger().info("Chest loot: " + (getConfig().getBoolean("chest_loot.enabled", true) ? "ENABLED" : "DISABLED"));

        getLogger().info("=== DATA PERSISTENCE ===");
        getLogger().info("DataManager initialized - backpacks will persist across restarts!");

        getLogger().info("=== COMPONENTS ===");
        getLogger().info("Component system initialized with " + componentManager.getAllComponentIds().size() + " components");
    }

    @Override
    public void onDisable() {
        // Save all persistent data before shutdown
        if (dataManager != null) {
            getLogger().info("Saving all persistent data...");
            dataManager.saveAllData();
            dataManager.cleanup();
        }

        // Save custom block locations
        if (customBlockManager != null) {
            customBlockManager.saveAllData();
        }
        if (miningSpeedListener != null) {
            miningSpeedListener.cleanup();
        }
        // Cleanup all Spider Eye Pendant tasks
        SpiderEyePendantAbility.cleanupAllTasks();

        BeeSaddleAbility.cleanupAllBees();
        GuardianGolemAbility.cleanupAllGolems();

        getLogger().info("CustomItems plugin has been disabled!");
    }

    public static CustomItemsPlugin getInstance() {
        return instance;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }

    public ComponentManager getComponentManager() {
        return componentManager;
    }

    public ComponentRecipeManager getComponentRecipeManager() {
        return componentRecipeManager;
    }

    public AbilityManager getAbilityManager() {
        return abilityManager;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    public CustomBlockManager getCustomBlockManager() {
        return customBlockManager;
    }

    public CustomItemsGUIListener getGuiListener() {
        return guiListener;
    }

    public CustomDropsManager getCustomDropsManager() {
        return customDropsManager;
    }

    public ChestLootManager getChestLootManager() {
        return chestLootManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public CustomEnchantmentListener getCustomEnchantmentListener() {
        return customEnchantmentListener;
    }

    public GemManager getGemManager() { return gemManager; }

    public SocketManager getSocketManager() { return socketManager; }

    public GemmingTableManager getGemmingTableManager() { return gemmingTableManager; }

    public GemRecipeManager getGemRecipeManager() { return gemRecipeManager; }
}