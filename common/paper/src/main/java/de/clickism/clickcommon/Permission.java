package de.clickism.clickcommon;

import org.bukkit.command.CommandSender;

/**
 * Represents a permission that can be checked against a command sender.
 */
public interface Permission {
    /**
     * Returns the permission key associated with this permission.
     *
     * @return the permission key
     */
    String key();

    /**
     * Notifies the specified sender that they lack this permission.
     *
     * @param sender the command sender to notify
     */
    void notifyNoPermission(CommandSender sender);

    /**
     * Checks if the specified sender has this permission.
     *
     * @param sender the command sender to check
     * @return true if the sender has this permission, false otherwise
     */
    default boolean has(CommandSender sender) {
        return sender.hasPermission(key());
    }

    /**
     * Checks if the specified sender lacks this permission.
     *
     * @param sender the command sender to check
     * @return true if the sender lacks this permission, false otherwise
     */
    default boolean lacks(CommandSender sender) {
        return !has(sender);
    }

    /**
     * Checks if the specified sender lacks this permission and notifies them if they do.
     *
     * @param sender the command sender to check
     * @return true if the sender lacks this permission, false otherwise
     */
    default boolean lacksAndNotify(CommandSender sender) {
        if (lacks(sender)) {
            notifyNoPermission(sender);
            return true;
        }
        return false;
    }
}
