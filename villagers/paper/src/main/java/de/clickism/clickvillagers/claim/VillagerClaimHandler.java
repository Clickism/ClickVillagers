package de.clickism.clickvillagers.claim;

import de.clickism.clickcommon.util.Cooldown;
import de.clickism.clickvillagers.Messages;
import de.clickism.clickvillagers.Permissions;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

/**
 * Handles player-facing claiming, editing, and trading access checks for villagers.
 */
public class VillagerClaimHandler {
    private final VillagerClaimer claimer;
    private final Cooldown cooldown;

    public VillagerClaimHandler(VillagerClaimer claimer, Cooldown cooldown) {
        this.claimer = claimer;
        this.cooldown = cooldown;
    }

    /**
     * Plays the menu open sound for the given player at the villager's location.
     *
     * @param player   the player to play the sound for
     * @param villager the villager entity
     */
    public static void playOpenSound(Player player, Entity villager) {
        player.playSound(villager, Sound.BLOCK_CHEST_OPEN, 1, .8f);
    }

    /**
     * Returns the underlying {@link VillagerClaimer}.
     *
     * @return the claimer instance
     */
    public VillagerClaimer claimer() {
        return claimer;
    }

    /**
     * Checks whether the given player can manage (edit, anchor, pick up) the entity.
     *
     * @param entity the villager entity
     * @param player the player attempting the action
     * @return true if unclaimed, owned by the player, or the player can bypass claims
     */
    public boolean canAccess(Entity entity, Player player) {
        return !claimer.isClaimed(entity)
               || claimer.isOwner(entity, player)
               || Permissions.BYPASS_CLAIMS.has(player);
    }

    /**
     * Checks whether the given player can manage the entity, sending an ownership
     * message if access is denied.
     *
     * @param entity the villager entity
     * @param player the player attempting the action
     * @return true if access is allowed, false otherwise
     */
    public boolean checkAccessAndNotify(Entity entity, Player player) {
        if (canAccess(entity, player)) return true;
        Messages.BELONGS_TO.send(player, claimer.ownerNameOf(entity));
        return false;
    }

    /**
     * Checks whether the given player can trade with the entity, notifying them if denied.
     *
     * @param entity the villager entity
     * @param player the player attempting to trade
     * @return true if trading is allowed, false otherwise
     */
    public boolean canTrade(Entity entity, Player player) {
        if (!claimer.isClaimed(entity)) return true;
        if (claimer.isTradingOpen(entity)) return true;
        if (Permissions.BYPASS_CLAIMS.has(player)) return true;
        if (claimer.isOwner(entity, player)) return true;
        // TODO: Check PartnerManager
        Messages.BELONGS_TO.send(player, claimer.ownerNameOf(entity));
        return false;
    }

    /**
     * Handles a claim interaction with a villager (or redirects to edit if already claimed).
     *
     * @param entity the villager entity
     * @param player the interacting player
     */
    public void handleClaim(Entity entity, Player player) {
        if (claimer.isClaimed(entity)) {
            handleEdit(entity, player);
            return;
        }
        if (Permissions.CLAIM.lacksAndNotify(player)) return;
        if (cooldown.has(player) && Permissions.BYPASS_COOLDOWNS.lacks(player)) {
            Messages.CLAIM_COOLDOWN.sendActionbar(player, cooldown.remainingSeconds(player));
            return;
        }
        // TODO: Open VillagerClaimMenu and call playOpenSound(player, entity)
    }

    /**
     * Handles an edit interaction with a claimed villager.
     *
     * @param entity the villager entity
     * @param player the interacting player
     */
    public void handleEdit(Entity entity, Player player) {
        if (!checkAccessAndNotify(entity, player)) return;
        // TODO: Open VillagerEditMenu and call playOpenSound(player, entity)
    }
}
