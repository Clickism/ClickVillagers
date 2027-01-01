/*
 * Copyright 2025 Clickism
 * Released under the GNU General Public License 3.0.
 * See LICENSE.md for details.
 */

package de.clickism.clickvillagers.gui;

import de.clickism.clickgui.menu.Button;
import de.clickism.clickgui.menu.Icon;
import de.clickism.clickgui.menu.Menu;
import de.clickism.clickgui.menu.MenuType;
import de.clickism.clickvillagers.command.Permission;
import de.clickism.clickvillagers.message.Message;
import de.clickism.clickvillagers.message.MessageType;
import de.clickism.clickvillagers.util.Utils;
import de.clickism.clickvillagers.villager.ClaimManager;
import de.clickism.clickvillagers.villager.PartnerManager;
import de.clickism.clickvillagers.villager.PickupManager;
import de.clickism.clickvillagers.villager.VillagerTextures;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Supplier;

import static de.clickism.clickvillagers.ClickVillagersConfig.*;
import static de.clickism.clickvillagers.message.Message.*;

public class VillagerEditMenu extends Menu {
    public VillagerEditMenu(Player viewer, LivingEntity villager, ClaimManager claimManager,
                            PickupManager pickupManager, PartnerManager partnerManager,
                            ChatInputListener chatInputListener) {
        super(viewer, MenuType.MENU_9X3);
        UUID owner = claimManager.getOwnerUUID(villager);
        String ownerName = (owner == null) ? null : Bukkit.getOfflinePlayer(owner).getName();
        setTitle("&2⚒ " + TITLE_EDIT.localized(ownerName == null ? "?" : ownerName));
        setBackground(new VillagerBackground());
        addButton(10, Button.withIcon(BUTTON_PICK_UP_VILLAGER
                        .toIcon(VillagerTextures.getDefaultVillagerItem(villager)))
                .setOnClick((player, view, slot) -> {
                    view.close();
                    if (!hasPermission(player, villager, claimManager)) return;
                    if (!CLAIMED_VILLAGERS_BYPASS_PERMISSIONS.get()) {
                        if (Permission.PICKUP.lacksAndNotify(player)) return;
                    }
                    Utils.setHandOrGive(player, pickupManager.toItemStack(villager));
                    PICK_UP_VILLAGER.sendActionbarSilently(player);
                    pickupManager.sendPickupEffect(villager);
                }));
        addButton(12, addPartnerLore(
                Button.withIcon(BUTTON_PARTNER.toIcon(Material.WRITABLE_BOOK))
                        .setOnClick((player, view, slot) -> {
                            view.close();
                            if (Permission.PARTNER.lacksAndNotify(player)) return;
                            Message.ENTER_PARTNER.send(player);
                            chatInputListener.addChatCallback(
                                    player,
                                    input -> handlePartnerInput(input, player, partnerManager),
                                    () -> Message.ENTER_PARTNER_TIMEOUT.send(player),
                                    20 * 10
                            );
                        }),
                partnerManager.getPartnerDisplayNames(player.getUniqueId())
        ));
        addButton(13, getTradeButton(villager, claimManager));
        addButton(14, Button.withIcon(BUTTON_REDIRECT_CHANGE_BIOME_MENU
                        .toIcon(Material.BRUSH))
                .setOnClick((player, view, slot) -> {
                    if (!hasPermission(player, villager, claimManager)) return;
                    if (Permission.CHANGE_BIOME.lacksAndNotify(player)) return;
                    MessageType.CONFIRM.playSound(player);
                    view.open(new VillagerBiomeChangeMenu(player, villager, view));
                }));
        addButton(16, Button.withIcon(BUTTON_UNCLAIM_VILLAGER.toIcon(Material.BARRIER))
                .setOnClick((player, view, slot) -> {
                    view.close();
                    if (!hasPermission(player, villager, claimManager)) return;
                    claimManager.removeOwner(villager);
                    Message.UNCLAIM_VILLAGER.sendSilently(player);
                    MessageType.FAIL.playSound(player);
                }));
    }

