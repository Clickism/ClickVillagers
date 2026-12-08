package de.clickism.clickcommon.entity;

import de.clickism.clickcommon.util.Result;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public class EntityPicker {
    private final EntityItemCodec codec;
    private final EntityItemRepresenter representer;

    public EntityPicker(EntityItemCodec codec, EntityItemRepresenter representer) {
        this.codec = codec;
        this.representer = representer;
    }

    /**
     * Picks up the given entity, serializes it into an ItemStack, and removes the entity from the world.
     *
     * @param entity The entity to pick up.
     * @return An ItemStack representing the serialized entity.
     */
    public Result<ItemStack> pickup(Entity entity) {
        var item = representer.represent(entity);
        try {
            codec.write(entity, item);
            entity.remove(); // Remove the entity after serialization
            return Result.success(item);
        } catch (EntitySerializationException e) {
            return Result.failure("Failed to pick up entity: " + entity, e);
        }
    }

    /**
     * Places an entity from the given ItemStack at the specified location.
     *
     * @param item     The ItemStack containing the serialized entity.
     * @param location The location to place the entity.
     * @return A Result containing the spawned entity if successful, or an error message if failed.
     */
    public Result<Entity> place(ItemStack item, Location location) {
        try {
            var entity = codec.spawn(item, location);
            return Result.success(entity);
        } catch (EntitySerializationException e) {
            return Result.failure("Failed to place entity from item: " + item, e);
        }
    }

    /**
     * Checks if the given item stores an entity.
     *
     * @param item The item to check.
     * @return true if the item stores an entity, false otherwise.
     */
    public boolean storesEntity(ItemStack item) {
        return codec.storesEntity(item);
    }
}
