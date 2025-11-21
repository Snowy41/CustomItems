package com.mcbzh.customitems.abilities;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class NeptunesRodAbility implements Ability {

    private static final Random random = new Random();

    @Override
    public void execute(Player player, Event event) {
        if (!(event instanceof PlayerFishEvent)) return;

        PlayerFishEvent fishEvent = (PlayerFishEvent) event;

        // Only process when catching fish
        if (fishEvent.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        // 25% chance for double fish
        if (random.nextDouble() < 0.25) {
            if (fishEvent.getCaught() instanceof Item) {
                Item caughtItem = (Item) fishEvent.getCaught();
                ItemStack fishStack = caughtItem.getItemStack();

                // Drop duplicate
                player.getWorld().dropItemNaturally(
                        caughtItem.getLocation(),
                        fishStack.clone()
                );

                player.sendMessage("§3§l✦ §eNeptune's Rod doubled your catch!");
            }
        }

        // Fishing is already 50% faster due to Lure V enchantment on the rod
        // Better treasure is handled by Luck of the Sea V enchantment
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
