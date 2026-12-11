package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityItemCodec;
import de.clickism.clickcommon.entity.EntityPicker;
import de.clickism.clickvillagers.anchor.VillagerAnchorer;
import de.clickism.clickvillagers.claim.VillagerClaimer;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.Plugin;

import static de.clickism.clickvillagers.ClickVillagersConfig.ALLOW_WANDERING_TRADERS;
import static de.clickism.clickvillagers.ClickVillagersConfig.ALLOW_ZOMBIE_VILLAGERS;

public class VillagerPicker extends EntityPicker {
    /**
     * Creates a new VillagerPicker.
     */
    public VillagerPicker(Plugin plugin, VillagerClaimer claimer, VillagerAnchorer anchorer) {
        super(
            EntityItemCodec.withKeys(
                // Use new key for storing entity bytes to avoid conflicts with the other key
                new NamespacedKey(plugin, "bytes"),
                // Matches the PickupManager#NBT_KEY from old versions for backup compatibility
                new NamespacedKey(plugin, "nbt")
            ),
            new VillagerItemRepresenter(claimer, anchorer)
        );
    }

    /**
     * Checks if the given entity is a supported villager type
     * (villager, zombie villager, or wandering trader).
     *
     * @param entity The entity to check.
     * @return true if the entity is a supported villager type, false otherwise.
     */
    public static boolean isSupportedEntity(Entity entity) {
        var type = entity.getType();
        return type == EntityType.VILLAGER ||
               type == EntityType.ZOMBIE_VILLAGER ||
               type == EntityType.WANDERING_TRADER;
    }

    /**
     * Checks if the given entity is a supported villager type and enabled in config.
     *
     * @param entity The entity to check.
     * @return true if the entity is supported and enabled, false otherwise.
     */
    public static boolean isSupportedAndEnabledEntity(Entity entity) {
        var type = entity.getType();
        if (type == EntityType.ZOMBIE_VILLAGER && !ALLOW_ZOMBIE_VILLAGERS.get()) {
            return false;
        }
        if (type == EntityType.WANDERING_TRADER && !ALLOW_WANDERING_TRADERS.get()) {
            return false;
        }
        return isSupportedEntity(entity);
    }
}
