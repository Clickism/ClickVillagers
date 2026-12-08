package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityItemCodec;
import de.clickism.clickcommon.entity.EntityPicker;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public class VillagerPicker extends EntityPicker {
    /**
     * Creates a new VillagerPicker.
     */
    public VillagerPicker(Plugin plugin) {
        super(
            EntityItemCodec.withKeys(
                // Use new key for storing entity bytes to avoid conflicts with the other key
                new NamespacedKey(plugin, "bytes"),
                // Matches the PickupManager#NBT_KEY from old versions for backup compatibility
                new NamespacedKey(plugin, "nbt")
            ),
            new VillagerItemRepresenter()
        );
    }
}
