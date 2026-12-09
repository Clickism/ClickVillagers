package de.clickism.clickvillagers.anchor;

import de.clickism.clickvillagers.entity.VillagerPicker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTransformEvent;

public class VillagerTransformListener implements Listener {
    private final VillagerAnchorer anchorer;

    public VillagerTransformListener(VillagerAnchorer anchorer) {
        this.anchorer = anchorer;
    }

    @EventHandler(ignoreCancelled = true)
    private void on(EntityTransformEvent event) {
        var entity = event.getEntity();
        if (!VillagerPicker.isSupportedEntity(entity)) return;

        var transformed = event.getTransformedEntity();
        if (!VillagerPicker.isSupportedEntity(transformed)) return;

        if (anchorer.isAnchored(entity)) {
            anchorer.anchor(transformed);
        }
    }
}
