package de.clickism.clickvillagers.claims;

import de.clickism.clickcommon.entity.EntityStore;
import de.clickism.clickvillagers.ClickVillagers;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

// TODO: Test
public class VillagerClaimer {
    public void claim(Entity entity, UUID owner) {
        EntityStore.of(entity)
            .set(Keys.OWNER, PersistentDataType.STRING, owner.toString());
    }

    public void unclaim(Entity entity) {
        EntityStore.of(entity)
            .remove(Keys.OWNER, PersistentDataType.STRING);
    }

    public boolean isClaimed(Entity entity) {
        return EntityStore.of(entity)
            .has(Keys.OWNER, PersistentDataType.STRING);
    }

    public @Nullable UUID ownerOf(Entity entity) {
        var uuid = EntityStore.of(entity)
            .get(Keys.OWNER, PersistentDataType.STRING);
        if (uuid == null) return null;
        return UUID.fromString(uuid);
    }

    public void setTradingOpen(Entity entity, boolean open) {
        EntityStore.of(entity)
            .set(Keys.TRADING_OPEN, PersistentDataType.BOOLEAN, open);
    }

    public boolean isTradingOpen(Entity entity) {
        return EntityStore.of(entity)
                   .get(Keys.TRADING_OPEN, PersistentDataType.BOOLEAN) != null;
    }

    public interface Keys {
        NamespacedKey OWNER = ClickVillagers.key("owner");
        NamespacedKey TRADING_OPEN = ClickVillagers.key("trade");
    }
}
