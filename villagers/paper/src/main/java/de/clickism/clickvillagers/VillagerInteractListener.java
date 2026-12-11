package de.clickism.clickvillagers;

import de.clickism.clickvillagers.anchor.VillagerAnchorHandler;
import de.clickism.clickvillagers.claim.VillagerClaimHandler;
import de.clickism.clickvillagers.entity.VillagerPicker;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class VillagerInteractListener implements Listener {
    private final VillagerClaimHandler claimHandler;
    private final VillagerAnchorHandler anchorHandler;

    public VillagerInteractListener(VillagerClaimHandler claimHandler, VillagerAnchorHandler anchorHandler) {
        this.claimHandler = claimHandler;
        this.anchorHandler = anchorHandler;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void on(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var entity = event.getRightClicked();
        if (!VillagerPicker.isSupportedAndEnabledEntity(entity)) return;

        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        // Not sneaking -> Trading
        if (!player.isSneaking()) {
            // Check if player can't trade due to claim restrictions
            if (!claimHandler.canTrade(entity, player)) {
                event.setCancelled(true);
            }
            return;
        }

        // Sneaking -> Claiming/Anchoring
        var material = player.getInventory().getItemInMainHand().getType();
        // Using shears to anchor/unanchor
        if (material == Material.SHEARS) {
            event.setCancelled(true);
            anchorHandler.toggle(entity, player);
            return;
        }

        // Using shovel to claim/unclaim
        if (Tag.ITEMS_SHOVELS.isTagged(material)) {
            event.setCancelled(true);
            claimHandler.handleClaim(entity, player);
            return;
        }

        // Sneaking with no shears/shovel -> Edit if claimed
        if (claimHandler.claimer().isClaimed(entity)) {
            event.setCancelled(true);
            claimHandler.handleEdit(entity, player);
        }

        // Unclaimed villager without shears/shovel falls through to EntityPickupListener
    }
}
