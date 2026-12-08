package de.clickism.clickcommon.entity;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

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
     * Creates a new EntityItemCodec with the given keys for storing entity data in item meta.
     *
     * @param bytesKey    The key for storing the serialized entity bytes.
     * @param snapshotKey The key for storing the serialized entity snapshot string (for backward compatibility).
     * @return A new EntityItemCodec instance.
     */
    public static EntityItemCodec withKeys(NamespacedKey bytesKey, @Nullable NamespacedKey snapshotKey) {
        return new EntityItemCodec(new Keys(bytesKey, snapshotKey));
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
            // TODO: What happens if entity not persistent?
            @SuppressWarnings("deprecation")
            var bytes = Bukkit.getUnsafe().serializeEntity(entity);
            if (bytes == null || bytes.length == 0) {
                throw new EntitySerializationException("Serialized byte array was empty or null for entity: " + entity);
            }
            item.editMeta(meta -> {
                // Store the serialized entity data in the item's persistent data container
                meta.getPersistentDataContainer().set(
                    keys.bytes,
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
            var entity = Bukkit.getUnsafe().deserializeEntity(bytes, world, false);
            if (entity == null) {
                throw new EntitySerializationException("Deserialized entity was null for item: " + item);
            }
            // Spawn the entity at the specified location
            if (!entity.spawnAt(location)) {
                throw new EntitySerializationException("Failed to spawn entity at location: " + location);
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
        var meta = item.getItemMeta();
        if (meta == null) return false;
        var container = meta.getPersistentDataContainer();
        // Check if bytes key is present
        if (container.has(keys.bytes, PersistentDataType.BYTE_ARRAY)) {
            return true;
        }
        // For backward compatibility, check for snapshot key if present
        return keys.snapshot != null && container.has(keys.snapshot, PersistentDataType.STRING);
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

        // Read serialized bytes from the item's persistent data container
        var bytes = container.get(keys.bytes, PersistentDataType.BYTE_ARRAY);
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
        // Check if snapshot key is null (for backward compatibility)
        if (keys.snapshot == null) return Optional.empty();

        var meta = item.getItemMeta();
        if (meta == null) return Optional.empty();
        var container = meta.getPersistentDataContainer();

        // Read the snapshot string from the item's persistent data container
        var snapshot = container.get(keys.snapshot, PersistentDataType.STRING);
        if (snapshot == null) return Optional.empty();
        return Optional.of(snapshot);
    }

    /**
     * Keys used for storing entity snapshot data in item meta.
     *
     * @param bytes The key for storing the serialized entity bytes.
     * @param snapshot The key for storing the serialized entity snapshot string (for backward compatibility).
     */
    public record Keys(
        NamespacedKey bytes,
        @Nullable NamespacedKey snapshot
    ) {
    }
}
