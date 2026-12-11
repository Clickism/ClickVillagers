package de.clickism.clickcommon.entity.listener;

import de.clickism.clickcommon.entity.EntityPickupHandler;
import de.clickism.clickcommon.entity.PickCause;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Boat;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Nullable;

public class EntityPlaceListener implements Listener {
    private final EntityPickupHandler handler;

    public EntityPlaceListener(EntityPickupHandler handler) {
        this.handler = handler;
    }

    /**
     * Plays a sound and particle effect at the given block's location to indicate that an entity has been placed.
     *
     * @param block The block where the entity was placed.
     */
    public static void playPlaceEffect(Block block) {
        var location = block.getLocation().add(.5, 0, .5);
        var world = block.getWorld();
        world.playSound(location, Sound.ENTITY_PLAYER_ATTACK_WEAK, 1, .5f);
        world.spawnParticle(Particle.BLOCK, location, 30, block.getRelative(BlockFace.DOWN).getBlockData());
    }

    /**
     * Plays a sound and particle effect at the given vehicle's location to indicate that an entity has been placed in it.
     *
     * @param vehicle The vehicle where the entity was placed.
     */
    public static void playVehiclePlaceEffect(Entity vehicle) {
        var world = vehicle.getWorld();
        var sound = (vehicle instanceof Minecart)
            ? Sound.BLOCK_METAL_BREAK
            : Sound.BLOCK_WOOD_BREAK;
        world.playSound(vehicle, sound, 1, .5f);
        var blockData = (vehicle instanceof Minecart)
            ? Material.STONE.createBlockData()
            : Material.OAK_PLANKS.createBlockData();
        // TODO: Test
        var location = vehicle.getLocation().add(0, .25, 0);
        world.spawnParticle(Particle.BLOCK, location, 30, blockData);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlaceOnBlock(BlockPlaceEvent event) {
        // Handle block place
        var player = event.getPlayer();
        // Check that player isn't in spectator
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        var inventory = player.getInventory();
        var slot = findHeldEntitySlot(inventory);
        if (slot == null) return;

        event.setCancelled(true); // Cancel event to stop block placement

        var item = inventory.getItem(slot);
        var block = event.getBlockPlaced();
        var location = block.getLocation().add(.5, 0, .5);
        // Set the yaw of the entity to match the player's yaw, normalized to [-180, 180] degrees
        location.setYaw((player.getLocation().getYaw() + 360) % 360 - 180);

        handler.place(item, location, player, PickCause.BLOCK)
            .ifSuccess(entity -> {
                item.subtract(1); // Decrease the item count in the player's inventory
                inventory.setItem(slot, item);
                playPlaceEffect(block);
            });
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlaceInVehicle(PlayerInteractEntityEvent event) {
        // Handle place entity in vehicles (minecarts, boats)
        if (event.getHand() != EquipmentSlot.HAND) return;
        var vehicle = event.getRightClicked();
        if (!isSupportedVehicle(vehicle)) return;

        var player = event.getPlayer();
        // Check that player isn't in spectator
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        // Player must be sneaking to place an entity in a vehicle
        if (!player.isSneaking()) return;

        var inventory = player.getInventory();
        var item = inventory.getItemInMainHand();
        if (!handler.storesEntity(item)) return;

        event.setCancelled(true);
        if (!vehicleHasSpace(vehicle)) return;

        handler.place(item, vehicle.getLocation(), player, PickCause.VEHICLE)
            .ifSuccess(entity -> {
                item.subtract(1);
                inventory.setItemInMainHand(item);
                vehicle.addPassenger(entity);
                playVehiclePlaceEffect(vehicle);
            });
    }

    /**
     * Finds the equipment slot in the player's inventory that holds an item storing an entity.
     *
     * @param inventory The player's inventory.
     * @return The equipment slot containing the item, or null if none found.
     */
    private @Nullable EquipmentSlot findHeldEntitySlot(PlayerInventory inventory) {
        if (handler.storesEntity(inventory.getItemInMainHand())) return EquipmentSlot.HAND;
        if (handler.storesEntity(inventory.getItemInOffHand())) return EquipmentSlot.OFF_HAND;
        return null;
    }

    /**
     * Checks if the given entity is a supported vehicle.
     *
     * @param entity The entity to check.
     * @return true if the entity is a supported vehicle, false otherwise.
     */
    private boolean isSupportedVehicle(Entity entity) {
        return entity instanceof Minecart || entity instanceof Boat;
    }

    /**
     * Checks if the given vehicle has space for a passenger.
     *
     * @param vehicle The vehicle to check.
     * @return true if the vehicle has space for a passenger, false otherwise.
     */
    private boolean vehicleHasSpace(Entity vehicle) {
        var passengers = vehicle.getPassengers();
        if (vehicle instanceof RideableMinecart || vehicle instanceof ChestBoat) return passengers.isEmpty();
        if (vehicle instanceof Boat) return passengers.size() < 2;
        return false;
    }
}