    protected static boolean hasPermission(Player player, LivingEntity villager, ClaimManager claimManager) {
        return claimManager.isOwner(villager, player) || Permission.BYPASS_CLAIMS.has(player);
    }

    protected Button getTradeButton(LivingEntity entity, ClaimManager claimManager) {
        Supplier<Icon> iconSupplier = () -> claimManager.isTradeOpen(entity)
                ? BUTTON_TRADE_OPEN.toIcon(Material.EMERALD)
                : BUTTON_TRADE_CLOSED.toIcon(Material.REDSTONE);
        return Button.withIcon(Icon.of(iconSupplier)).setOnClick((player, view, slot) -> {
            boolean tradeOpen = claimManager.isTradeOpen(entity);
            claimManager.setTradeOpen(entity, !tradeOpen);
            if (tradeOpen) {
                MessageType.WARN.playSound(player);
            } else {
                MessageType.CONFIRM.playSound(player);
            }
            view.refresh(slot);
        });
    }

    protected void handlePartnerInput(String input, Player player, PartnerManager partnerManager) {
        UUID uuid = player.getUniqueId();
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            Message.INVALID_PARTNER.send(player);
            Message.ENTER_PARTNER_TIMEOUT.sendSilently(player);
            return;
        }
        String removedDisplayName = partnerManager.removePartnerByInput(uuid, trimmed);
        if (removedDisplayName != null) {
            PARTNER_REMOVE.send(player, removedDisplayName);
            return;
        }
        OfflinePlayer target = resolvePartnerTarget(player, trimmed, partnerManager);
        if (target == null) {
            Message.INVALID_PARTNER.send(player);
            Message.ENTER_PARTNER_TIMEOUT.sendSilently(player);
            return;
        }
        if (partnerManager.isPartner(uuid, target)) {
            String displayName = partnerManager.getPartnerDisplayName(target.getUniqueId());
            partnerManager.removePartner(uuid, target);
            PARTNER_REMOVE.send(player, displayName);
            return;
        }
        int limit = PARTNER_LIMIT_PER_PLAYER.get();
        if (partnerManager.getPartnerCount(uuid) >= limit
            && Permission.BYPASS_LIMITS.lacks(player)) {
            Message.PARTNER_LIMIT_REACHED.send(player, limit);
            return;
        }
        String knownName = target.getName();
        if (knownName == null && PartnerManager.parseUUID(trimmed) == null) {
            knownName = trimmed;
        }
        partnerManager.addPartner(uuid, target.getUniqueId(), knownName);
        PARTNER_ADD.send(player, partnerManager.getPartnerDisplayName(target.getUniqueId()));
    }

    @Nullable
    protected OfflinePlayer resolvePartnerTarget(Player player, String input, PartnerManager partnerManager) {
        UUID parsedUuid = PartnerManager.parseUUID(input);
        if (parsedUuid != null) {
            if (parsedUuid.equals(player.getUniqueId())) {
                return null;
            }
            OfflinePlayer target = partnerManager.getOfflinePlayer(parsedUuid);
            if (target == null) {
                return null;
            }
            if (VALIDATE_PARTNER_NAMES.get() && !target.isOnline() && !target.hasPlayedBefore()) {
                return null;
            }
            return target;
        }
        if (input.equalsIgnoreCase(player.getName()) || input.contains(" ")) {
            return null;
        }
        if (!VALIDATE_PARTNER_NAMES.get() && input.length() < 3) {
            return null;
        }
        OfflinePlayer target = partnerManager.resolvePlayerByName(input);
        if (target == null || target.getUniqueId() == null) {
            return null;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            return null;
        }
        if (VALIDATE_PARTNER_NAMES.get() && !target.isOnline() && !target.hasPlayedBefore()) {
            return null;
        }
        return target;
    }

    private Button addPartnerLore(Button button, Collection<String> partners) {
        for (String partner : partners) {
            button.addLoreLine("&7→ &e" + partner);
        }
        return button;
    }
}
