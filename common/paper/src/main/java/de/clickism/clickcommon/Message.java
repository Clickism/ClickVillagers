package de.clickism.clickcommon;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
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
    String string(Object... args);

    /**
     * Returns the message as a Component with the provided arguments.
     *
     * @param args The arguments to format the message with.
     * @return The message as a Component.
     */
    default Component component(Object... args) {
        return MiniMessage.miniMessage().deserialize(string(args));
    }

    /**
     * Sends the message to the specified sender in chat.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void send(CommandSender sender, Object... args) {
        type().send(sender, string(args));
    }

    /**
     * Sends the message to the specified sender in chat without playing a sound.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendSilent(CommandSender sender, Object... args) {
        type().sendSilent(sender, string(args));
    }

    /**
     * Sends the message to the specified sender in the action bar.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendActionbar(CommandSender sender, Object... args) {
        type().sendActionbar(sender, string(args));
    }

    /**
     * Sends the message to the specified sender in the action bar without playing a sound.
     *
     * @param sender The CommandSender to send the message to.
     * @param args   The arguments to format the message with.
     */
    default void sendActionbarSilent(CommandSender sender, Object... args) {
        type().sendActionbarSilent(sender, string(args));
    }
}
