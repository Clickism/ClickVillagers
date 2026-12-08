package de.clickism.clickcommon;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.function.Consumer;

public interface MessageType {
    MessageType UNFORMATTED = silent("%s", "%s");

    MessageType CONFIRM = withSound(
        Formats.bracketIcon("✔", NamedTextColor.GREEN),
        Formats.chevron(NamedTextColor.GREEN),
        player -> {
            player.playSound(player, Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 1f);
            // TODO: Access plugin scheduler to run delayed task
//            Bukkit.getGlobalRegionScheduler().runDelayed(ClickVillagers.INSTANCE, task -> {
//                player.playSound(player, Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 2f);
//            }, 2L);
        }
    );

    MessageType FAIL = withSound(
        Formats.bracketIcon("✖", NamedTextColor.RED),
        Formats.chevron(NamedTextColor.RED),
        player -> {
            player.playSound(player, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1f, .5f);
        }
    );

    MessageType WARN = withSound(
        Formats.bracketIcon("⚠", NamedTextColor.YELLOW),
        Formats.chevron(NamedTextColor.YELLOW),
        player -> {
            player.playSound(player, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1f, 1f);
        }
    );


    /**
     * Default title times for displaying titles and subtitles.
     */
    Title.Times DEFAULT_TITLE_TIMES = Title.Times.times(
        Duration.ofMillis(500),
        Duration.ofMillis(3500),
        Duration.ofMillis(1000)
    );

    /**
     * Creates a MessageType that does not play any sound.
     *
     * @param chatFormat  The format string for chat messages.
     * @param titleFormat The format string for title and action bar messages.
     * @return A MessageType instance with no sound.
     */
    static MessageType silent(String chatFormat, String titleFormat) {
        return withSound(chatFormat, titleFormat, player -> {
            // No sound to play
        });
    }

    /**
     * Creates a MessageType that plays a sound when the message is displayed.
     *
     * @param chatFormat   The format string for chat messages.
     * @param titleFormat  The format string for title and action bar messages.
     * @param soundPlayer  The sound player function
     * @return A MessageType instance with sound.
     */
    static MessageType withSound(
        String chatFormat,
        String titleFormat,
        Consumer<Player> soundPlayer
    ) {
        return new MessageType() {
            @Override
            public void playSound(Player player) {
                soundPlayer.accept(player);
            }

            @Override
            public String formatMessage(String message, Position position) {
                return switch (position) {
                    case CHAT -> chatFormat.formatted(message);
                    // Use the same format for title and actionbars
                    case TITLE, ACTIONBAR, SUBTITLE -> titleFormat.formatted(message);
                };
            }
        };
    }

    /**
     * Plays a sound associated with this message type.
     *
     * @param player The player to play the sound for.
     */
    void playSound(Player player);

    /**
     * Formats the given message according to this message type and the specified position.
     *
     * @param message  The message to format.
     * @param position The position where the message will be displayed (e.g., chat, action bar, title).
     * @return The formatted message.
     */
    String formatMessage(String message, Position position);

    /**
     * Sends a message to the specified sender in chat.
     *
     * @param sender  The command sender to send the message to.
     * @param message The message to send.
     */
    default void send(CommandSender sender, String message) {
        send(sender, message, Position.CHAT, true);
    }

    /**
     * Sends a message to the specified sender in chat without playing a sound.
     *
     * @param sender  The command sender to send the message to.
     * @param message The message to send.
     */
    default void sendSilent(CommandSender sender, String message) {
        send(sender, message, Position.CHAT, false);
    }

    /**
     * Sends a message to the specified sender in the action bar.
     *
     * @param sender  The command sender to send the message to.
     * @param message The message to send.
     */
    default void sendActionbar(CommandSender sender, String message) {
        send(sender, message, Position.ACTIONBAR, true);
    }

    /**
     * Sends a message to the specified sender in the action bar without playing a sound.
     *
     * @param sender  The command sender to send the message to.
     * @param message The message to send.
     */
    default void sendActionbarSilent(CommandSender sender, String message) {
        send(sender, message, Position.ACTIONBAR, false);
    }

    /**
     * Sends a message to the specified sender at the given position.
     *
     * @param sender   The command sender to send the message to.
     * @param message  The message to send.
     * @param position The position where the message will be displayed (e.g., chat, action bar, title).
     */
    default void send(CommandSender sender, String message, Position position, boolean playSound) {
        var formatted = formatMessage(message, position);
        var component = MiniMessage.miniMessage().deserialize(formatted);
        switch (position) {
            case CHAT -> sender.sendMessage(component);
            case ACTIONBAR -> {
                if (sender instanceof Player player) {
                    player.sendActionBar(component);
                }
            }
            case TITLE, SUBTITLE -> {
                var title = position == Position.TITLE
                    ? component
                    : Component.empty();
                var subtitle = position == Position.SUBTITLE
                    ? component
                    : Component.empty();
                showTitle(sender, title, subtitle);
            }
        }
        if (playSound && sender instanceof Player player) {
            playSound(player);
        }
    }

