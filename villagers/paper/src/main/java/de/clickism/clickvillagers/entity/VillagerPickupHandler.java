package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityPicker;
import de.clickism.clickcommon.entity.EntityPickupHandler;
import de.clickism.clickvillagers.ClickVillagers;
import de.clickism.clickvillagers.Messages;
import de.clickism.clickvillagers.Permissions;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

import static de.clickism.clickvillagers.ClickVillagersConfig.*;

public class VillagerPickupHandler extends EntityPickupHandler {
    public VillagerPickupHandler(EntityPicker picker) {
        super(picker);
    }

    @Override
    public boolean isPickable(Entity entity) {
        if (entity instanceof ZombieVillager && !ALLOW_ZOMBIE_VILLAGERS.get()) {
            return false;
        }
        if (entity instanceof WanderingTrader && !ALLOW_WANDERING_TRADERS.get()) {
            return false;
        }
        return isSupportedEntity(entity);
    }

    @Override
    protected boolean canPickup(PickupRequest request) {
        var entity = request.entity();
        if (!isPickable(entity)) return false;

        // Fix discount bug @Sylvye
        if (entity instanceof AbstractVillager villager && villager.isTrading()) {
            var trader = villager.getTrader();
            if (trader != null) {
                trader.closeInventory();
            }
            return false;
        }

        var player = request.player();
        if (player != null) {
            // TODO: Use ClaimManager to check if the villager is claimed
            boolean placeholder = false; // Placeholder for actual claim check
            boolean bypassPermission = placeholder && CLAIMED_VILLAGERS_BYPASS_PERMISSIONS.get();
            if (!bypassPermission && Permissions.PICKUP.lacksAndNotify(player)) {
                return false;
            }
            // TODO: Check cooldown
        }
        return super.canPickup(request);
    }

    @Override
    protected boolean canPlace(PlaceRequest request) {
        var player = request.player();
        if (player != null && Permissions.PLACE.lacksAndNotify(player)) {
            return false;
        }
        return super.canPlace(request);
    }

    @Override
    protected void onPickup(PickupRequest request, ItemStack item) {
        var player = request.player();
        if (player == null) {
            return;
        }
        super.onPickup(request, item);
        Messages.PICK_UP_VILLAGER.sendActionbarSilent(player);
        // TODO: Give cooldown
    }

    @Override
    protected void onPickupFailure(PickupRequest request, Throwable error) {
        var player = request.player();
        if (player != null) {
            Messages.WRITE_ERROR.send(player, error.getMessage());
        }
        ClickVillagers.LOGGER.severe("Failed to write villager data: " + error.getMessage());
    }

    @Override
    protected void onPlaceFailure(PlaceRequest request, Throwable error) {
        var player = request.player();
        if (player != null) {
            Messages.READ_ERROR.send(player, error.getMessage());
        }
        ClickVillagers.LOGGER.severe("Failed to read villager data: " + error.getMessage());
    }

    /**
     * Checks if the given entity is a supported villager type
     * (villager, zombie villager, or wandering trader).
     *
     * @param entity The entity to check.
     * @return true if the entity is a supported villager type, false otherwise.
     */
    public static boolean isSupportedEntity(Entity entity) {
        return entity instanceof Villager ||
               entity instanceof ZombieVillager ||
               entity instanceof WanderingTrader;
    }
}
