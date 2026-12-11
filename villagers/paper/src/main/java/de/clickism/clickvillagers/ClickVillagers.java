package de.clickism.clickvillagers;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.clickism.clickcommon.UpdateNotifier;
import de.clickism.clickcommon.entity.listener.EntityDispenserListener;
import de.clickism.clickcommon.entity.listener.EntityPickupListener;
import de.clickism.clickcommon.entity.listener.EntityPlaceListener;
import de.clickism.clickcommon.util.Cooldown;
import de.clickism.clickvillagers.anchor.VillagerAnchorHandler;
import de.clickism.clickvillagers.anchor.VillagerAnchorer;
import de.clickism.clickvillagers.anchor.VillagerTransformListener;
import de.clickism.clickvillagers.claim.VillagerClaimHandler;
import de.clickism.clickvillagers.claim.VillagerClaimer;
import de.clickism.clickvillagers.claim.VillagerGriefListener;
import de.clickism.clickvillagers.entity.VillagerPicker;
import de.clickism.clickvillagers.entity.VillagerPickupHandler;
import de.clickism.clickvillagers.entity.VillagerTextures;
import de.clickism.configured.papercommandadapter.PaperCommandAdapter;
import de.clickism.configured.commandadapter.command.GetCommand;
import de.clickism.configured.commandadapter.command.PathCommand;
import de.clickism.configured.commandadapter.command.ReloadCommand;
import de.clickism.configured.commandadapter.command.SetCommand;
import de.clickism.modrinthupdatechecker.ModrinthUpdateChecker;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

import static de.clickism.clickvillagers.ClickVillagersConfig.*;

/**
 * Main class for the ClickVillagers plugin.
 */
public class ClickVillagers extends JavaPlugin {
    /**
     * Singleton instance of the plugin.
     */
    public static ClickVillagers INSTANCE;
    /**
     * Logger for the plugin.
     */
    public static Logger LOGGER;

    private UpdateNotifier updateNotifier = new UpdateNotifier(null);

    @Override
    public void onLoad() {
        INSTANCE = this;
        LOGGER = getLogger();
    }

    @Override
    public void onEnable() {
        CONFIG.load(); // Will also load messages
        VillagerTextures.loadTextures(); // Load villager textures

        // Check for updates
        if (CHECK_UPDATES.get()) {
            checkForUpdates();
        }

        registerEvents();
        registerCommands();

    }

    private void registerEvents() {
        var claimer = new VillagerClaimer();
        var anchorer = new VillagerAnchorer();
        var cooldownManager = Cooldown.ofSeconds(COOLDOWN::get);

        var claimHandler = new VillagerClaimHandler(claimer, cooldownManager);
        var anchorHandler = new VillagerAnchorHandler(anchorer, claimHandler);
        var picker = new VillagerPicker(this, claimer, anchorer);
        var pickupHandler = new VillagerPickupHandler(picker, claimHandler, cooldownManager);

        // Register event listeners
        var manager = getServer().getPluginManager();
        manager.registerEvents(new VillagerInteractListener(claimHandler, anchorHandler), this);
        manager.registerEvents(new EntityPickupListener(pickupHandler), this);
        manager.registerEvents(new EntityPlaceListener(pickupHandler), this);
        manager.registerEvents(new EntityDispenserListener(pickupHandler, ENABLE_DISPENSERS::get), this);
        manager.registerEvents(new VillagerGriefListener(claimer), this);
        manager.registerEvents(new VillagerTransformListener(anchorer), this);

        manager.registerEvents(updateNotifier, this);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void registerCommands() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("clickvillagers");
            root.then(PaperCommandAdapter.ofConfig(CONFIG)
                .requires(sender -> Permissions.CONFIG.has(sender.getSender()))
                .add(new SetCommand<>(Messages.CONFIG_SET::send))
                .add(new GetCommand<>(Messages.CONFIG_GET::send))
                .add(new ReloadCommand<>(Messages.CONFIG_RELOAD::send))
                .add(new PathCommand<>(Messages.CONFIG_PATH::send))
                .buildRoot());
            commands.registrar().register(root.build());
        });
    }

    /**
     * Checks for updates on Modrinth and notifies the user if a newer version is available.
     */
    private void checkForUpdates() {
        LOGGER.info("Checking for updates...");
        var minecraftVersion = getServer().getMinecraftVersion();
        ModrinthUpdateChecker.paper("clickvillagers")
            .minecraftVersion(minecraftVersion)
            .includeChangelog(true)
            .onVersion(version -> {
                if (version.strippedVersionNumber().equals(minecraftVersion)) return;
                // Newer version
                var message = String.format(
                    "\n\nNewer version available for ClickVillagers: %s\nChangelog:\n%s\n",
                    version.strippedVersionNumber(), version.changelog()
                );
                LOGGER.info(message.indent(4));
                updateNotifier.version(version);
            })
            .onError(error -> LOGGER.warning("Failed to check for updates: " + error.getMessage()))
            .check();
    }


    /**
     * Create a namespaced key with the plugin id as namespace
     *
     * @param path the path of the namespaced key
     * @return the namespaced key
     */
    public static NamespacedKey key(String path) {
        return new NamespacedKey(INSTANCE, path);
    }
}