    /**
     * Shows a title and subtitle to the specified sender with default timing.
     *
     * @param sender   The command sender to show the title to.
     * @param title    The title component to display.
     * @param subtitle The subtitle component to display.
     */
    default void showTitle(CommandSender sender, Component title, Component subtitle) {
        showTitle(
            sender,
            title,
            subtitle,
            DEFAULT_TITLE_TIMES
        );
    }

    /**
     * Shows a title and subtitle to the specified sender with custom timing.
     *
     * @param sender   The command sender to show the title to.
     * @param title    The title component to display.
     * @param subtitle The subtitle component to display.
     * @param times    The timing for the title and subtitle display.
     */
    default void showTitle(CommandSender sender, Component title, Component subtitle, Title.Times times) {
        if (!(sender instanceof Player player)) return;
        player.showTitle(Title.title(
            title,
            subtitle,
            times
        ));
    }

    /**
     * Sends a title and subtitle to the specified sender with default timing.
     *
     * @param sender   The command sender to send the title to.
     * @param title    The title text to display.
     * @param subtitle The subtitle text to display.
     */
    default void sendTitle(CommandSender sender, String title, String subtitle) {
        sendTitle(sender, title, subtitle, DEFAULT_TITLE_TIMES);
    }

    /**
     * Sends a title and subtitle to the specified sender with custom timing.
     *
     * @param sender   The command sender to send the title to.
     * @param title    The title text to display.
     * @param subtitle The subtitle text to display.
     * @param times    The timing for the title and subtitle display.
     */
    default void sendTitle(CommandSender sender, String title, String subtitle, Title.Times times) {
        var mm = MiniMessage.miniMessage();
        showTitle(sender, mm.deserialize(title), mm.deserialize(subtitle), times);
    }

    /**
     * Enum representing the position where a message can be displayed.
     */
    enum Position {
        CHAT,
        ACTIONBAR,
        TITLE,
        SUBTITLE
    }

    /**
     * Interface containing formatting methods for message types.
     */
    interface Formats {
        /**
         * The color used for the chevrons (< and >).
         */
        NamedTextColor CHEVRON_COLOR = NamedTextColor.DARK_GRAY;

        /**
         * Creates a bracket icon format with the specified color.
         *
         * @param icon  The icon to use in the bracket.
         * @param color The NamedTextColor to use for the icon and text.
         * @return A formatted string representing the bracket with the specified color.
         */
        static String bracketIcon(String icon, NamedTextColor color) {
            return wrapWithTag(color, "[" + icon + "] %s");
        }

        /**
         * Creates a bracket icon format with a custom icon and colors.
         *
         * @param icon      The custom icon to use in the bracket.
         * @param iconColor The color of the custom icon.
         * @param textColor The color of the text inside the bracket.
         * @return A formatted string representing the bracket with the custom icon and colors.
         */
        static String bracketIcon(String icon, NamedTextColor iconColor, NamedTextColor textColor) {
            return wrapWithTag(iconColor, "[" + icon + "] ")
                   + wrapWithTag(textColor, "%s");
        }

        /**
         * Creates a chevron format with the specified color.
         *
         * @param color The NamedTextColor to use for the chevron.
         * @return A formatted string representing the chevron with the specified color.
         */
        static String chevron(NamedTextColor color) {
            return wrapWithTag(CHEVRON_COLOR, "< ")
                   + wrapWithTag(color, "%s")
                   + wrapWithTag(CHEVRON_COLOR, " >");
        }

        /**
         * Creates a chevron format with a custom icon and colors.
         *
         * @param icon      The custom icon to use in the chevron.
         * @param iconColor The color of the custom icon.
         * @param textColor The color of the text inside the chevron.
         * @return A formatted string representing the chevron with the custom icon and colors.
         */
        static String chevronIcon(String icon, NamedTextColor iconColor, NamedTextColor textColor) {
            return wrapWithTag(CHEVRON_COLOR, "< ")
                   + wrapWithTag(iconColor, icon)
                   + wrapWithTag(textColor, " %s")
                   + wrapWithTag(CHEVRON_COLOR, " > ");
        }

        /**
         * Wraps the given content with a MiniMessage tag for the specified color.
         *
         * @param color   The NamedTextColor to wrap the content with.
         * @param content The content to be wrapped.
         * @return A string representing the content wrapped with the specified color tag.
         */
        static String wrapWithTag(NamedTextColor color, String content) {
            return "<" + color + ">" + content + "</" + color + ">";
        }
    }
}
