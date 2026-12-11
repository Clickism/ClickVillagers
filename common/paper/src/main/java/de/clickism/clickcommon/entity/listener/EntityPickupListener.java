package de.clickism.clickcommon.entity.listener;

import de.clickism.clickcommon.entity.EntityPickupHandler;
import de.clickism.clickcommon.entity.PickCause;
import de.clickism.clickcommon.util.Util;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class EntityPickupListener implements Listener {
    private final EntityPickupHandler handler;

    public EntityPickupListener(EntityPickupHandler handler) {
        this.handler = handler;
    }

    @EventHandler(ignoreCancelled = true)
    public void on(PlayerInteractEntityEvent event) {
        // Only handle main hand interactions
        if (event.getHand() != EquipmentSlot.HAND) return;
        var player = event.getPlayer();
        // Check that player isn't in spectator or sneaking
        if (player.getGameMode() == GameMode.SPECTATOR || !player.isSneaking()) return;

        var entity = event.getRightClicked();
        if (!handler.isPickable(entity)) return;

        event.setCancelled(true); // Cancel event to stop interaction
        handler.pickup(entity, player, PickCause.INTERACT)
            .ifSuccess(item -> Util.giveOrDrop(player, item));
    }
}
