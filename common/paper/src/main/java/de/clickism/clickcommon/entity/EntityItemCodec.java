package de.clickism.clickcommon.entity;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;

/**
 * A codec for serializing and deserializing entities to and from item stacks.
 * <p>
 * Uses {@link Bukkit#getUnsafe()} to serialize and deserialize entities.
 * <p>
 * Supports backward compatibility with older versions that used {@link org.bukkit.entity.EntitySnapshot} for serialization.
 */
@SuppressWarnings("UnstableApiUsage")
public class EntityItemCodec {
    private final Keys keys;

    public EntityItemCodec(Keys keys) {
        this.keys = keys;
    }

    /**
     * Writes the given entity's data to the provided item.
     *
     * @param entity The entity to serialize.
     * @param item   The item to write the entity data to.
     * @throws EntitySerializationException If the entity cannot be serialized.
     */
    public void write(Entity entity, ItemStack item) throws EntitySerializationException {
        try {
            @SuppressWarnings("deprecation")
            var bytes = Bukkit.getUnsafe().serializeEntity(entity);
            if (bytes == null || bytes.length == 0) {
                throw new EntitySerializationException("Serialized byte array was empty or null for entity: " + entity);
            }
            item.editMeta(meta -> {
                // Store the serialized entity data in the item's persistent data container
                meta.getPersistentDataContainer().set(
                    keys.dataKey,
                    PersistentDataType.BYTE_ARRAY,
                    bytes
                );
            });
        } catch (Exception e) {
            throw new EntitySerializationException("Failed to serialize entity: " + entity, e);
        }
    }

    /**
     * Reads the entity data from the provided item and spawns the entity at the specified location.
     *
     * @param item     The item containing the entity snapshot.
     * @param location The location to spawn the entity.
     * @return The spawned entity.
     * @throws EntitySerializationException If the entity cannot be deserialized or spawned.
     */
    public Entity spawn(ItemStack item, Location location) throws EntitySerializationException {
        // Check for backward compatibilty (older versions used EntitySnapshot)
        var snapshotString = readSnapshot(item);
        if (snapshotString.isPresent()) {
            return spawnFromSnapshot(snapshotString.get(), location);
        }
        // Read from bytes
        var bytes = readBytes(item)
            .orElseThrow(() -> new EntitySerializationException("No stored entity bytes found in item: " + item));
        try {
            var world = location.getWorld();
            if (world == null) {
                throw new EntitySerializationException("Location world is null for location: " + location);
            }
            // TODO: See if preserveUUID makes sense?
            @SuppressWarnings("deprecation")
            var entity = Bukkit.getUnsafe().deserializeEntity(bytes, world, true);
            if (entity == null) {
                throw new EntitySerializationException("Deserialized entity was null for item: " + item);
            }
            return entity;
        } catch (Exception e) {
            throw new EntitySerializationException("Failed to deserialize entity from item: " + item, e);
        }
    }

    /**
     * Spawns an entity from a snapshot string at the specified location.
     *
     * @param snapshotString The snapshot string representing the entity.
     * @param location       The location to spawn the entity.
     * @return The spawned entity.
     * @throws EntitySerializationException If the entity cannot be created from the snapshot.
     */
    protected Entity spawnFromSnapshot(String snapshotString, Location location) throws EntitySerializationException {
        try {
            var snapshot = Bukkit.getEntityFactory().createEntitySnapshot(snapshotString);
            return snapshot.createEntity(location);
        } catch (Exception e) {
            throw new EntitySerializationException("Failed to create entity from snapshot: " + snapshotString, e);
        }
    }

    /**
     * Checks if the given item stores an entity in its data.
     *
     * @param item The item to check.
     * @return true if the item is an entity item, false otherwise.
     */
    public boolean storesEntity(ItemStack item) {
        return readBytes(item).isPresent()
               // For backward compatibility
               || readSnapshot(item).isPresent();
    }

    /**
     * Reads the mob snapshot bytes from the given item.
     *
     * @param item The item to read from.
     * @return An Optional containing the mob snapshot bytes if present, or an empty Optional if not.
     */
    protected Optional<byte[]> readBytes(ItemStack item) {
        var meta = item.getItemMeta();
        if (meta == null) return Optional.empty();
        var container = meta.getPersistentDataContainer();
        var bytes = container.get(keys.dataKey, PersistentDataType.BYTE_ARRAY);
        if (bytes == null) return Optional.empty();
        return Optional.of(bytes);
    }

    /**
     * Reads the mob snapshot string from the given item.
     *
     * @param item The item to read from.
     * @return An Optional containing the mob snapshot string if present, or an empty Optional if not.
     */
    protected Optional<String> readSnapshot(ItemStack item) {
        var meta = item.getItemMeta();
        if (meta == null) return Optional.empty();
        var container = meta.getPersistentDataContainer();
        var string = container.get(keys.dataKey, PersistentDataType.STRING);
        if (string == null) return Optional.empty();
        return Optional.of(string);
    }

    /**
     * Keys used for storing entity snapshot data in item meta.
     */
    public record Keys(
        NamespacedKey dataKey
    ) {
    }
}
