package com.mcbzh.customitems.managers;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.abilities.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.stream.Collectors;

public class AbilityManager {

    private final CustomItemsPlugin plugin;
    private final Map<String, Ability> abilities;
    private final Map<String, Long> cooldowns;
    private final Map<UUID, Map<String, Object>> playerData;
    private final Set<String> hotbarTalismans;
    private final Set<String> offhandTalismans;

    public AbilityManager(CustomItemsPlugin plugin) {
        this.plugin = plugin;
        this.abilities = new HashMap<>();
        this.cooldowns = new HashMap<>();
        this.playerData = new HashMap<>();
        this.hotbarTalismans = Set.of(
                "rabbits_foot_talisman",
                "spider_eye_pendant",
                "nautilus_shell_charm",
                "lumber_charm",      // NEW
                "fortune_charm"      // NEW
        );
        this.offhandTalismans = Set.of(
                "phantom_membrane_glider",
                "fire_resist_charm",
                "mining_gauntlets"   // NEW
        );

        registerAbilities();
        startPassiveChecks();
    }

    private void registerAbilities() {
        abilities.put("auto_smelt_pickaxe", new AutoSmeltAbility());
        abilities.put("tree_cutter_axe", new TreeCutterAbility());
        abilities.put("vein_miner_pickaxe", new VeinMinerAbility());
        abilities.put("magnet_ring", new MagnetRingAbility());
        abilities.put("night_vision_goggles", new NightVisionAbility());
        abilities.put("speed_boots", new SpeedBootsAbility());
        abilities.put("grappling_hook", new GrapplingHookAbility());
        abilities.put("auto_replant_hoe", new AutoReplantAbility());
        abilities.put("rabbits_foot_talisman", new RabbitsFootTalismanAbility());
        abilities.put("spider_eye_pendant", new SpiderEyePendantAbility());
        abilities.put("nautilus_shell_charm", new NautilusShellCharmAbility());
        abilities.put("phantom_membrane_glider", new PhantomMembraneGliderAbility());
        abilities.put("fire_resist_charm", new FireResistCharmAbility());
        abilities.put("breeze_rod_dash", new BreezeRodDashAbility());
        abilities.put("amethyst_reveal", new AmethystRevealAbility());
        abilities.put("prismarine_shard_sonar", new PrismarineShardSonarAbility());
        abilities.put("honey_regeneration_potion", new HoneyRegenerationAbility());
        abilities.put("trial_key_ring", new TrialKeyRingAbility());
        abilities.put("wither_bone_mace", new WitherBoneMaceAbility());
        abilities.put("lightning_conductor_trident", new LightningConductorAbility());
        abilities.put("bee_saddle", new BeeSaddleAbility());
        abilities.put("guardian_golem_core", new GuardianGolemAbility());
        abilities.put("villager_mover", new VillagerMoverAbility());
        abilities.put("spawner_pickaxe", new SpawnerPickaxeAbility());
        abilities.put("web_slinger_gloves", new WebSlingerGlovesAbility(plugin));
        abilities.put("anchor_chain", new AnchorChainAbility(plugin));
        abilities.put("sniffer_egg_tracker", new SnifferEggTrackerAbility());
        // NEW CUSTOM ITEMS - FIXED: Pass plugin instance
        abilities.put("firework_crossbow", new FireworkCrossbowAbility(plugin));
        abilities.put("ender_pouch", new EnderPouchAbility(plugin));           // FIXED
        abilities.put("harvester_scythe", new HarvesterScytheAbility());
        abilities.put("ranchers_lasso", new RanchersLassoAbility());
        abilities.put("mining_gauntlets", new MiningGauntletsAbility());
        abilities.put("lumber_charm", new LumberCharmAbility());
        abilities.put("fortune_charm", new FortuneCharmAbility());
        abilities.put("biome_compass", new BiomeCompassAbility());
        abilities.put("neptunes_rod", new NeptunesRodAbility());
        abilities.put("medic_kit", new MedicKitAbility(plugin));               // FIXED
        abilities.put("bards_lute", new BardsLuteAbility(plugin));             // FIXED
        abilities.put("swap_orb", new SwapOrbAbility());
        abilities.put("gamblers_coin", new GamblersCoinAbility());
        abilities.put("disguise_mask", new DisguiseMaskAbility());
        abilities.put("crimson_grappling_hook", new CrimsonGrapplingHookAbility());
        abilities.put("chorus_fruit_staff", new ChorusFruitStaffAbility());
        abilities.put("reality_anchor", new RealityAnchorAbility());
        abilities.put("villager_charm", new VillagerCharmAbility());
        abilities.put("wind_spear", new WindSpearAbility());
    }

