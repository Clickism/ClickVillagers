package de.clickism.clickcommon.entity;

import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * Represents a way to convert an entity into an ItemStack representation.
 */
public interface EntityItemRepresenter {
    /**
     * Represents the given entity as an ItemStack.
     *
     * @param entity the entity to represent
     * @return an ItemStack representing the entity
     */
    ItemStack represent(Entity entity);

    /**
     * Sets the player head texture for the given item.
     *
     * @param item     the item to set the texture for
     * @param textures the base64-encoded texture string
     */
    default void setPlayerHeadTexture(ItemStack item, String textures) {
        item.editMeta(meta -> {
            var uuid = UUID.randomUUID();
            var profile = Bukkit.createProfile(uuid, uuid.toString().substring(0, 16));
            var property = new ProfileProperty("textures", textures);
            profile.setProperty(property);
        });
    }
}
