package de.clickism.clickvillagers;

import de.clickism.clickcommon.MessageType;
import net.kyori.adventure.text.format.NamedTextColor;

import static de.clickism.clickcommon.MessageType.Formats.*;

/**
 * Message types for ClickVillagers.
 */
public interface MessageTypes {
    MessageType CONFIRM = MessageType.CONFIRM;
    MessageType WARN = MessageType.WARN;
    MessageType FAIL = MessageType.FAIL;

    MessageType PICK_UP = MessageType.silent(
        bracketIcon("↑", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN),
        chevronIcon("↑", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN)
    );

    MessageType ANCHOR_ADD = MessageType.silent(
        bracketIcon("⚓", NamedTextColor.DARK_GREEN, NamedTextColor.YELLOW),
        chevronIcon("⚓", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN)
    );

    MessageType ANCHOR_REMOVE = MessageType.silent(
        bracketIcon("⚓", NamedTextColor.DARK_GREEN, NamedTextColor.YELLOW),
        chevronIcon("⚓", NamedTextColor.GOLD, NamedTextColor.YELLOW)
    );

    MessageType HOPPER_PLACE = MessageType.silent(
        bracketIcon("📥", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN),
        chevronIcon("📥", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN)
    );

    MessageType HOPPER_BREAK = MessageType.silent(
        bracketIcon("📥", NamedTextColor.DARK_GREEN, NamedTextColor.GREEN),
        chevronIcon("📥", NamedTextColor.GOLD, NamedTextColor.YELLOW)
    );

    MessageType CONFIG = MessageType.withSound(
        bracketIcon("⚒", NamedTextColor.GOLD, NamedTextColor.GREEN),
        chevron(NamedTextColor.GOLD),
        CONFIRM::playSound
    );
}
