package de.clickism.clickvillagers;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public class ClickVillagers extends JavaPlugin {
    public static final String PROJECT_ID = "clickvillagers";

    public static ClickVillagers INSTANCE;
    public static Logger LOGGER;

    @Override
    public void onLoad() {
        INSTANCE = this;
        LOGGER = getLogger();
    }

    @Override
    public void onEnable() {
        LOGGER.info("ClickVillagers enabled");
    }
}