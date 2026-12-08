package de.clickism.clickcommon;

import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public interface Message {
    /**
     * Returns the type of the message.
     *
     * @return The MessageType associated with this message.
     */
    @NotNull MessageType type();

    /**
     * Returns the message string with the provided arguments.
     *
     * @param args The arguments to format the message with.
     * @return The message string.
     */
    String message(Object... args);

    /**
     * Sends the message to the specified sender in chat.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void send(CommandSender sender, Object... args) {
        type().send(sender, message(args));
    }

    /**
     * Sends the message to the specified sender in chat without playing a sound.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendSilent(CommandSender sender, Object... args) {
        type().sendSilent(sender, message(args));
    }

    /**
     * Sends the message to the specified sender in the action bar.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendActionbar(CommandSender sender, Object... args) {
        type().sendActionbar(sender, message(args));
    }

    /**
     * Sends the message to the specified sender in the action bar without playing a sound.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendActionbarSilent(CommandSender sender, Object... args) {
        type().sendActionbarSilent(sender, message(args));
    }
}
