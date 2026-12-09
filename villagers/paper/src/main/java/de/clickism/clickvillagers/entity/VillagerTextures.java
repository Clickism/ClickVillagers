package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.util.Result;
import de.clickism.configured.Config;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.ZombieVillager;

import java.util.Optional;

/**
 * Enum representing different types of villagers.
 */
public final class VillagerTextures {
    /**
     * Configuration for villager textures.
     */
    public static final Config TEXTURE_CONFIG =
        Config.of("plugins/ClickVillagers/textures.json")
            .version(1);

    /**
     * Loads the villager textures from the configuration file.
     */
    public static void loadTextures() {
        TEXTURE_CONFIG.load();
    }

    /**
     * Generates a key for the given entity based on its type and properties.
     *
     * @param entity The entity for which to generate a key.
     * @return A string key representing the entity's type and properties.
     */
    private static String keyOf(Entity entity) {
        if (entity instanceof ZombieVillager) {
            return "zombie";
        }
        if (entity instanceof WanderingTrader) {
            return "wandering_trader";
        }
        if (!(entity instanceof Villager villager)) {
            return "default";
        }
        if (!villager.isAdult()) {
            return "baby";
        }
        // Professions
        return villager.getProfession().getKey().getKey();
    }

    /**
     * Retrieves the texture associated with the given entity.
     *
     * @param entity The entity for which to retrieve the texture.
     * @return The texture string associated with the entity.
     */
    public static Optional<String> textureOf(Entity entity) {
        var value = TEXTURE_CONFIG.getValue(keyOf(entity), String.class);
        return Optional.ofNullable(value);
    }

    private VillagerTextures() {
        // Private constructor
    }
}
