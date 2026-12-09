package de.clickism.clickcommon;

import de.clickism.modrinthupdatechecker.ModrinthVersion;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class UpdateNotifier implements Listener {
    private final Set<UUID> notifiedPlayers = new HashSet<>();
    private @Nullable ModrinthVersion version;

    public UpdateNotifier(@Nullable ModrinthVersion version) {
        this.version = version;
    }

    /**
     * Sets the newer version of the mod.
     *
     * @param version The newer version to set, or null if there is no newer version.
     */
    public void version(@Nullable ModrinthVersion version) {
        this.version = version;
    }

    @EventHandler(ignoreCancelled = true)
    public void on(PlayerJoinEvent event) {
        var player = event.getPlayer();
        if (!player.isOp()) return;

        // Check if the player has already been notified
        if (notifiedPlayers.contains(player.getUniqueId())) return;
        notifiedPlayers.add(player.getUniqueId());

        // Notify the player about the update
        sendMessage(player);
    }

    /**
     * Sends a message to the player about the newer version of the mod.
     *
     * @param player The player to notify.
     */
    protected void sendMessage(Player player) {
        if (version == null) return;
        var newerVersion = version.strippedVersionNumber();
        var changelog = version.changelog();

        // TODO: Translate
        var message = String.format(
            "ClickVillagers: A new version is available: %s\n\nChangelog: %s",
            newerVersion, changelog
        );
        MessageType.WARN.send(player, message);
    }
}
