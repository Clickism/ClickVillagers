package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityPicker;
import de.clickism.clickcommon.entity.EntityPickupHandler;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.inventory.ItemStack;

public class VillagerPickupHandler extends EntityPickupHandler {
    protected VillagerPickupHandler(EntityPicker picker) {
        super(picker);
    }

    @Override
    public boolean isPickable(Entity entity) {
        return isSupportedEntity(entity);
    }

    @Override
    protected boolean canPickup(PickupRequest request) {
        return super.canPickup(request);
    }

    @Override
    protected boolean canPlace(PlaceRequest request) {
        return super.canPlace(request);
    }

    @Override
    protected void onPickup(PickupRequest request, ItemStack item) {
        super.onPickup(request, item);
    }

    @Override
    protected void onPlace(PlaceRequest request) {
        super.onPlace(request);
    }

    @Override
    protected void onPickupFailure(PickupRequest request, Throwable error) {
        super.onPickupFailure(request, error);
    }

    @Override
    protected void onPlaceFailure(PlaceRequest request, Throwable error) {
        super.onPlaceFailure(request, error);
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
