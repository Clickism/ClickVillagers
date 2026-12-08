package de.clickism.clickvillagers.entity;

import de.clickism.clickcommon.entity.EntityItemRepresenter;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public class VillagerItemRepresenter implements EntityItemRepresenter {
    @Override
    public ItemStack represent(Entity entity) {
        // TODO: Implement
        return new ItemStack(Material.PLAYER_HEAD);
    }
}
