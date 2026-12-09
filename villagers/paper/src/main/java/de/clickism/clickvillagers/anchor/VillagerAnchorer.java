package de.clickism.clickvillagers.anchor;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class VillagerAnchorer {
    private static final int ANCHOR_DURATION_THRESHOLD = Integer.MAX_VALUE / 4;
    public static final int SLOWNESS_AMPLIFIER = 255;

    public void anchor(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        living.addPotionEffect(new PotionEffect(
            PotionEffectType.SLOWNESS, Integer.MAX_VALUE, SLOWNESS_AMPLIFIER, true, false, false
        ));
    }

    public void unanchor(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        living.removePotionEffect(PotionEffectType.SLOWNESS);
    }

    public boolean isAnchored(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return false;
        return living.getActivePotionEffects().stream().anyMatch(this::isAnchorEffect);
    }

    protected boolean isAnchorEffect(PotionEffect effect) {
        return effect.getType().equals(PotionEffectType.SLOWNESS)
               && effect.getAmplifier() == SLOWNESS_AMPLIFIER
               && effect.getDuration() > ANCHOR_DURATION_THRESHOLD;
    }
}
