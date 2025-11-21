package com.mcbzh.customitems.listeners;

import com.mcbzh.customitems.CustomItemsPlugin;
import com.mcbzh.customitems.gems.GemType;
import com.mcbzh.customitems.managers.ItemManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.stream.Collectors;

import static com.mcbzh.customitems.managers.ItemManager.ItemCategory.BOOKS;

public class CustomItemsGUIListener implements Listener {

    private final CustomItemsPlugin plugin;
    private static final int ITEMS_PER_PAGE = 36; // Changed from 45 to 36 (4 rows instead of 5)

    // Enhanced tracking
    private final Map<UUID, Integer> playerItemPage = new HashMap<>();
    private final Map<UUID, Integer> playerComponentPage = new HashMap<>();
    private final Map<UUID, String> playerGUIMode = new HashMap<>();
    private final Map<UUID, Set<String>> playerFavorites = new HashMap<>();
    private final Map<UUID, String> playerSearchQuery = new HashMap<>();
    private final Map<UUID, ItemFilter> playerFilter = new HashMap<>();
    private final Map<UUID, SortType> playerSortType = new HashMap<>();
    private final Map<UUID, LinkedList<String>> recentlyViewed = new HashMap<>();
    private final Map<UUID, Integer> playerGemPage = new HashMap<>();

    public enum ItemFilter {
        ALL("All Items", Material.COMPASS),
        TOOLS("Tools & Weapons", Material.DIAMOND_PICKAXE),
        ARMOR("Armor", Material.DIAMOND_CHESTPLATE),
        UTILITY("Utility", Material.ENDER_CHEST),
        FOOD("Food", Material.GOLDEN_APPLE),
        TALISMANS("Talismans", Material.RABBIT_FOOT),
        BOOKS("Enchant Books", Material.ENCHANTED_BOOK),
        CRAFTABLE("Can Craft", Material.CRAFTING_TABLE),
        FAVORITES("Favorites", Material.NETHER_STAR);

        final String displayName;
        final Material icon;

        ItemFilter(String displayName, Material icon) {
            this.displayName = displayName;
            this.icon = icon;
        }
    }

    public enum SortType {
        ALPHABETICAL("A-Z", "Sort alphabetically"),
        REVERSE_ALPHA("Z-A", "Reverse alphabetical"),
        TIER("By Tier", "Sort by component tier"),
        CATEGORY("By Category", "Group by item type");

        final String displayName;
        final String description;

        SortType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
    }

    public CustomItemsGUIListener(CustomItemsPlugin plugin) {
        this.plugin = plugin;
    }

    public void openGUI(Player player) {
        playerItemPage.put(player.getUniqueId(), 0);
        playerGUIMode.put(player.getUniqueId(), "items");
        playerFilter.putIfAbsent(player.getUniqueId(), ItemFilter.ALL);
        playerSortType.putIfAbsent(player.getUniqueId(), SortType.ALPHABETICAL);
        playerFavorites.putIfAbsent(player.getUniqueId(), new HashSet<>());
        showItemsPage(player, 0);
    }

    public void openCustomItemsGUI(Player player) {
        openGUI(player);
    }

    private List<String> getFilteredItems(Player player) {
        Set<String> allItemIds = plugin.getItemManager().getAllCustomItemIds();
        ItemFilter filter = playerFilter.getOrDefault(player.getUniqueId(), ItemFilter.ALL);

        List<String> filtered = new ArrayList<>();

        for (String itemId : allItemIds) {
            // Apply filter
            if (filter == ItemFilter.FAVORITES) {
                if (!playerFavorites.getOrDefault(player.getUniqueId(), new HashSet<>()).contains(itemId)) {
                    continue;
                }
            } else if (filter == ItemFilter.CRAFTABLE) {
                if (!canPlayerCraft(player, itemId)) {
                    continue;
                }
            } else if (filter != ItemFilter.ALL) {
                if (!matchesFilter(itemId, filter)) {
                    continue;
                }
            }

            filtered.add(itemId);
        }

        // Apply sorting
        SortType sortType = playerSortType.getOrDefault(player.getUniqueId(), SortType.ALPHABETICAL);
        filtered.sort((a, b) -> compareItems(a, b, sortType));

        return filtered;
    }

    private boolean matchesFilter(String itemId, ItemFilter filter) {
        // Use the ItemManager's category system
        ItemManager.ItemCategory itemCategory = plugin.getItemManager().getItemCategory(itemId);

        switch (filter) {
            case TOOLS:
                return itemCategory == ItemManager.ItemCategory.TOOLS;
            case ARMOR:
                return itemCategory == ItemManager.ItemCategory.ARMOR;
            case UTILITY:
                return itemCategory == ItemManager.ItemCategory.UTILITY;
            case FOOD:
                return itemCategory == ItemManager.ItemCategory.FOOD;
            case TALISMANS:
                return itemCategory == ItemManager.ItemCategory.TALISMANS;
            case BOOKS:
                return itemCategory == ItemManager.ItemCategory.BOOKS;
            default:
                return true;
        }
    }

