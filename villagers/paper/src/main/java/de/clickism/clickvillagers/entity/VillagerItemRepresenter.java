package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityItemRepresenter;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public class VillagerItemRepresenter implements EntityItemRepresenter {
    @Override
    public ItemStack represent(Entity entity) {
        var item = new ItemStack(Material.PLAYER_HEAD);
        VillagerTextures.textureOf(entity)
            .ifPresent(texture -> setPlayerHeadTexture(item, texture));
        // TODO: Implement
        return item;
    }
}
