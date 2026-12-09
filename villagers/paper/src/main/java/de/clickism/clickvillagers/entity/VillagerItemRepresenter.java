package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityItemRepresenter;
import de.clickism.clickvillagers.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class VillagerItemRepresenter implements EntityItemRepresenter {
    @Override
    public ItemStack represent(Entity entity) {
        var item = new ItemStack(Material.PLAYER_HEAD);
        VillagerTextures.textureOf(entity)
            .ifPresent(texture -> setPlayerHeadTexture(item, texture));

        // Add name
        var name = nameOf(entity);
        var lore = loreOf(entity);
        item.editMeta(meta -> {
            meta.displayName(name.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            meta.lore(lore.stream()
                .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList());
        });

        // TODO: Custom model datas

        // TODO: Implement
        return item;
    }

    private List<Component> loreOf(Entity entity) {
        var lore = new ArrayList<>(Messages.VILLAGER.loreAsComponents());
        // TODO: Implement metadata lore
        return lore;
    }

    /**
     * Gets the display name for the given entity.
     *
     * @param entity The entity for which to get the display name.
     * @return The display name as a Component.
     */
    private Component nameOf(Entity entity) {
        // Wrap custom names in quotes
        var customName = entity.customName();
        if (customName != null) {
            return Component.text("\"")
                .append(customName)
                .append(Component.text("\""));
        }

        // Determine based on type
        var type = VillagerType.of(entity);
        return switch (type) {
            case BABY_VILLAGER -> Messages.BABY_VILLAGER.component();
            case ZOMBIE_VILLAGER -> Messages.ZOMBIE_VILLAGER.component();
            case BABY_ZOMBIE_VILLAGER -> Messages.BABY_ZOMBIE_VILLAGER.component();
            case WANDERING_TRADER -> Messages.WANDERING_TRADER.component();
            // Villager with profession
            default -> {
                if (!(entity instanceof Villager villager)) {
                    throw new IllegalArgumentException("Entity is not a villager: " + entity);
                }
                var profession = villager.getProfession();
                if (profession == Villager.Profession.NONE) {
                    yield Messages.VILLAGER.component();
                }
                var key = "profession." + profession.key().asMinimalString().toLowerCase();
                var professionString = Messages.localize(key);
                yield Messages.VILLAGER_WITH_PROFESSION.component(professionString);
            }
        };
    }

    /**
     * Enum representing different types of villagers.
     */
    private enum VillagerType {
        VILLAGER,
        BABY_VILLAGER,
        ZOMBIE_VILLAGER,
        BABY_ZOMBIE_VILLAGER,
        WANDERING_TRADER;

        private static VillagerType of(Entity entity) {
            if (entity instanceof Villager villager) {
                return villager.isAdult()
                    ? VILLAGER
                    : BABY_VILLAGER;
            }
            if (entity instanceof ZombieVillager) {
                return ZOMBIE_VILLAGER;
            }
            if (entity instanceof WanderingTrader) {
                return WANDERING_TRADER;
            }
            throw new IllegalArgumentException("Entity is not a villager: " + entity);
        }
    }
}
