package de.clickism.clickvillagers.anchor;

import de.clickism.clickvillagers.Messages;
import de.clickism.clickvillagers.Permissions;
import de.clickism.clickvillagers.claim.VillagerClaimHandler;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class VillagerAnchorHandler {
    private final VillagerAnchorer anchorer;
    private final VillagerClaimHandler claimHandler;

    public VillagerAnchorHandler(VillagerAnchorer anchorer, VillagerClaimHandler claimHandler) {
        this.anchorer = anchorer;
        this.claimHandler = claimHandler;
    }

    /**
     * Plays the sound and particle effects for anchoring an entity.
     *
     * @param entity the anchored entity
     */
    public static void playAnchorEffect(Entity entity) {
        var location = entity.getLocation();
        var world = entity.getWorld();
        world.playSound(location, Sound.BLOCK_CHAIN_PLACE, 1, .5f);
        world.spawnParticle(Particle.WAX_ON, location, 10, .2, 0, .2, 2);
        var blockBelow = location.getBlock().getRelative(BlockFace.DOWN);
        world.spawnParticle(Particle.BLOCK, location, 30, blockBelow.getBlockData());
    }

    /**
     * Plays the sound and particle effects for removing an entity's anchor.
     *
     * @param entity the unanchored entity
     */
    public static void playUnanchorEffect(Entity entity) {
        var location = entity.getLocation();
        var world = entity.getWorld();
        world.playSound(location, Sound.BLOCK_CHAIN_PLACE, 1, 1f);
        world.spawnParticle(Particle.WAX_OFF, location, 10, .2, 0, .2, 2);
    }

    /**
     * Returns the underlying {@link VillagerAnchorer}.
     *
     * @return the anchorer instance
     */
    public VillagerAnchorer anchorer() {
        return anchorer;
    }

    /**
     * Toggles the anchor state of the given entity on behalf of the player.
     *
     * @param entity the entity to anchor or unanchor
     * @param player the player toggling the anchor
     * @return true if the anchor state was toggled, false if denied
     */
    public boolean toggle(Entity entity, Player player) {
        if (!canAnchor(entity, player)) return false;

        if (anchorer.isAnchored(entity)) {
            anchorer.unanchor(entity);
            onUnanchor(entity, player);
        } else {
            anchorer.anchor(entity);
            onAnchor(entity, player);
        }
        return true;
    }

    /**
     * Checks whether the given player is allowed to anchor or unanchor the entity.
     *
     * @param entity the entity to check
     * @param player the player attempting the action
     * @return true if allowed, false otherwise
     */
    protected boolean canAnchor(Entity entity, Player player) {
        if (Permissions.ANCHOR.lacksAndNotify(player)) return false;
        return claimHandler.checkAccessAndNotify(entity, player);
    }

    /**
     * Called after an entity is anchored by a player.
     *
     * @param entity the anchored entity
     * @param player the player who anchored it
     */
    protected void onAnchor(Entity entity, Player player) {
        Messages.ANCHOR_ADD.sendActionbarSilent(player);
        playAnchorEffect(entity);
    }

    /**
     * Called after an entity's anchor is removed by a player.
     *
     * @param entity the unanchored entity
     * @param player the player who unanchored it
     */
    protected void onUnanchor(Entity entity, Player player) {
        Messages.ANCHOR_REMOVE.sendActionbarSilent(player);
        playUnanchorEffect(entity);
    }
}
