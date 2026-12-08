package de.clickism.clickvillagers;

import de.clickism.clickcommon.Permission;
import org.bukkit.command.CommandSender;

/**
 * Enum representing permissions used in the plugin.
 */
public enum Permissions implements Permission {
    PICKUP,
    PLACE,
    HOPPER,
    ANCHOR,
    CLAIM,
    PARTNER,
    CHANGE_BIOME,
    BYPASS_CLAIMS,
    BYPASS_LIMITS,
    BYPASS_COOLDOWNS,
    CONFIG;

    /**
     * The namespace for all permissions in this plugin.
     */
    public static final String PERMISSION_NAMESPACE = "clickvillagers";

    /**
     * The permission key associated with this permission.
     * In the format of <code>clickvillagers.permission-name</code>.
     */
    private final String key;

    /**
     * Creates a new permission.
     */
    Permissions() {
        // Create permission key from enum name
        var name = name().replace('_', '-').toLowerCase();
        key = PERMISSION_NAMESPACE + "." + name;
    }

    @Override
    public String key() {
        return key;
    }

    @Override
    public void notifyNoPermission(CommandSender sender) {
        throw new UnsupportedOperationException("Implement me");
    }
}
