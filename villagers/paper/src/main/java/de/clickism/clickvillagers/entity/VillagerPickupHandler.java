package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityPicker;
import de.clickism.clickcommon.entity.EntityPickupHandler;
import de.clickism.clickcommon.entity.PickCause;
import de.clickism.clickcommon.util.Cooldown;
import de.clickism.clickvillagers.ClickVillagers;
import de.clickism.clickvillagers.Messages;
import de.clickism.clickvillagers.Permissions;
import de.clickism.clickvillagers.claim.VillagerClaimHandler;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import static de.clickism.clickvillagers.ClickVillagersConfig.*;

public class VillagerPickupHandler extends EntityPickupHandler {
    private final VillagerClaimHandler claimHandler;
    private final Cooldown cooldown;

    public VillagerPickupHandler(
        EntityPicker picker,
        VillagerClaimHandler claimHandler,
        Cooldown cooldown
    ) {
        super(picker);
        this.claimHandler = claimHandler;
        this.cooldown = cooldown;
    }

    @Override
    public boolean isPickable(Entity entity) {
        return VillagerPicker.isSupportedAndEnabledEntity(entity);
    }

    @Override
    protected boolean canPickup(PickupRequest request) {
        var entity = request.entity();
        if (!isPickable(entity)) return false;

        // Fix discount bug @Sylvye
        if (entity instanceof AbstractVillager villager && villager.isTrading()) {
            var trader = villager.getTrader();
            if (trader != null) {
                trader.closeInventory();
            }
            return false;
        }

        // TODO: Clean up
        var isClaimed = claimHandler.claimer().isClaimed(entity);
        if (request.cause() == PickCause.HOPPER) {
            if (isClaimed && IGNORE_CLAIMED_VILLAGERS.get()) return false;
            if (entity instanceof Ageable ageable && !ageable.isAdult() && IGNORE_BABY_VILLAGERS.get()) {
                return false;
            }
        }

        var player = request.player();
        if (player != null) {
            if (!claimHandler.checkAccessAndNotify(entity, player)) {
                return false;
            }
            var bypassPermission = isClaimed && CLAIMED_VILLAGERS_BYPASS_PERMISSIONS.get();
            if (!bypassPermission && Permissions.PICKUP.lacksAndNotify(player)) {
                return false;
            }
            if (!isClaimed && cooldown.has(player) && Permissions.BYPASS_COOLDOWNS.lacks(player)) {
                Messages.PICK_UP_COOLDOWN.sendActionbar(player, cooldown.remainingSeconds(player));
                return false;
            }
        }
        return super.canPickup(request);
    }

    @Override
    protected boolean canPlace(PlaceRequest request) {
        var player = request.player();
        if (player != null && Permissions.PLACE.lacksAndNotify(player)) {
            return false;
        }
        return super.canPlace(request);
    }

    @Override
    protected void onPickup(PickupRequest request, ItemStack item) {
        var player = request.player();
        if (player == null) {
            return;
        }
        super.onPickup(request, item);
        Messages.PICK_UP_VILLAGER.sendActionbarSilent(player);
        if (!claimHandler.claimer().isClaimed(request.entity())) {
            cooldown.give(player);
        }
    }

    @Override
    protected void onPickupFailure(PickupRequest request, Throwable error) {
        var player = request.player();
        if (player != null) {
            Messages.WRITE_ERROR.send(player, error.getMessage());
        }
        ClickVillagers.LOGGER.severe("Failed to write villager data: " + error.getMessage());
    }

    @Override
    protected void onPlaceFailure(PlaceRequest request, Throwable error) {
        var player = request.player();
        if (player != null) {
            Messages.READ_ERROR.send(player, error.getMessage());
        }
        ClickVillagers.LOGGER.severe("Failed to read villager data: " + error.getMessage());
    }
}
