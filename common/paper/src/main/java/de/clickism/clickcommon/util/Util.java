package de.clickism.clickcommon.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class Util {
    private Util() {
        // Utility class
    }

    /**
     * Gives the specified item to the player, or drops it at their location if their inventory is full.
     *
     * @param player the player to give the item to
     * @param item   the item to give or drop
     */
    public static void giveOrDrop(Player player, ItemStack item) {
        var inv = player.getInventory();
        if (inv.getItemInMainHand().isEmpty()) {
            inv.setItemInMainHand(item);
            return;
        }
        inv.addItem(item).values().forEach(leftover ->
            player.getWorld().dropItem(player.getLocation(), leftover)
        );
    }
}
