package de.clickism.clickcommon.entity;

import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public class EntityPicker {
    private final EntityItemCodec codec;
    private final EntityItemRepresenter representer;

    public EntityPicker(EntityItemCodec codec, EntityItemRepresenter representer) {
        this.codec = codec;
        this.representer = representer;
    }

    ItemStack pickUp(Entity entity) throws EntitySerializationException {
        var item = representer.represent(entity);
        codec.write(entity, item);
        return item;
    }

    Entity putDown(ItemStack item) throws EntitySerializationException {
        return codec.spawn(item, null);
    }
}
