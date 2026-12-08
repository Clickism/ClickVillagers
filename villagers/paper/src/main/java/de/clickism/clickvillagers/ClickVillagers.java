package de.clickism.clickvillagers;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.clickism.clickcommon.entity.EntityItemCodec;
import de.clickism.clickcommon.entity.EntityPicker;
import de.clickism.clickcommon.entity.listener.EntityDispenserListener;
import de.clickism.clickcommon.entity.listener.EntityPickupListener;
import de.clickism.clickcommon.entity.listener.EntityPlaceListener;
import de.clickism.clickvillagers.entity.VillagerItemRepresenter;
import de.clickism.clickvillagers.entity.VillagerPicker;
import de.clickism.clickvillagers.entity.VillagerPickupHandler;
import de.clickism.configured.papercommandadapter.PaperCommandAdapter;
import de.clickism.configured.papercommandadapter.command.GetCommand;
import de.clickism.configured.papercommandadapter.command.PathCommand;
import de.clickism.configured.papercommandadapter.command.ReloadCommand;
import de.clickism.configured.papercommandadapter.command.SetCommand;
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

    @Override
    public void onLoad() {
        INSTANCE = this;
        LOGGER = getLogger();
    }

    @Override
    public void onEnable() {
        CONFIG.load(); // Will also load messages

        // Check for updates
        if (CHECK_UPDATES.get()) {
            checkForUpdates();
        }

        registerEvents();
        registerCommands();

    }

    private void registerEvents() {
        var picker = new VillagerPicker(this);
        var handler = new VillagerPickupHandler(picker);

        // Register event listeners
        var manager = getServer().getPluginManager();
        manager.registerEvents(new EntityPickupListener(handler), this);
        manager.registerEvents(new EntityPlaceListener(handler), this);
        manager.registerEvents(new EntityDispenserListener(handler, ENABLE_DISPENSERS::get), this);
    }

    @SuppressWarnings("UnstableApiUsage")
    private void registerCommands() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("clickvillagers");
            root.then(PaperCommandAdapter.ofConfig(CONFIG)
                .requires(sender -> Permissions.CONFIG.has(sender.getSender()))
                .add(new SetCommand(Messages.CONFIG_SET::send))
                .add(new GetCommand(Messages.CONFIG_GET::send))
                .add(new ReloadCommand(Messages.CONFIG_RELOAD::send))
                .add(new PathCommand(Messages.CONFIG_PATH::send))
                .buildRoot());
            commands.registrar().register(root.build());
        });
    }

    /**
     * Checks for updates on Modrinth and notifies the user if a newer version is available.
     */
    private void checkForUpdates() {
        var minecraftVersion = getServer().getMinecraftVersion();
        ModrinthUpdateChecker.paper("clickvillagers")
            .minecraftVersion(minecraftVersion)
            .includeChangelog(true)
            .onVersion(version -> {
                if (version.strippedVersionNumber().equals(minecraftVersion)) return;
                // Newer version
                // TODO: Notify
            })
            .check();
    }
}