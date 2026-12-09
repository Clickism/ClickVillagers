package de.clickism.clickcommon.entity;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;

public class EntityStore {
    private final Entity entity;

    private EntityStore(Entity entity) {
        this.entity = entity;
    }

    public static EntityStore of(Entity entity) {
        return new EntityStore(entity);
    }

    public <T, Z> void set(
        NamespacedKey key,
        PersistentDataType<T, Z> type,
        Z value
    ) {
        entity.getPersistentDataContainer().set(key, type, value);
    }

    public <T, Z> Z get(
        NamespacedKey key,
        PersistentDataType<T, Z> type
    ) {
        return entity.getPersistentDataContainer().get(key, type);
    }

    public <T, Z> boolean has(
        NamespacedKey key,
        PersistentDataType<T, Z> type
    ) {
        return entity.getPersistentDataContainer().has(key, type);
    }

    public <T, Z> Z getOrDefault(
        NamespacedKey key,
        PersistentDataType<T, Z> type,
        Z defaultValue
    ) {
        return entity.getPersistentDataContainer().getOrDefault(key, type, defaultValue);
    }

    public <T, Z> void remove(
        NamespacedKey key,
        PersistentDataType<T, Z> type
    ) {
        entity.getPersistentDataContainer().remove(key);
    }
}
