/*
 * Copyright 2025 Clickism
 * Released under the GNU General Public License 3.0.
 * See LICENSE.md for details.
 */

package de.clickism.clickvillagers;

import de.clickism.clickcommon.Message;
import de.clickism.clickcommon.MessageType;
import de.clickism.clickgui.menu.Icon;
import de.clickism.configured.localization.Localization;
import de.clickism.configured.localization.LocalizationKey;
import de.clickism.configured.localization.Parameters;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum Messages implements LocalizationKey, Message {
    // GENERAL
    @Parameters("version")
    UPDATE(MessageTypes.WARN),
    NO_PERMISSION(MessageTypes.FAIL),
    ANCHOR_ADD(MessageTypes.ANCHOR_ADD),
    ANCHOR_REMOVE(MessageTypes.ANCHOR_REMOVE),
    VILLAGER_HOPPER_PLACE(MessageTypes.HOPPER_PLACE),
    VILLAGER_HOPPER_BREAK(MessageTypes.HOPPER_BREAK),
    PICK_UP_VILLAGER(MessageTypes.PICK_UP),
    ENTER_PARTNER(MessageTypes.WARN),
    ENTER_PARTNER_TIMEOUT(MessageTypes.FAIL),
    CLAIM_VILLAGER(MessageTypes.CONFIRM),
    UNCLAIM_VILLAGER(MessageTypes.WARN),
    INVALID_PARTNER(MessageTypes.FAIL),
    @Parameters("partner")
    PARTNER_ADD(MessageTypes.CONFIRM),
    @Parameters("partner")
    PARTNER_REMOVE(MessageTypes.WARN),
    @Parameters("limit")
    PARTNER_LIMIT_REACHED(MessageTypes.FAIL),
    @Parameters("limit")
    HOPPER_LIMIT_REACHED(MessageTypes.FAIL),
    @Parameters("owner")
    BELONGS_TO(MessageTypes.FAIL),
    @Parameters("biome")
    BIOME_CHANGED(MessageTypes.CONFIRM),

    @Parameters("error")
    WRITE_ERROR(MessageTypes.FAIL),
    @Parameters("error")
    READ_ERROR(MessageTypes.FAIL),

    TRADES_RESET(MessageTypes.WARN),

    INFO_OWNER,
    INFO_ANCHORED,
    INFO_TRADE_CLOSED,
    INFO_TRADES,

    // ITEMS
    VILLAGER,
    BABY_VILLAGER,
    ZOMBIE_VILLAGER,
    BABY_ZOMBIE_VILLAGER,
    WANDERING_TRADER,
    @Parameters("profession")
    VILLAGER_WITH_PROFESSION,
    VILLAGER_HOPPER,

    // TITLES
    TITLE_CLAIM_VILLAGER,
    @Parameters("owner")
    TITLE_EDIT,
    TITLE_CHANGE_BIOME,

    // BUTTONS
    BUTTON_CLAIM_VILLAGER,
    BUTTON_UNCLAIM_VILLAGER,
    BUTTON_PICK_UP_VILLAGER,
    BUTTON_PARTNER,
    BUTTON_TRADE_OPEN,
    BUTTON_TRADE_CLOSED,
    BUTTON_REDIRECT_CHANGE_BIOME_MENU,
    BUTTON_CHANGE_BIOME,
    BUTTON_BACK,

    BUTTON_RESET_TRADES,

    // COMMANDS
    @Parameters("usage")
    USAGE(MessageTypes.FAIL),

    @Parameters("seconds")
    PICK_UP_COOLDOWN(MessageTypes.FAIL),
    @Parameters("seconds")
    CLAIM_COOLDOWN(MessageTypes.FAIL),

    @Parameters({"option", "value"})
    CONFIG_SET(MessageTypes.CONFIG),
    @Parameters({"option", "value"})
    CONFIG_GET(MessageTypes.CONFIG),
    @Parameters("path")
    CONFIG_PATH(MessageTypes.CONFIG),
    CONFIG_RELOAD(MessageTypes.CONFIG);

    /**
     * The localization instance for ClickVillagers.
     */
    public static final Localization LOCALIZATION =
        Localization.of(lang -> "plugins/ClickVillagers/lang/" + lang + ".json")
            .resourceProvider(ClickVillagers.class, lang -> "/lang/" + lang + ".json")
            .fallbackLanguage("en_US");

    /**
     * The MessageType associated with this message.
     */
    private final @Nullable MessageType type;

    Messages() {
        this(null);
    }

    Messages(@Nullable MessageType type) {
        this.type = type;
    }

    public static String localize(String key, Object... args) {
        return LOCALIZATION.get(LocalizationKey.of(key), args);
    }

    @Override
    public @NotNull MessageType type() {
        return type != null
            ? type
            : MessageType.UNFORMATTED;
    }

    @Override
    public String string(Object... args) {
        return LOCALIZATION.get(this, args);
    }

    @Override
    public String toString() {
        return string();
    }

    public List<String> loreAsStrings() {
        var pathToLore = name().toLowerCase() + ".lore";
        var text = localize(pathToLore);
        return Arrays.stream(text.split("\n"))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Component> loreAsComponents() {
        var pathToLore = name().toLowerCase() + ".lore";
        var text = localize(pathToLore);
        return Arrays.stream(text.split("\n"))
            .map(MiniMessage.miniMessage()::deserialize)
            .collect(Collectors.toCollection(ArrayList::new));
    }

    public Icon toIcon(ItemStack itemStack) {
        return Icon.of(itemStack)
            .setName(string())
            .setLore(loreAsStrings());
    }

    public Icon toIcon(Material material) {
        return toIcon(new ItemStack(material));
    }
}
