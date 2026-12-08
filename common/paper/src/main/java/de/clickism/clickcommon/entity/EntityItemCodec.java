package de.clickism.clickcommon.entity;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class EntityItemCodec {
    private final Keys keys;

    public EntityItemCodec(Keys keys) {
        this.keys = keys;
    }

    /**
     * Writes the given entity's snapshot to the provided item.
     *
     * @param entity The entity to serialize.
     * @param item   The item to write the entity snapshot to.
     * @throws EntitySerializationException If the entity cannot be serialized.
     */
    void write(Entity entity, ItemStack item) throws EntitySerializationException {
        var snapshot = entity.createSnapshot();
        if (snapshot == null) {
            throw new EntitySerializationException("Failed to create snapshot for entity: " + entity);
        }
        var string = snapshot.getAsString();
        item.editMeta(meta -> {
            // Store the entity snapshot string in the item's persistent data container
            meta.getPersistentDataContainer().set(
                keys.dataKey,
                PersistentDataType.STRING,
                string
            );
        });
    }

    /**
     * Reads the entity snapshot from the given item and spawns the entity at the specified location.
     *
     * @param item     The item containing the entity snapshot.
     * @param location The location to spawn the entity.
     * @return The spawned entity.
     * @throws EntitySerializationException If the entity cannot be deserialized or spawned.
     */
    Entity spawn(ItemStack item, Location location) throws EntitySerializationException {
        var snapshotString = readEntitySnapshotString(item);
        if (snapshotString.isEmpty()) {
            throw new EntitySerializationException("No entity snapshot found in item: " + item);
        }
        try {
            var snapshot = Bukkit.getEntityFactory().createEntitySnapshot(snapshotString.get());
            return snapshot.createEntity(location);
        } catch (Exception e) {
            throw new EntitySerializationException("Failed to create entity from snapshot: " + snapshotString.get(), e);
        }
    }

    /**
     * Checks if the given item stores a mob snapshot in its persistent data container.
     *
     * @param item The item to check.
     * @return true if the item is a mob item, false otherwise.
     */
    boolean storesMob(ItemStack item) {
        return readEntitySnapshotString(item).isPresent();
    }

    /**
     * Reads the mob snapshot string from the given item.
     *
     * @param item The item to read from.
     * @return An Optional containing the mob snapshot string if present, or an empty Optional if not.
     */
    Optional<String> readEntitySnapshotString(ItemStack item) {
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
