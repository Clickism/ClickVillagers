package de.clickism.clickcommon.util;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Manages per-player cooldowns for actions.
 */
public class Cooldown {
    private final Supplier<Long> cooldownMillisSupplier;
    private final Map<UUID, Long> lastUseMap = new ConcurrentHashMap<>();

    /**
     * Creates a new CooldownManager with the given cooldown duration supplier in milliseconds.
     *
     * @param cooldownMillisSupplier supplies the cooldown duration in milliseconds
     */
    public Cooldown(Supplier<Long> cooldownMillisSupplier) {
        this.cooldownMillisSupplier = cooldownMillisSupplier;
    }

    /**
     * Creates a new CooldownManager with the given cooldown duration supplier in seconds.
     *
     * @param cooldownSecondsSupplier supplies the cooldown duration in seconds
     * @return a new CooldownManager instance
     */
    public static Cooldown ofSeconds(Supplier<Integer> cooldownSecondsSupplier) {
        return new Cooldown(() -> cooldownSecondsSupplier.get() * 1000L);
    }

    /**
     * Checks whether the given player is currently on cooldown.
     *
     * @param player the player to check
     * @return true if the player has an active cooldown, false otherwise
     */
    public boolean has(Player player) {
        return remainingMillis(player) > 0;
    }

    /**
     * Returns the remaining cooldown time for the given player in whole seconds (rounded up).
     *
     * @param player the player to check
     * @return remaining cooldown in seconds, or 0 if not on cooldown
     */
    public long remainingSeconds(Player player) {
        var millis = remainingMillis(player);
        if (millis <= 0) return 0;
        return (long) Math.ceil((double) millis / 1000);
    }

    /**
     * Returns the remaining cooldown time for the given player in milliseconds.
     *
     * @param player the player to check
     * @return remaining cooldown in milliseconds, or 0 if not on cooldown
     */
    public long remainingMillis(Player player) {
        var cooldownMillis = cooldownMillisSupplier.get();
        if (cooldownMillis <= 0) return 0;
        var lastUse = lastUseMap.get(player.getUniqueId());
        if (lastUse == null) return 0;
        var remaining = cooldownMillis - (System.currentTimeMillis() - lastUse);
        return Math.max(0, remaining);
    }

    /**
     * Starts or resets the cooldown for the given player.
     *
     * @param player the player to apply the cooldown to
     */
    public void give(Player player) {
        lastUseMap.put(player.getUniqueId(), System.currentTimeMillis());
    }

    /**
     * Clears any active cooldown for the given player.
     *
     * @param player the player whose cooldown should be cleared
     */
    public void clear(Player player) {
        lastUseMap.remove(player.getUniqueId());
    }

}
