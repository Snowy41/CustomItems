package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

import java.util.ArrayList;
import java.util.List;

public class VillagerTradeListener implements Listener {

    private final CustomItemsPlugin plugin;

    public VillagerTradeListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onVillagerTradeOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        if (!(event.getInventory().getHolder() instanceof Villager)) return;

        Player player = (Player) event.getPlayer();
        Villager villager = (Villager) event.getInventory().getHolder();

        // Check if player has villager charm in inventory
        if (!hasVillagerCharmInInventory(player)) return;

        // Check if enabled
        if (!plugin.getConfig().getBoolean("items.villager_charm.enabled", true)) return;

        // Check permission
        if (!player.hasPermission("customitems.use.villager_charm") &&
                !player.hasPermission("customitems.use.*")) {
            return;
        }

        // Get discount percentage from config (default 25%)
        double discountPercent = plugin.getConfig().getDouble("items.villager_charm.discount_percent", 25.0);

        // Apply discount to villager trades
        applyDiscount(villager, discountPercent);
    }

    /**
     * Check if player has villager charm in their inventory
     */
    private boolean hasVillagerCharmInInventory(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null) continue;
            String itemId = plugin.getItemManager().getCustomItemId(item);
            if ("villager_charm".equals(itemId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Apply discount to all villager trades
     */
    private void applyDiscount(Villager villager, double discountPercent) {
        List<MerchantRecipe> recipes = villager.getRecipes();
        List<MerchantRecipe> discountedRecipes = new ArrayList<>();

        for (MerchantRecipe recipe : recipes) {
            // Create a new recipe with reduced special price (negative = discount)
            MerchantRecipe discountedRecipe = new MerchantRecipe(
                    recipe.getResult(),
                    recipe.getUses(),
                    recipe.getMaxUses(),
                    recipe.hasExperienceReward(),
                    recipe.getVillagerExperience(),
                    recipe.getPriceMultiplier()
            );

            // Copy ingredients
            for (ItemStack ingredient : recipe.getIngredients()) {
                if (ingredient != null) {
                    discountedRecipe.addIngredient(ingredient);
                }
            }

            // Calculate discount (negative special price = discount)
            // Get the first ingredient amount to calculate discount
            List<ItemStack> ingredients = recipe.getIngredients();
            if (!ingredients.isEmpty() && ingredients.get(0) != null) {
                int basePrice = ingredients.get(0).getAmount();
                int discount = (int) Math.ceil(basePrice * (discountPercent / 100.0));

                // Apply negative special price for discount
                discountedRecipe.setSpecialPrice(-discount);
            }

            discountedRecipe.setDemand(recipe.getDemand());

            discountedRecipes.add(discountedRecipe);
        }

        // Update villager with discounted recipes
        villager.setRecipes(discountedRecipes);
    }
}