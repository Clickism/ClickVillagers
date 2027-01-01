/*
 * Copyright 2025 Clickism
 * Released under the GNU General Public License 3.0.
 * See LICENSE.md for details.
 */

package de.clickism.clickvillagers.villager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.clickism.clickvillagers.listener.AutoRegistered;
import de.clickism.clickvillagers.serialization.JSONDataManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PartnerManager implements Listener {

    private static final String FILE_NAME = "partners.json";

    private static final PlayerResolver BUKKIT_RESOLVER = new PlayerResolver() {
        @Override
        public @Nullable OfflinePlayer findOnlineOrCached(String name) {
            Player online = Bukkit.getPlayerExact(name);
            if (online != null) {
                return online;
            }
            return Bukkit.getOfflinePlayerIfCached(name);
        }

        @Override
        @SuppressWarnings("deprecation")
        public @Nullable OfflinePlayer resolveByName(String name) {
            OfflinePlayer cached = findOnlineOrCached(name);
            if (cached != null) {
                return cached;
            }
            return Bukkit.getOfflinePlayer(name);
        }

        @Override
        public @Nullable OfflinePlayer getOfflinePlayer(UUID uuid) {
            Player online = Bukkit.getPlayer(uuid);
            if (online != null) {
                return online;
            }
            return Bukkit.getOfflinePlayer(uuid);
        }
    };

    private final @Nullable JavaPlugin plugin;
    private final Supplier<JsonObject> rootSupplier;
    private final Consumer<JsonObject> saver;
    private final PlayerResolver playerResolver;

    private final Map<UUID, Set<UUID>> partners = new ConcurrentHashMap<>();
    private final Map<UUID, Set<String>> legacyPartners = new ConcurrentHashMap<>();
    private final Map<UUID, String> lastKnownNames = new ConcurrentHashMap<>();

    @AutoRegistered
    public PartnerManager(JavaPlugin plugin) throws IOException {
        this(plugin, new JSONDataManager(plugin, new File(plugin.getDataFolder(), "data"), FILE_NAME, true));
    }

    private PartnerManager(JavaPlugin plugin, JSONDataManager dataManager) {
        this(plugin, dataManager::getRoot, dataManager::save, BUKKIT_RESOLVER);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    PartnerManager(
            @Nullable JavaPlugin plugin,
            Supplier<JsonObject> rootSupplier,
            Consumer<JsonObject> saver,
            PlayerResolver playerResolver
    ) {
        this.plugin = plugin;
        this.rootSupplier = rootSupplier;
        this.saver = saver;
        this.playerResolver = playerResolver;
        load();
    }

    @Nullable
    public static UUID parseUUID(@Nullable String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.length() != 36) return null;
        try {
            return UUID.fromString(trimmed);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public Set<UUID> getPartners(@Nullable UUID owner) {
        if (owner == null) return Set.of();
        Set<UUID> partnerSet = partners.get(owner);
        return partnerSet == null ? Set.of() : Collections.unmodifiableSet(partnerSet);
    }

    public Set<String> getLegacyPartners(@Nullable UUID owner) {
        if (owner == null) return Set.of();
        Set<String> legacySet = legacyPartners.get(owner);
        return legacySet == null ? Set.of() : Collections.unmodifiableSet(legacySet);
    }

    public int getPartnerCount(@Nullable UUID owner) {
        if (owner == null) return 0;
        return getPartners(owner).size() + getLegacyPartners(owner).size();
    }

    public String getPartnerDisplayName(UUID partner) {
        String name = playerResolver.getName(partner);
        if (name != null && !name.isBlank()) {
            lastKnownNames.put(partner, name);
            return name;
        }
        String cached = lastKnownNames.get(partner);
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        return partner.toString();
    }

    public List<String> getPartnerDisplayNames(@Nullable UUID owner) {
        if (owner == null) return List.of();
        List<String> names = new ArrayList<>();
        for (UUID partner : getPartners(owner)) {
            names.add(getPartnerDisplayName(partner));
        }
        names.addAll(getLegacyPartners(owner));
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    public boolean isPartner(@Nullable UUID owner, @Nullable UUID partner) {
        if (owner == null || partner == null) return false;
        return partners.getOrDefault(owner, Set.of()).contains(partner);
    }

    public boolean isPartner(@Nullable UUID owner, @Nullable OfflinePlayer partner) {
        if (owner == null || partner == null) return false;
        UUID partnerUuid = partner.getUniqueId();
        String name = partner.getName();
        if (isPartner(owner, partnerUuid)) {
            if (name != null && !name.isBlank()) {
                lastKnownNames.put(partnerUuid, name);
            }
            return true;
        }
        if (name != null && !name.isBlank() && migrateLegacyPartner(owner, partnerUuid, name)) {
            lastKnownNames.put(partnerUuid, name);
            return true;
        }
        return false;
    }

    public void addPartner(UUID owner, UUID partner) {
        addPartner(owner, partner, null);
    }

    public void addPartner(UUID owner, OfflinePlayer partner) {
        addPartner(owner, partner.getUniqueId(), partner.getName());
    }

    public void addPartner(UUID owner, UUID partner, @Nullable String knownName) {
        partners.computeIfAbsent(owner, key -> ConcurrentHashMap.newKeySet())
                .add(partner);
        String nameToCache = (knownName != null && !knownName.isBlank())
                ? knownName
                : playerResolver.getName(partner);
        if (nameToCache != null && !nameToCache.isBlank()) {
            lastKnownNames.put(partner, nameToCache);
            removeLegacyName(owner, nameToCache);
        }
    }

    public boolean removePartner(@Nullable UUID owner, @Nullable UUID partner) {
        if (owner == null || partner == null) return false;
        boolean removed = false;
        Set<UUID> ownerPartners = partners.get(owner);
        if (ownerPartners != null) {
            removed = ownerPartners.remove(partner);
        }
        Set<String> legacyNames = legacyPartners.get(owner);
        if (legacyNames != null && !legacyNames.isEmpty()) {
            String resolvedName = playerResolver.getName(partner);
            if (resolvedName != null && removeLegacyName(owner, resolvedName) != null) {
                removed = true;
            }
            String cachedName = lastKnownNames.get(partner);
            if (cachedName != null && removeLegacyName(owner, cachedName) != null) {
                removed = true;
            }
        }
        return removed;
    }

    public boolean removePartner(@Nullable UUID owner, @Nullable OfflinePlayer partner) {
        if (owner == null || partner == null) return false;
        boolean removed = removePartner(owner, partner.getUniqueId());
        String name = partner.getName();
        if (name != null && removeLegacyName(owner, name) != null) {
            removed = true;
        }
        return removed;
    }

    public boolean removePartner(@Nullable UUID owner, @Nullable String partnerInput) {
        return removePartnerByInput(owner, partnerInput) != null;
    }

    @Nullable
    public String removePartnerByInput(@Nullable UUID owner, @Nullable String partnerInput) {
        if (owner == null || partnerInput == null) return null;
        String trimmed = partnerInput.trim();
        if (trimmed.isEmpty()) return null;

        // 1. Direct UUID input
        UUID parsedUuid = parseUUID(trimmed);
        if (parsedUuid != null) {
            String displayName = getPartnerDisplayName(parsedUuid);
            if (removePartner(owner, parsedUuid)) {
                return displayName;
            }
            return null;
        }

        // 2. Legacy unmigrated name entry
        String removedLegacy = removeLegacyName(owner, trimmed);
        if (removedLegacy != null) {
            OfflinePlayer cached = playerResolver.findOnlineOrCached(trimmed);
            if (cached != null && cached.getUniqueId() != null) {
                Set<UUID> ownerPartners = partners.get(owner);
                if (ownerPartners != null) {
                    ownerPartners.remove(cached.getUniqueId());
                }
            }
            return removedLegacy;
        }

        // 3. Match against current display names of existing UUID partners
        Set<UUID> ownerPartners = partners.get(owner);
        if (ownerPartners == null || ownerPartners.isEmpty()) {
            return null;
        }
        for (UUID partnerUuid : ownerPartners) {
            String displayName = getPartnerDisplayName(partnerUuid);
            if (displayName.equalsIgnoreCase(trimmed) && ownerPartners.remove(partnerUuid)) {
                return displayName;
            }
        }

        // 4. Resolve via online/cached/offline player lookup
        OfflinePlayer cached = playerResolver.findOnlineOrCached(trimmed);
        if (cached != null && cached.getUniqueId() != null && ownerPartners.remove(cached.getUniqueId())) {
            String name = cached.getName();
            return (name != null && !name.isBlank()) ? name : trimmed;
        }
        if (!trimmed.contains(" ")) {
            OfflinePlayer resolved = playerResolver.resolveByName(trimmed);
            if (resolved != null && resolved.getUniqueId() != null && ownerPartners.remove(resolved.getUniqueId())) {
                String name = resolved.getName();
                return (name != null && !name.isBlank()) ? name : trimmed;
            }
        }
        return null;
    }

    @Nullable
    public OfflinePlayer getOfflinePlayer(UUID uuid) {
        return playerResolver.getOfflinePlayer(uuid);
    }

    @Nullable
    public OfflinePlayer resolvePlayerByName(String name) {
        return playerResolver.resolveByName(name);
    }

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
        handlePlayerJoin(event.getPlayer());
    }

    void handlePlayerJoin(OfflinePlayer player) {
        UUID playerUuid = player.getUniqueId();
        String playerName = player.getName();
        if (playerName == null || playerName.isBlank()) return;
        lastKnownNames.put(playerUuid, playerName);
        if (legacyPartners.isEmpty()) return;
        legacyPartners.forEach((ownerUuid, legacyNames) -> {
            if (removeLegacyName(ownerUuid, playerName) != null) {
                partners.computeIfAbsent(ownerUuid, key -> ConcurrentHashMap.newKeySet())
                        .add(playerUuid);
            }
        });
    }

    // Save data on plugin disable
    @EventHandler
    private void onDisable(PluginDisableEvent event) {
        if (plugin == null || !event.getPlugin().equals(plugin)) return;
        save();
    }

    public void save() {
        JsonObject json = new JsonObject();
        Set<UUID> allOwners = new HashSet<>(partners.keySet());
        allOwners.addAll(legacyPartners.keySet());
        allOwners.forEach(ownerUuid -> {
            JsonArray array = new JsonArray();
            partners.getOrDefault(ownerUuid, Set.of())
                    .forEach(partnerUuid -> array.add(partnerUuid.toString()));
            legacyPartners.getOrDefault(ownerUuid, Set.of())
                    .forEach(array::add);
            if (!array.isEmpty()) {
                json.add(ownerUuid.toString(), array);
            }
        });
        saver.accept(json);
    }

    private void load() {
        JsonObject root = rootSupplier.get();
        if (root == null) return;
        root.entrySet().forEach(entry -> {
            UUID ownerUuid = parseUUID(entry.getKey());
            JsonElement value = entry.getValue();
            if (ownerUuid == null || !value.isJsonArray()) return;
            Set<UUID> partnerUuids = ConcurrentHashMap.newKeySet();
            Set<String> unresolvedNames = ConcurrentHashMap.newKeySet();
            JsonArray array = value.getAsJsonArray();
            array.forEach(element -> {
                if (!element.isJsonPrimitive()) return;
                String raw = element.getAsString();
                if (raw == null || raw.isBlank()) return;
                UUID partnerUuid = parseUUID(raw);
                if (partnerUuid != null) {
                    partnerUuids.add(partnerUuid);
                    return;
                }
                // Legacy player-name entry: attempt non-blocking migration from online/cached players
                OfflinePlayer resolved = playerResolver.findOnlineOrCached(raw);
                if (resolved != null && resolved.getUniqueId() != null) {
                    UUID resolvedUuid = resolved.getUniqueId();
                    partnerUuids.add(resolvedUuid);
                    String resolvedName = resolved.getName();
                    lastKnownNames.put(resolvedUuid, (resolvedName != null && !resolvedName.isBlank()) ? resolvedName : raw);
                } else {
                    unresolvedNames.add(raw);
                }
            });
            if (!partnerUuids.isEmpty() && !unresolvedNames.isEmpty()) {
                for (UUID partnerUuid : partnerUuids) {
                    String knownName = playerResolver.getName(partnerUuid);
                    if (knownName != null && !knownName.isBlank()) {
                        removeIgnoreCase(unresolvedNames, knownName);
                    }
                }
            }
            if (!partnerUuids.isEmpty()) {
                this.partners.put(ownerUuid, partnerUuids);
            }
            if (!unresolvedNames.isEmpty()) {
                this.legacyPartners.put(ownerUuid, unresolvedNames);
            }
        });
    }

    private boolean migrateLegacyPartner(UUID owner, UUID partnerUuid, String partnerName) {
        if (removeLegacyName(owner, partnerName) != null) {
            partners.computeIfAbsent(owner, key -> ConcurrentHashMap.newKeySet())
                    .add(partnerUuid);
            return true;
        }
        return false;
    }

    @Nullable
    private String removeLegacyName(UUID owner, String target) {
        Set<String> legacyNames = legacyPartners.get(owner);
        if (legacyNames == null || legacyNames.isEmpty()) return null;
        String removed = removeIgnoreCaseReturningMatch(legacyNames, target);
        if (removed != null && legacyNames.isEmpty()) {
            legacyPartners.remove(owner, legacyNames);
        }
        return removed;
    }

    private static boolean removeIgnoreCase(Set<String> names, String target) {
        return removeIgnoreCaseReturningMatch(names, target) != null;
    }

    @Nullable
    private static String removeIgnoreCaseReturningMatch(Set<String> names, String target) {
        for (String existing : names) {
            if (existing.equalsIgnoreCase(target) && names.remove(existing)) {
                return existing;
            }
        }
        return null;
    }

    interface PlayerResolver {
        @Nullable
        OfflinePlayer findOnlineOrCached(String name);

        @Nullable
        OfflinePlayer resolveByName(String name);

        @Nullable
        OfflinePlayer getOfflinePlayer(UUID uuid);

        @Nullable
        default String getName(UUID uuid) {
            OfflinePlayer player = getOfflinePlayer(uuid);
            return player != null ? player.getName() : null;
        }
    }
}