    private boolean canPlayerCraft(Player player, String itemId) {
        ItemStack[] recipe = plugin.getRecipeManager().getRecipeIngredients(itemId);
        if (recipe == null) return false;

        Map<String, Integer> required = new HashMap<>();
        for (ItemStack ingredient : recipe) {
            if (ingredient == null) continue;

            String compId = plugin.getComponentManager().getComponentId(ingredient);
            if (compId != null) {
                required.merge(compId, 1, Integer::sum);
            } else {
                // Regular material
                String matKey = ingredient.getType().name();
                required.merge(matKey, ingredient.getAmount(), Integer::sum);
            }
        }

        // Check player inventory
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            int has = 0;
            for (ItemStack item : player.getInventory().getContents()) {
                if (item == null) continue;

                String compId = plugin.getComponentManager().getComponentId(item);
                if (compId != null && compId.equals(entry.getKey())) {
                    has += item.getAmount();
                } else if (item.getType().name().equals(entry.getKey())) {
                    has += item.getAmount();
                }
            }

            if (has < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    private int compareItems(String a, String b, SortType sortType) {
        switch (sortType) {
            case ALPHABETICAL:
                return a.compareToIgnoreCase(b);

            case REVERSE_ALPHA:
                return b.compareToIgnoreCase(a);

            case TIER:
                // Check if they're components first
                int tierA = plugin.getComponentManager().getComponentTier(a);
                int tierB = plugin.getComponentManager().getComponentTier(b);

                // If both are components with valid tiers, sort by tier
                if (tierA > 0 && tierB > 0) {
                    int tierCompare = Integer.compare(tierA, tierB);
                    if (tierCompare != 0) {
                        return tierCompare;
                    }
                }

                // If one is a component and the other isn't, components come first
                if (tierA > 0 && tierB == 0) return -1;
                if (tierA == 0 && tierB > 0) return 1;

                // Otherwise fall back to alphabetical
                return a.compareToIgnoreCase(b);

            case CATEGORY:
                // Get categories for both items
                ItemManager.ItemCategory catA = plugin.getItemManager().getItemCategory(a);
                ItemManager.ItemCategory catB = plugin.getItemManager().getItemCategory(b);

                // If both have categories, sort by category first
                if (catA != null && catB != null) {
                    int categoryCompare = catA.compareTo(catB);
                    if (categoryCompare != 0) {
                        return categoryCompare;
                    }
                }

                // If one has a category and the other doesn't
                if (catA != null && catB == null) return -1;
                if (catA == null && catB != null) return 1;

                // Within the same category or both uncategorized, sort alphabetically
                return a.compareToIgnoreCase(b);

            default:
                return a.compareToIgnoreCase(b);
        }
    }


    private void showGemsPage(Player player, int page) {
        if (plugin.getGemManager() == null) {
            player.sendMessage("§c§l✗ §7Gem system is not enabled!");
            return;
        }

        List<String> gemList = new ArrayList<>(plugin.getGemManager().getAllGemIds());
        Collections.sort(gemList);

        int totalPages = Math.max(1, (int) Math.ceil((double) gemList.size() / ITEMS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        Inventory gui = Bukkit.createInventory(null, 54,
                "§5§lGems §7(Page " + (page + 1) + "/" + totalPages + ")");

        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, gemList.size());

        // Add gems (slots 0-35)
        int slot = 0;
        for (int i = startIndex; i < endIndex; i++) {
            String gemName = gemList.get(i);
            ItemStack gem = plugin.getGemManager().getGem(gemName);

            if (gem != null) {
                gem = gem.clone();
                ItemMeta meta = gem.getItemMeta();

                if (meta != null) {
                    List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

                    try {
                        GemType gemType = GemType.valueOf(gemName);

                        lore.add("");
                        lore.add("§7§m                    ");
                        lore.add("§7ID: §e" + gemName.toLowerCase());
                        lore.add("§7Tier: " + gemType.getTierColor() + gemType.getTierName());

                        // Check if recipe exists using the correct method
                        ItemStack[] recipe = getGemRecipeIngredients(gemName);

                        if (recipe != null) {
                            lore.add("§a✓ Has crafting recipe");
                            lore.add("§7Right-click to view recipe!");
                        } else {
                            lore.add("§c✗ No crafting recipe");
                        }

                        lore.add("");
                        lore.add("§d§lUSAGE:");
                        lore.add("§7• Insert into socketed items");
                        lore.add("§7• Use at a §5Gemming Table");

                        if (player.isOp() || player.hasPermission("customitems.give")) {
                            lore.add("");
                            lore.add("§a§l▶ Left-click: §aGet gem");
                            lore.add("§b§l▶ Right-click: §bView recipe");
                        } else {
                            lore.add("");
                            lore.add("§b§l▶ Click: §bView recipe");
                        }

                        meta.setLore(lore);
                        gem.setItemMeta(meta);
                    } catch (IllegalArgumentException e) {
                        // Invalid gem type, skip
                        continue;
                    }
                }

                gui.setItem(slot++, gem);
            }
        }

        // Fill row 5 (slots 36-44) with decorative glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 36; i < 45; i++) {
            gui.setItem(i, filler);
        }

        // Navigation buttons (row 6, slots 45-53)
        if (page > 0) {
            ItemStack prevPage = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prevPage.getItemMeta();
            prevMeta.setDisplayName("§a§l← Previous Page");
            prevMeta.setLore(Arrays.asList(
                    "§7Go to page " + page,
                    "§7Current: §e" + (page + 1) + "/" + totalPages
            ));
            prevPage.setItemMeta(prevMeta);
            gui.setItem(45, prevPage);
        }

        // Gem system info button (slot 46)
        ItemStack info = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName("§5§lGem System Info");
        infoMeta.setLore(Arrays.asList(
                "§7Total Gems: §e" + gemList.size(),
                "§7Tiers: §73 (Common/Rare/Legendary)",
                "",
                "§d§lHow to Use:",
                "§71. Craft or obtain gems",
                "§72. Get a Socket Scroll",
                "§73. Use Gemming Table to socket items",
                "§74. Insert gems for powerful bonuses!"
        ));
        info.setItemMeta(infoMeta);
        gui.setItem(46, info);

        // Socket Scroll info button (slot 47)
        ItemStack scrollInfo = new ItemStack(Material.PAPER);
        ItemMeta scrollMeta = scrollInfo.getItemMeta();
        scrollMeta.setDisplayName("§e§lSocket Scroll");
        scrollMeta.setLore(Arrays.asList(
                "§7Required to add sockets to items",
                "§7Adds 1-3 random sockets",
                "",
                "§7Drop from hostile mobs (0.5%)",
                "§7or craft if recipe enabled"
        ));
        scrollInfo.setItemMeta(scrollMeta);
        gui.setItem(47, scrollInfo);

        // Gemming Table info button (slot 48)
        ItemStack tableInfo = new ItemStack(Material.SMITHING_TABLE);
        ItemMeta tableMeta = tableInfo.getItemMeta();
        tableMeta.setDisplayName("§5§lGemming Table");
        tableMeta.setLore(Arrays.asList(
                "§7Station for socketing items",
                "§7Right-click to use",
                "",
                "§7Check recipe to craft!"
        ));
        tableInfo.setItemMeta(tableMeta);
        gui.setItem(48, tableInfo);

        // VIEW SWITCHER - Cycles through Items → Components → Gems (slot 49)
        ItemStack viewSwitcher = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta switcherMeta = viewSwitcher.getItemMeta();
        switcherMeta.setDisplayName("§d§lSwitch View");

        List<String> switcherLore = new ArrayList<>();
        switcherLore.add("§7Current: §5Gems");
        switcherLore.add("");
        switcherLore.add("§7Click to switch to:");
        switcherLore.add("§d➜ Items");

        switcherMeta.setLore(switcherLore);
        viewSwitcher.setItemMeta(switcherMeta);
        gui.setItem(49, viewSwitcher);

        // Close button (slot 50)
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName("§c§lClose");
        closeMeta.setLore(Arrays.asList("§7Click to close"));
        close.setItemMeta(closeMeta);
        gui.setItem(50, close);

        // Next page
        if (page < totalPages - 1) {
            ItemStack nextPage = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = nextPage.getItemMeta();
            nextMeta.setDisplayName("§a§lNext Page →");
            nextMeta.setLore(Arrays.asList(
                    "§7Go to page " + (page + 2),
                    "§7Current: §e" + (page + 1) + "/" + totalPages
            ));
            nextPage.setItemMeta(nextMeta);
            gui.setItem(53, nextPage);
        }

        playerGemPage.put(player.getUniqueId(), page);
        playerGUIMode.put(player.getUniqueId(), "gems");
        player.openInventory(gui);
    }

    // Add this method to get gem recipe ingredients from GemRecipeManager
    private ItemStack[] getGemRecipeIngredients(String gemName) {
        if (plugin.getGemRecipeManager() == null) return null;

        try {
            GemType gemType = GemType.valueOf(gemName);
            // Get the recipe from Bukkit's recipe registry
            NamespacedKey key = new NamespacedKey(plugin, "gem_" + gemName.toLowerCase());
            org.bukkit.inventory.Recipe recipe = Bukkit.getRecipe(key);

            if (recipe instanceof ShapedRecipe) {
                ShapedRecipe shapedRecipe = (ShapedRecipe) recipe;
                String[] shape = shapedRecipe.getShape();
                Map<Character, ItemStack> ingredientMap = shapedRecipe.getIngredientMap();

                ItemStack[] ingredients = new ItemStack[9];
                for (int row = 0; row < 3; row++) {
                    String rowPattern = row < shape.length ? shape[row] : "   ";
                    for (int col = 0; col < 3; col++) {
                        char c = col < rowPattern.length() ? rowPattern.charAt(col) : ' ';
                        if (c != ' ' && ingredientMap.containsKey(c)) {
                            ingredients[row * 3 + col] = ingredientMap.get(c);
                        }
                    }
                }
                return ingredients;
            }
        } catch (IllegalArgumentException e) {
            // Invalid gem type
        }
        return null;
    }

    private void showItemsPage(Player player, int page) {
        List<String> itemList = getFilteredItems(player);
        int totalPages = Math.max(1, (int) Math.ceil((double) itemList.size() / ITEMS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        ItemFilter filter = playerFilter.getOrDefault(player.getUniqueId(), ItemFilter.ALL);
        String filterName = filter == ItemFilter.ALL ? "" : " §8[" + filter.displayName + "]";

        Inventory gui = Bukkit.createInventory(null, 54,
                "§6§lCustom Items" + filterName + " §7(" + (page + 1) + "/" + totalPages + ")");

        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, itemList.size());

        // Add items (slots 0-35 only, 4 rows)
        int slot = 0;
        Set<String> favorites = playerFavorites.getOrDefault(player.getUniqueId(), new HashSet<>());

        for (int i = startIndex; i < endIndex; i++) {
            String itemId = itemList.get(i);
            ItemStack item = plugin.getItemManager().getCustomItem(itemId);

            if (item != null) {
                item = item.clone();
                ItemMeta meta = item.getItemMeta();

                if (meta != null) {
                    List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

                    // Add favorite indicator
                    if (favorites.contains(itemId)) {
                        lore.add(0, "§e★ §7Favorited");
                    }

                    lore.add("");
                    lore.add("§7§m                    ");
                    lore.add("§7ID: §e" + itemId);

                    // Craftable indicator
                    boolean canCraft = canPlayerCraft(player, itemId);
                    ItemStack[] recipe = plugin.getRecipeManager().getRecipeIngredients(itemId);

                    if (recipe != null) {
                        if (canCraft) {
                            lore.add("§a✓ Can craft now!");
                        } else {
                            lore.add("§e◆ Has recipe (missing materials)");
                        }
                        lore.add("§7Right-click to view recipe!");
                    } else {
                        lore.add("§c✗ No crafting recipe");
                    }

                    // Add drop info
                    List<String> mobDrops = plugin.getCustomDropsManager().getMobDropInfo(itemId);
                    if (!mobDrops.isEmpty()) {
                        lore.add("");
                        lore.add("§c§l⚔ Mob Drops:");
                        lore.addAll(mobDrops.stream().limit(3).collect(Collectors.toList()));
                        if (mobDrops.size() > 3) {
                            lore.add("  §7... and " + (mobDrops.size() - 3) + " more");
                        }
                    }

                    List<String> chestLoot = plugin.getChestLootManager().getChestLootInfo(itemId);
                    if (!chestLoot.isEmpty()) {
                        lore.add("");
                        lore.add("§e§l⚑ Chest Loot:");
                        lore.addAll(chestLoot.stream().limit(3).collect(Collectors.toList()));
                        if (chestLoot.size() > 3) {
                            lore.add("  §7... and " + (chestLoot.size() - 3) + " more");
                        }
                    }

                    lore.add("");
                    if (player.isOp() || player.hasPermission("customitems.give")) {
                        lore.add("§a§l▶ Left-click: §aGet item");
                        lore.add("§b§l▶ Right-click: §bView recipe");
                        lore.add("§e§l▶ Shift-click: §e" +
                                (favorites.contains(itemId) ? "Unfavorite" : "Favorite"));
                    } else {
                        lore.add("§b§l▶ Click: §bView recipe");
                        lore.add("§e§l▶ Shift-click: §e" +
                                (favorites.contains(itemId) ? "Unfavorite" : "Favorite"));
                    }

                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }

                gui.setItem(slot++, item);
            }
        }

        // Fill row 5 (slots 36-44) with decorative glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 36; i < 45; i++) {
            gui.setItem(i, filler);
        }

        // Navigation buttons (row 6, slots 45-53)
        if (page > 0) {
            ItemStack prevPage = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prevPage.getItemMeta();
            prevMeta.setDisplayName("§a§l← Previous Page");
            prevMeta.setLore(Arrays.asList(
                    "§7Go to page " + page,
                    "§7Current: §e" + (page + 1) + "/" + totalPages
            ));
            prevPage.setItemMeta(prevMeta);
            gui.setItem(45, prevPage);
        }

        // Filter button (slot 46)
        ItemStack filterButton = new ItemStack(filter.icon);
        ItemMeta filterMeta = filterButton.getItemMeta();
        filterMeta.setDisplayName("§d§lFilter: §f" + filter.displayName);
        filterMeta.setLore(Arrays.asList(
                "§7Click to change filter",
                "",
                "§7Current: §e" + filter.displayName,
                "§7Items shown: §e" + itemList.size()
        ));
        filterButton.setItemMeta(filterMeta);
        gui.setItem(46, filterButton);

        // Sort button (slot 47)
        SortType sortType = playerSortType.getOrDefault(player.getUniqueId(), SortType.ALPHABETICAL);
        ItemStack sortButton = new ItemStack(Material.HOPPER);
        ItemMeta sortMeta = sortButton.getItemMeta();
        sortMeta.setDisplayName("§6§lSort: §e" + sortType.displayName);
        sortMeta.setLore(Arrays.asList(
                "§7Click to change sorting",
                "",
                "§7Current: §e" + sortType.displayName
        ));
        sortButton.setItemMeta(sortMeta);
        gui.setItem(47, sortButton);

        // Info/Stats button (slot 48)
        int totalItems = plugin.getItemManager().getAllCustomItemIds().size();
        int favoriteCount = favorites.size();
        int craftableCount = (int) plugin.getItemManager().getAllCustomItemIds().stream()
                .filter(id -> canPlayerCraft(player, id))
                .count();

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName("§b§lYour Progress");
        infoMeta.setLore(Arrays.asList(
                "§7Total Items: §e" + totalItems,
                "§7Can Craft: §a" + craftableCount,
                "§7Favorites: §e" + favoriteCount,
                "",
                "§7Showing: §e" + (endIndex - startIndex) + " §7items",
                "§7Page: §e" + (page + 1) + "/" + totalPages
        ));
        info.setItemMeta(infoMeta);
        gui.setItem(48, info);

        // VIEW SWITCHER - Cycles through Items → Components → Gems (slot 49)
        ItemStack viewSwitcher = new ItemStack(Material.CRAFTING_TABLE);
        ItemMeta switcherMeta = viewSwitcher.getItemMeta();
        switcherMeta.setDisplayName("§d§lSwitch View");

        List<String> switcherLore = new ArrayList<>();
        switcherLore.add("§7Current: §6Items");
        switcherLore.add("");
        switcherLore.add("§7Click to switch to:");
        switcherLore.add("§d➜ Components");

        if (plugin.getGemManager() != null) {
            switcherLore.add("§d➜ Gems");
        }

        switcherMeta.setLore(switcherLore);
        viewSwitcher.setItemMeta(switcherMeta);
        gui.setItem(49, viewSwitcher);

        // Close button (slot 50)
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName("§c§lClose");
        closeMeta.setLore(Arrays.asList("§7Click to close"));
        close.setItemMeta(closeMeta);
        gui.setItem(50, close);

        // Favorites button (slot 51)
        ItemStack favButton = new ItemStack(Material.NETHER_STAR);
        ItemMeta favMeta = favButton.getItemMeta();
        favMeta.setDisplayName("§e§l★ Favorites");
        favMeta.setLore(Arrays.asList(
                "§7Shift-click items to favorite",
                "§7Click here to view favorites",
                "",
                "§7Favorited: §e" + favoriteCount
        ));
        favButton.setItemMeta(favMeta);
        gui.setItem(51, favButton);

        // Next page
        if (page < totalPages - 1) {
            ItemStack nextPage = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = nextPage.getItemMeta();
            nextMeta.setDisplayName("§a§lNext Page →");
            nextMeta.setLore(Arrays.asList(
                    "§7Go to page " + (page + 2),
                    "§7Current: §e" + (page + 1) + "/" + totalPages
            ));
            nextPage.setItemMeta(nextMeta);
            gui.setItem(53, nextPage);
        }

        playerItemPage.put(player.getUniqueId(), page);
        playerGUIMode.put(player.getUniqueId(), "items");
        player.openInventory(gui);
    }


    private void handleGemsGUIClick(InventoryClickEvent event) {
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        int slot = event.getSlot();
        ClickType clickType = event.getClick();

        // Previous page (slot 45)
        if (slot == 45 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerGemPage.getOrDefault(player.getUniqueId(), 0);
            showGemsPage(player, currentPage - 1);
            return;
        }

        // Info buttons (slots 46-48) - do nothing
        if (slot >= 46 && slot <= 48) return;

        // VIEW SWITCHER (slot 49) - Switch back to Items
        if (slot == 49 && clickedItem.getType() == Material.DIAMOND_SWORD) {
            showItemsPage(player, 0);
            return;
        }

        // Close button (slot 50)
        if (slot == 50 && clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }

        // Next page (slot 53)
        if (slot == 53 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerGemPage.getOrDefault(player.getUniqueId(), 0);
            showGemsPage(player, currentPage + 1);
            return;
        }

        // Handle gem clicks (slots 0-35)
        if (slot >= 0 && slot < 36) {
            if (plugin.getGemManager() == null) return;

            GemType gemType = plugin.getGemManager().getGemType(clickedItem);
            if (gemType == null) return;

            String gemName = gemType.name();
            boolean isRightClick = clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT;
            boolean isLeftClick = clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT;

            if (player.isOp() || player.hasPermission("customitems.give")) {
                if (isLeftClick) {
                    ItemStack gem = plugin.getGemManager().getGem(gemType);
                    if (gem != null) {
                        if (player.getInventory().firstEmpty() == -1) {
                            player.getWorld().dropItemNaturally(player.getLocation(), gem);
                            player.sendMessage("§e§l⚠ §7Your inventory is full!");
                            player.sendMessage("§7The gem was dropped.");
                        } else {
                            player.getInventory().addItem(gem);
                            player.sendMessage("§a§l✓ §7You received " + gemType.getDisplayName() + " §7Gem!");
                        }
                    }
                } else if (isRightClick) {
                    showGemRecipe(player, gemName);
                }
            } else {
                if (isLeftClick || isRightClick) {
                    showGemRecipe(player, gemName);
                }
            }
        }
    }

    private void showGemRecipe(Player player, String gemName) {
        try {
            GemType gemType = GemType.valueOf(gemName);
            ItemStack displayGem = plugin.getGemManager().getGem(gemType);

            if (displayGem == null) {
                player.sendMessage("§c§l✗ §7Could not find that gem!");
                return;
            }

            String gemDisplayName = gemType.getDisplayName() + " §7Gem";

            Inventory recipeGUI = Bukkit.createInventory(null, 54, "§e§lGem Recipe: " + gemDisplayName);

            // Get actual recipe ingredients
            ItemStack[] recipeIngredients = getGemRecipeIngredients(gemName);

            if (recipeIngredients == null) {
                player.sendMessage("§c§l✗ §7This gem has no recipe!");
                return;
            }

            // Show crafting grid (slots 10, 11, 12, 19, 20, 21, 28, 29, 30)
            int[] craftingSlots = {10, 11, 12, 19, 20, 21, 28, 29, 30};

            for (int i = 0; i < 9 && i < recipeIngredients.length; i++) {
                if (recipeIngredients[i] != null) {
                    recipeGUI.setItem(craftingSlots[i], recipeIngredients[i]);
                }
            }

            // Arrow
            ItemStack arrow = new ItemStack(Material.ARROW);
            ItemMeta arrowMeta = arrow.getItemMeta();
            arrowMeta.setDisplayName("§a§lCrafts Into →");
            arrow.setItemMeta(arrowMeta);
            recipeGUI.setItem(23, arrow);

            // Result
            recipeGUI.setItem(25, displayGem.clone());

            // Info
            ItemStack info = new ItemStack(Material.BOOK);
            ItemMeta infoMeta = info.getItemMeta();
            infoMeta.setDisplayName("§5§lGem Information");
            infoMeta.setLore(Arrays.asList(
                    "§7Gem: " + gemDisplayName,
                    "§7Tier: " + gemType.getTierColor() + gemType.getTierName(),
                    "",
                    "§d§lStats:",
                    gemType.getDescription(),
                    "",
                    "§7Craft at crafting table",
                    "§7Use at §5Gemming Table"
            ));
            info.setItemMeta(infoMeta);
            recipeGUI.setItem(4, info);

            // Back button
            ItemStack back = new ItemStack(Material.SPECTRAL_ARROW);
            ItemMeta backMeta = back.getItemMeta();
            backMeta.setDisplayName("§e§l← Back");
            backMeta.setLore(Arrays.asList("§7Return to gems view"));
            back.setItemMeta(backMeta);
            recipeGUI.setItem(49, back);

            // Fill with glass
            ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
            ItemMeta fillerMeta = filler.getItemMeta();
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);

            for (int i = 0; i < 54; i++) {
                if (recipeGUI.getItem(i) == null) {
                    recipeGUI.setItem(i, filler);
                }
            }

            player.openInventory(recipeGUI);

        } catch (IllegalArgumentException e) {
            player.sendMessage("§c§l✗ §7Invalid gem type!");
        }
    }

    private Material getBaseMaterialForGem(GemType gemType) {
        switch (gemType) {
            case RUBY: return Material.REDSTONE;
            case SAPPHIRE: return Material.LAPIS_LAZULI;
            case EMERALD: return Material.EMERALD;
            case TOPAZ: return Material.GOLD_NUGGET;
            default: return Material.STONE;
        }
    }

    private Material getBlockMaterialForGem(GemType gemType) {
        switch (gemType) {
            case BLOOD_RUBY: return Material.REDSTONE_BLOCK;
            case OCEAN_SAPPHIRE: return Material.LAPIS_BLOCK;
            case FOREST_EMERALD: return Material.EMERALD_BLOCK;
            case SOLAR_TOPAZ: return Material.GOLD_BLOCK;
            default: return Material.STONE;
        }
    }

    private Material getSpecialMaterialForGem(GemType gemType) {
        switch (gemType) {
            case DRAGON_HEART: return Material.FIRE_CHARGE;
            case WITHER_SOUL: return Material.SOUL_SAND;
            case ENDER_CRYSTAL: return Material.END_CRYSTAL;
            case PRISM_SHARD: return Material.PRISMARINE_CRYSTALS;
            default: return Material.STONE;
        }
    }

    private Material getRareMaterialForGem(GemType gemType) {
        switch (gemType) {
            case DRAGON_HEART: return Material.DRAGON_BREATH;
            case WITHER_SOUL: return Material.WITHER_SKELETON_SKULL;
            case ENDER_CRYSTAL: return Material.DRAGON_HEAD;
            case PRISM_SHARD: return Material.HEART_OF_THE_SEA;
            default: return Material.NETHER_STAR;
        }
    }


    private void showComponentsPage(Player player, int page) {
        Set<String> allComponentIds = plugin.getComponentManager().getAllComponentIds();
        List<String> componentList = new ArrayList<>(allComponentIds);
        Collections.sort(componentList);

        int totalPages = Math.max(1, (int) Math.ceil((double) componentList.size() / ITEMS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        Inventory gui = Bukkit.createInventory(null, 54,
                "§d§lComponents §7(Page " + (page + 1) + "/" + totalPages + ")");

        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, componentList.size());

        // Add components (slots 0-35 only)
        int slot = 0;
        for (int i = startIndex; i < endIndex; i++) {
            String componentId = componentList.get(i);
            ItemStack component = plugin.getComponentManager().getComponent(componentId);

            if (component != null) {
                component = component.clone();
                ItemMeta meta = component.getItemMeta();

                if (meta != null) {
                    List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

                    int tier = plugin.getComponentManager().getComponentTier(componentId);
                    lore.add("");
                    lore.add("§7§m                    ");
                    lore.add("§7ID: §e" + componentId);

                    ItemStack[] recipe = plugin.getComponentRecipeManager().getRecipeIngredients(componentId);
                    if (recipe != null) {
                        lore.add("§a✓ Has crafting recipe");
                        lore.add("§7Right-click to view recipe!");
                    } else {
                        lore.add("§c✗ No crafting recipe");
                    }

                    if (player.isOp() || player.hasPermission("customitems.give")) {
                        lore.add("");
                        lore.add("§a§l▶ Left-click: §aGet component");
                        lore.add("§b§l▶ Right-click: §bView recipe");
                    } else {
                        lore.add("");
                        lore.add("§b§l▶ Click: §bView recipe");
                    }

                    meta.setLore(lore);
                    component.setItemMeta(meta);
                }

                gui.setItem(slot++, component);
            }
        }

        // Fill row 5 (slots 36-44) with decorative glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 36; i < 45; i++) {
            gui.setItem(i, filler);
        }

        // Navigation buttons (row 6, slots 45-53)
        if (page > 0) {
            ItemStack prevPage = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prevPage.getItemMeta();
            prevMeta.setDisplayName("§a§l← Previous Page");
            prevPage.setItemMeta(prevMeta);
            gui.setItem(45, prevPage);
        }

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName("§b§lComponent Info");
        infoMeta.setLore(Arrays.asList(
                "§7Total: §e" + componentList.size(),
                "§7Showing: §e" + (endIndex - startIndex),
                "§7Page: §e" + (page + 1) + "/" + totalPages
        ));
        info.setItemMeta(infoMeta);
        gui.setItem(48, info);

        // VIEW SWITCHER - Cycles through Items → Components → Gems (slot 49)
        ItemStack viewSwitcher = new ItemStack(Material.EMERALD);
        ItemMeta switcherMeta = viewSwitcher.getItemMeta();
        switcherMeta.setDisplayName("§d§lSwitch View");

        List<String> switcherLore = new ArrayList<>();
        switcherLore.add("§7Current: §dComponents");
        switcherLore.add("");
        switcherLore.add("§7Click to switch to:");

        if (plugin.getGemManager() != null) {
            switcherLore.add("§d➜ Gems");
        } else {
            switcherLore.add("§d➜ Items");
        }

        switcherMeta.setLore(switcherLore);
        viewSwitcher.setItemMeta(switcherMeta);
        gui.setItem(49, viewSwitcher);

        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName("§c§lClose");
        close.setItemMeta(closeMeta);
        gui.setItem(50, close);

        if (page < totalPages - 1) {
            ItemStack nextPage = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = nextPage.getItemMeta();
            nextMeta.setDisplayName("§a§lNext Page →");
            nextPage.setItemMeta(nextMeta);
            gui.setItem(53, nextPage);
        }

        playerComponentPage.put(player.getUniqueId(), page);
        playerGUIMode.put(player.getUniqueId(), "components");
        player.openInventory(gui);
    }


    private void showRecipe(Player player, String itemId, boolean isComponent) {
        // Add to recently viewed
        LinkedList<String> recent = recentlyViewed.computeIfAbsent(
                player.getUniqueId(), k -> new LinkedList<>());
        recent.remove(itemId);
        recent.addFirst(itemId);
        if (recent.size() > 5) recent.removeLast();

        ItemStack[] recipe;
        ItemStack displayItem;

        if (isComponent) {
            recipe = plugin.getComponentRecipeManager().getRecipeIngredients(itemId);
            displayItem = plugin.getComponentManager().getComponent(itemId);
        } else {
            recipe = plugin.getRecipeManager().getRecipeIngredients(itemId);
            displayItem = plugin.getItemManager().getCustomItem(itemId);
        }

        if (recipe == null) {
            player.sendMessage("§c§l✗ §7This " + (isComponent ? "component" : "item") + " has no recipe!");
            return;
        }

        String itemName = displayItem != null && displayItem.hasItemMeta() ?
                displayItem.getItemMeta().getDisplayName() : itemId;

        Inventory recipeGUI = Bukkit.createInventory(null, 54, "§e§lRecipe: " + itemName);

        // 3x3 crafting grid
        int[] craftingSlots = {10, 11, 12, 19, 20, 21, 28, 29, 30};
        for (int i = 0; i < 9 && i < recipe.length; i++) {
            if (recipe[i] != null) {
                recipeGUI.setItem(craftingSlots[i], recipe[i]);
            }
        }

        // Arrow
        ItemStack arrow = new ItemStack(Material.ARROW);
        ItemMeta arrowMeta = arrow.getItemMeta();
        arrowMeta.setDisplayName("§a§lCrafts Into →");
        arrow.setItemMeta(arrowMeta);
        recipeGUI.setItem(23, arrow);

        // Result
        if (displayItem != null) {
            recipeGUI.setItem(25, displayItem.clone());
        }

        // Info
        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName("§6§lRecipe Information");

        List<String> infoLore = new ArrayList<>(Arrays.asList(
                "§7Crafting recipe for:",
                itemName,
                "",
                "§7Arrange in crafting table"
        ));

        // Check if player can craft
        boolean canCraft = !isComponent && canPlayerCraft(player, itemId);
        if (canCraft) {
            infoLore.add("");
            infoLore.add("§a✓ You can craft this now!");
        } else if (!isComponent) {
            infoLore.add("");
            infoLore.add("§e◆ Missing materials");
        }

        infoMeta.setLore(infoLore);
        info.setItemMeta(infoMeta);
        recipeGUI.setItem(4, info);

        // Back button
        ItemStack back = new ItemStack(Material.SPECTRAL_ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName("§e§l← Back");
        backMeta.setLore(Arrays.asList("§7Return to browser"));
        back.setItemMeta(backMeta);
        recipeGUI.setItem(49, back);

        // Fill with glass
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);

        for (int i = 0; i < 54; i++) {
            if (recipeGUI.getItem(i) == null) {
                recipeGUI.setItem(i, filler);
            }
        }

        player.openInventory(recipeGUI);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        if (title.startsWith("§6§lCustom Items")) {
            handleItemsGUIClick(event);
            return;
        }

        if (title.startsWith("§d§lComponents")) {
            handleComponentsGUIClick(event);
            return;
        }

        if (title.startsWith("§e§lRecipe: ")) {
            handleRecipeGUIClick(event);
            return;
        }
        if (title.startsWith("§5§lGems")) {
            handleGemsGUIClick(event);
            return;
        }
        if (title.startsWith("§e§lGem Recipe: ")) {
            handleGemRecipeGUIClick(event);
            return;
        }
    }

    private void handleItemsGUIClick(InventoryClickEvent event) {
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        int slot = event.getSlot();
        ClickType clickType = event.getClick();

        // Previous page (slot 45)
        if (slot == 45 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerItemPage.getOrDefault(player.getUniqueId(), 0);
            showItemsPage(player, currentPage - 1);
            return;
        }

        // Filter button (slot 46)
        if (slot == 46) {
            ItemFilter current = playerFilter.getOrDefault(player.getUniqueId(), ItemFilter.ALL);
            ItemFilter[] filters = ItemFilter.values();
            int nextIndex = (current.ordinal() + 1) % filters.length;
            playerFilter.put(player.getUniqueId(), filters[nextIndex]);
            showItemsPage(player, 0);
            return;
        }

        // Sort button (slot 47)
        if (slot == 47) {
            SortType current = playerSortType.getOrDefault(player.getUniqueId(), SortType.ALPHABETICAL);
            SortType[] sorts = SortType.values();
            int nextIndex = (current.ordinal() + 1) % sorts.length;
            playerSortType.put(player.getUniqueId(), sorts[nextIndex]);
            showItemsPage(player, playerItemPage.getOrDefault(player.getUniqueId(), 0));
            return;
        }

        // Info button (slot 48) - do nothing
        if (slot == 48) return;

        // VIEW SWITCHER (slot 49) - Switch to Components
        if (slot == 49 && clickedItem.getType() == Material.CRAFTING_TABLE) {
            showComponentsPage(player, 0);
            return;
        }

        // Close button (slot 50)
        if (slot == 50 && clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }

        // Favorites button (slot 51)
        if (slot == 51 && clickedItem.getType() == Material.NETHER_STAR) {
            playerFilter.put(player.getUniqueId(), ItemFilter.FAVORITES);
            showItemsPage(player, 0);
            return;
        }

        // Next page (slot 53)
        if (slot == 53 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerItemPage.getOrDefault(player.getUniqueId(), 0);
            showItemsPage(player, currentPage + 1);
            return;
        }

        // Handle item clicks (slots 0-35)
        if (slot >= 0 && slot < 36) {
            String itemId = plugin.getItemManager().getCustomItemId(clickedItem);
            if (itemId == null) return;

            boolean isShiftClick = clickType == ClickType.SHIFT_LEFT || clickType == ClickType.SHIFT_RIGHT;
            boolean isRightClick = clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT;
            boolean isLeftClick = clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT;

            if (isShiftClick) {
                Set<String> favorites = playerFavorites.computeIfAbsent(
                        player.getUniqueId(), k -> new HashSet<>());

                if (favorites.contains(itemId)) {
                    favorites.remove(itemId);
                    player.sendMessage("§e§l★ §7Removed from favorites");
                } else {
                    favorites.add(itemId);
                    player.sendMessage("§e§l★ §7Added to favorites");
                }

                showItemsPage(player, playerItemPage.getOrDefault(player.getUniqueId(), 0));
                return;
            }

            if (player.isOp() || player.hasPermission("customitems.give")) {
                if (isLeftClick) {
                    giveItemToPlayer(player, itemId, false);
                } else if (isRightClick) {
                    showRecipe(player, itemId, false);
                }
            } else {
                if (isLeftClick || isRightClick) {
                    showRecipe(player, itemId, false);
                }
            }
        }
    }

    private void handleGemRecipeGUIClick(InventoryClickEvent event) {
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        // Back button (slot 49) - ONLY interactive element
        if (event.getSlot() == 49 && clickedItem.getType() == Material.SPECTRAL_ARROW) {
            showGemsPage(player, playerGemPage.getOrDefault(player.getUniqueId(), 0));
            return;
        }

        // All other clicks do NOTHING - completely locked down
    }

    private void handleComponentsGUIClick(InventoryClickEvent event) {
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        int slot = event.getSlot();
        ClickType clickType = event.getClick();

        // Previous page (slot 45)
        if (slot == 45 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerComponentPage.getOrDefault(player.getUniqueId(), 0);
            showComponentsPage(player, currentPage - 1);
            return;
        }

        // Info button (slot 48) - do nothing
        if (slot == 48) return;

        // VIEW SWITCHER (slot 49) - Switch to Gems or Items
        if (slot == 49 && clickedItem.getType() == Material.EMERALD) {
            if (plugin.getGemManager() != null) {
                showGemsPage(player, 0);
            } else {
                showItemsPage(player, 0);
            }
            return;
        }

        // Close button (slot 50)
        if (slot == 50 && clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }

        // Next page (slot 53)
        if (slot == 53 && clickedItem.getType() == Material.ARROW) {
            int currentPage = playerComponentPage.getOrDefault(player.getUniqueId(), 0);
            showComponentsPage(player, currentPage + 1);
            return;
        }

        // Handle component clicks (slots 0-35)
        if (slot >= 0 && slot < 36) {
            String componentId = plugin.getComponentManager().getComponentId(clickedItem);
            if (componentId == null) return;

            boolean isRightClick = clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT;
            boolean isLeftClick = clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT;

            if (player.isOp() || player.hasPermission("customitems.give")) {
                if (isLeftClick) {
                    giveItemToPlayer(player, componentId, true);
                } else if (isRightClick) {
                    showRecipe(player, componentId, true);
                }
            } else {
                if (isLeftClick || isRightClick) {
                    showRecipe(player, componentId, true);
                }
            }
        }
    }

    private void handleRecipeGUIClick(InventoryClickEvent event) {
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        // Back button (slot 49)
        if (event.getSlot() == 49 && clickedItem.getType() == Material.SPECTRAL_ARROW) {
            String mode = playerGUIMode.getOrDefault(player.getUniqueId(), "items");

            if ("gems".equals(mode)) {
                showGemsPage(player, playerGemPage.getOrDefault(player.getUniqueId(), 0));
            } else if ("components".equals(mode)) {
                showComponentsPage(player, playerComponentPage.getOrDefault(player.getUniqueId(), 0));
            } else {
                showItemsPage(player, playerItemPage.getOrDefault(player.getUniqueId(), 0));
            }
            return;
        }

        // All other slots are protected (no action)
    }

    private void giveItemToPlayer(Player player, String id, boolean isComponent) {
        ItemStack itemToGive;

        if (isComponent) {
            itemToGive = plugin.getComponentManager().getComponent(id);
        } else {
            itemToGive = plugin.getItemManager().getCustomItem(id);
        }

        if (itemToGive == null) {
            player.sendMessage("§c§l✗ §7Could not find that " + (isComponent ? "component" : "item") + "!");
            return;
        }

        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), itemToGive);
            player.sendMessage("§e§l⚠ §7Your inventory is full!");
            player.sendMessage("§7The " + (isComponent ? "component" : "item") + " was dropped.");
        } else {
            player.getInventory().addItem(itemToGive);

            String itemName = itemToGive.getItemMeta() != null && itemToGive.getItemMeta().hasDisplayName()
                    ? itemToGive.getItemMeta().getDisplayName()
                    : "§e" + itemToGive.getType().name();

            player.sendMessage("§a§l✓ §7You received " + itemName + "§7!");
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = event.getView().getTitle();

        if (title.startsWith("§6§lCustom Items") ||
                title.startsWith("§d§lComponents") ||
                title.startsWith("§5§lGems") ||
                title.startsWith("§e§lRecipe: ") ||
                title.startsWith("§e§lGem Recipe: ")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        // Optional: Clear player data after some time to save memory
        // For now, we keep the data for better UX
    }

    /**
     * Public API - Get player's favorites
     */
    public Set<String> getPlayerFavorites(Player player) {
        return new HashSet<>(playerFavorites.getOrDefault(player.getUniqueId(), new HashSet<>()));
    }

    /**
     * Public API - Get recently viewed items
     */
    public List<String> getRecentlyViewed(Player player) {
        return new ArrayList<>(recentlyViewed.getOrDefault(player.getUniqueId(), new LinkedList<>()));
    }
}