package de.clickism.clickvillagers.claim;

import de.clickism.clickcommon.entity.EntityStore;
import de.clickism.clickvillagers.ClickVillagers;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

// TODO: Test
// TODO: Refactor saving owner_name to player name lookup
public class VillagerClaimer {
    public void claim(Entity entity, UUID owner) {
        EntityStore.of(entity)
            .set(Keys.OWNER, PersistentDataType.STRING, owner.toString());
    }

    public void claim(Entity entity, Player owner) {
        var store = EntityStore.of(entity);
        store.set(Keys.OWNER, PersistentDataType.STRING, owner.getUniqueId().toString());
        store.set(Keys.OWNER_NAME, PersistentDataType.STRING, owner.getName());
    }

    public void unclaim(Entity entity) {
        var store = EntityStore.of(entity);
        store.remove(Keys.OWNER, PersistentDataType.STRING);
        store.remove(Keys.OWNER_NAME, PersistentDataType.STRING);
    }

    public boolean isClaimed(Entity entity) {
        return EntityStore.of(entity)
            .has(Keys.OWNER, PersistentDataType.STRING);
    }

    public boolean isOwner(Entity entity, UUID uuid) {
        return uuid.equals(ownerOf(entity));
    }

    public boolean isOwner(Entity entity, Player player) {
        return isOwner(entity, player.getUniqueId());
    }

    public @Nullable UUID ownerOf(Entity entity) {
        var uuid = EntityStore.of(entity)
            .get(Keys.OWNER, PersistentDataType.STRING);
        if (uuid == null) return null;
        return UUID.fromString(uuid);
    }

    public String ownerNameOf(Entity entity) {
        var uuid = ownerOf(entity);
        if (uuid == null) return "?";
        var name = Bukkit.getOfflinePlayer(uuid).getName();
        if (name != null) return name;
        return EntityStore.of(entity)
            .getOrDefault(Keys.OWNER_NAME, PersistentDataType.STRING, "?");
    }

    public void setTradingOpen(Entity entity, boolean open) {
        EntityStore.of(entity)
            .set(Keys.TRADING_OPEN, PersistentDataType.BOOLEAN, open);
    }

    public boolean isTradingOpen(Entity entity) {
        return EntityStore.of(entity)
            .getOrDefault(Keys.TRADING_OPEN, PersistentDataType.BOOLEAN, true);
    }

    public interface Keys {
        NamespacedKey OWNER = ClickVillagers.key("owner");
        NamespacedKey OWNER_NAME = ClickVillagers.key("owner_name");
        NamespacedKey TRADING_OPEN = ClickVillagers.key("trade");
    }
}
