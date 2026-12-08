package de.clickism.clickcommon.entity;

import de.clickism.clickcommon.util.Result;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Handles the pickup and placement of entities in the game.
 * This class provides methods to pick up entities, serialize them into items, and place them back into the world.
 */
public abstract class EntityPickupHandler {
    protected final EntityPicker picker;

    /**
     * Creates a new pickup handler.
     * @param picker the entity picker to use for picking up and placing entities
     */
    protected EntityPickupHandler(EntityPicker picker) {
        this.picker = picker;
    }

    /**
     * Returns the EntityPicker used by this handler.
     *
     * @return the EntityPicker instance
     */
    public EntityPicker picker() {
        return picker;
    }

    /**
     * Checks if the given item stores an entity.
     *
     * @param item The item to check.
     * @return true if the item stores an entity, false otherwise.
     */
    public boolean storesEntity(ItemStack item) {
        return picker.storesEntity(item);
    }

    /**
     * Picks up the given entity, serializes it into an ItemStack, and removes the entity from the world.
     *
     * @param entity The entity to pick up.
     * @param player The player who initiated the pickup, or null if not applicable.
     * @param cause  The cause of the pickup.
     * @return a result containing the serialized item if successful
     */
    public Result<ItemStack> pickup(Entity entity, @Nullable Player player, PickCause cause) {
        var request = new PickupRequest(entity, player, cause);
        if (!entity.isValid() || !entity.isPersistent()) return Result.failure();
        if (!canPickup(request)) return Result.failure();

        // Pick up the entity and handle the result
        var result = picker.pickup(entity);
        result.ifSuccess(item -> onPickup(request, item));
        result.ifFailure(error -> onPickupFailure(request, error));
        return result;
    }

    /**
     * Places an entity from the given ItemStack at the specified location.
     *
     * @param item     The ItemStack containing the serialized entity.
     * @param location The location to place the entity.
     * @param player   The player who initiated the placement, or null if not applicable.
     * @param cause    The cause of the placement.
     * @return a result containing the spawned entity if successful
     */
    public Result<Entity> place(ItemStack item, Location location, @Nullable Player player, PickCause cause) {
        var request = new PlaceRequest(item, location, player, cause);
        if (!canPlace(request)) return Result.failure();

        // Place the entity and handle the result
        var result = picker.place(item, location);
        result.ifSuccess(entity -> onPlace(request));
        result.ifFailure(error -> onPlaceFailure(request, error));
        return result;
    }

    /**
     * Determines if the given entity can be picked up.
     *
     * @param entity The entity to check.
     * @return true if the entity can be picked up, false otherwise.
     */
    public abstract boolean isPickable(Entity entity);

    /**
     * Determines if the given entity can be placed.
     *
     * @param request The place request.
     * @return true if the entity can be placed, false otherwise.
     */
    protected boolean canPickup(PickupRequest request) {return true;}

    /**
     * Determines if the given entity can be placed.
     *
     * @param request The place request.
     * @return true if the entity can be placed, false otherwise.
     */
    protected boolean canPlace(PlaceRequest request) {return true;}

    /**
     * Called after an entity is picked up and serialized into an item.
     *
     * @param request The pickup request.
     * @param item    The serialized item representing the entity.
     */
    protected void onPickup(PickupRequest request, ItemStack item) {
        playSwoopEffect(request.entity());
    }

    /**
     * Plays a swoop effect at the entity's location.
     *
     * @param entity The entity at whose location the effect will be played.
     */
    public static void playSwoopEffect(Entity entity) {
        var loc = entity.getLocation().add(0, .25, 0);
        entity.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 1);
        entity.getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, .5f);
    }

    /**
     * Called after an entity is placed from an item.
     *
     * @param request The place request.
     */
    protected void onPlace(PlaceRequest request) {}

    /**
     * Called when picking up an entity fails.
     *
     * @param request The pickup request.
     * @param error   The error that occurred during pickup.
     */
    protected void onPickupFailure(PickupRequest request, Throwable error) {}

    /**
     * Called when placing an entity fails.
     *
     * @param request The place request.
     * @param error   The error that occurred during placement.
     */
    protected void onPlaceFailure(PlaceRequest request, Throwable error) {}

    /**
     * Represents a request to pick up an entity.
     *
     * @param entity The entity to pick up.
     * @param player The player who initiated the pickup, or null if not applicable.
     * @param cause  The cause of the pickup.
     */
    protected record PickupRequest(Entity entity, @Nullable Player player, PickCause cause) {
    }

    /**
     * Represents a request to place an entity.
     *
     * @param item     The ItemStack containing the serialized entity.
     * @param location The location to place the entity.
     * @param player   The player who initiated the placement, or null if not applicable.
     * @param cause    The cause of the placement.
     */
    protected record PlaceRequest(ItemStack item, Location location, @Nullable Player player, PickCause cause) {
    }
}