/*
 * Copyright 2026 Clickism
 * Released under the GNU General Public License 3.0.
 * See LICENSE.md for details.
 */

package de.clickism.clickvillagers.util;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
//? if >=26.4 {
import net.minecraft.core.Holder;
import java.util.Optional;
//?}

public class SoundHelper {
    //? if >=26.4 {
    public static final SoundEvent AZALEA_LEAVES_PLACE = unwrap(SoundEvents.AZALEA_LEAVES.placeSound());
    public static final SoundEvent AZALEA_PLACE = unwrap(SoundEvents.AZALEA.placeSound());
    public static final SoundEvent CHAIN_PLACE = unwrap(SoundEvents.CHAIN.placeSound());
    public static final SoundEvent WOOD_BREAK = unwrap(SoundEvents.WOOD.breakSound());
    public static final SoundEvent METAL_BREAK = unwrap(SoundEvents.METAL.breakSound());

    private static SoundEvent unwrap(Optional<Holder<SoundEvent>> sound) {
        return sound.orElseThrow().value();
    }
    //?} else {
    /*public static final SoundEvent AZALEA_LEAVES_PLACE = SoundEvents.AZALEA_LEAVES_PLACE;
    public static final SoundEvent AZALEA_PLACE = SoundEvents.AZALEA_PLACE;
    public static final SoundEvent CHAIN_PLACE = SoundEvents.CHAIN_PLACE;
    public static final SoundEvent WOOD_BREAK = SoundEvents.WOOD_BREAK;
    public static final SoundEvent METAL_BREAK = SoundEvents.METAL_BREAK;
    *///?}
}
