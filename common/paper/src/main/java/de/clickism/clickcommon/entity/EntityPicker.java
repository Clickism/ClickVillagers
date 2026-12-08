package de.clickism.clickcommon.entity;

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

    ItemStack pickup(Entity entity) throws EntitySerializationException {
        var item = representer.represent(entity);
        codec.write(entity, item);
        entity.remove(); // Remove the entity after serialization
        return item;
    }

    Entity place(ItemStack item, Location location) throws EntitySerializationException {
        return codec.spawn(item, location);
    }
}