    public Ability getAbility(String itemId) {
        return abilities.get(itemId);
    }

    public boolean hasCooldown(Player player, String itemId) {
        String key = buildCooldownKey(player.getUniqueId(), itemId);
        Long cooldownEnd = cooldowns.get(key);
        if (cooldownEnd == null) {
            return false;
        }
        if (System.currentTimeMillis() >= cooldownEnd) {
            cooldowns.remove(key);
            return false;
        }
        return true;
    }

    public void setCooldown(Player player, String itemId, long milliseconds) {
        if (milliseconds <= 0) return;
        String key = buildCooldownKey(player.getUniqueId(), itemId);
        cooldowns.put(key, System.currentTimeMillis() + milliseconds);
    }

    public long getRemainingCooldown(Player player, String itemId) {
        String key = buildCooldownKey(player.getUniqueId(), itemId);
        Long cooldownEnd = cooldowns.get(key);
        if (cooldownEnd == null) return 0;

        long remaining = cooldownEnd - System.currentTimeMillis();
        if (remaining <= 0) {
            cooldowns.remove(key);
            return 0;
        }
        return remaining;
    }

    public Map<String, Object> getPlayerData(Player player) {
        return playerData.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());
    }

    public void setPlayerData(Player player, String key, Object value) {
        getPlayerData(player).put(key, value);
    }

    public Object getPlayerData(Player player, String key) {
        return getPlayerData(player).get(key);
    }

    public void removePlayerData(Player player) {
        playerData.remove(player.getUniqueId());
        UUID uuid = player.getUniqueId();
        Set<String> keysToRemove = cooldowns.keySet().stream()
                .filter(key -> key.startsWith(uuid + ":"))
                .collect(Collectors.toSet());
        keysToRemove.forEach(cooldowns::remove);
    }

    private String buildCooldownKey(UUID uuid, String itemId) {
        return uuid + ":" + itemId;
    }

    private void startPassiveChecks() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    triggerHotbarTalismans(player);
                    triggerOffhandTalismans(player);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void triggerHotbarTalismans(Player player) {
        Set<String> activeIds = new HashSet<>();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            String itemId = plugin.getItemManager().getCustomItemId(stack);
            if (itemId == null || !hotbarTalismans.contains(itemId)) continue;
            if (!plugin.getConfig().getBoolean("items." + itemId + ".enabled", true)) continue;
            if (!player.hasPermission("customitems.use." + itemId)) continue;
            if (!activeIds.add(itemId)) continue;

            Ability ability = getAbility(itemId);
            if (ability != null && ability.canUse(player)) {
                ability.execute(player, null);
            }
        }
    }

    private void triggerOffhandTalismans(Player player) {
        ItemStack offhand = player.getInventory().getItemInOffHand();
        String itemId = plugin.getItemManager().getCustomItemId(offhand);
        if (itemId == null || !offhandTalismans.contains(itemId)) return;
        if (!plugin.getConfig().getBoolean("items." + itemId + ".enabled", true)) return;
        if (!player.hasPermission("customitems.use." + itemId)) return;

        Ability ability = getAbility(itemId);
        if (ability != null && ability.canUse(player)) {
            ability.execute(player, null);
        }
    }
}