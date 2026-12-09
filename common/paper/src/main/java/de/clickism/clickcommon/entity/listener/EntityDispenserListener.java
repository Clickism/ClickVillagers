package de.clickism.clickcommon.entity.listener;

import de.clickism.clickcommon.entity.EntityPickupHandler;
import de.clickism.clickcommon.entity.PickCause;
import io.papermc.paper.event.block.BlockPreDispenseEvent;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.function.Supplier;

public class EntityDispenserListener implements Listener {
    private final EntityPickupHandler handler;
    private final Supplier<Boolean> enabled;

    public EntityDispenserListener(EntityPickupHandler handler, Supplier<Boolean> enabled) {
        this.handler = handler;
        this.enabled = enabled;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPreDispense(BlockPreDispenseEvent event) {
        if (!enabled.get()) return;
        var item = event.getItemStack();
        if (!handler.storesEntity(item)) return;

        var block = event.getBlock();
        if (!(block.getState() instanceof Dispenser dispenser)) return;

        event.setCancelled(true);
        var facing = ((Directional) dispenser.getBlockData()).getFacing();
        var location = block.getRelative(facing).getLocation().add(.5, 0, .5);

        handler.place(item, location, null, PickCause.DISPENSER).ifSuccess(entity -> {
            item.subtract(1);
            dispenser.getSnapshotInventory().setItem(event.getSlot(), item.isEmpty()
                ? null
                : item);
            dispenser.update(true, false);
        });
    }
}
