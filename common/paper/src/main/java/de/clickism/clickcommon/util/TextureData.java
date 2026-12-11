package de.clickism.clickcommon.util;

import org.jetbrains.annotations.Nullable;

/**
 * Data class representing texture information for an entity or item.
 * @param texture the texture string (usually a Base64-encoded value)
 * @param modelData the optional custom model data associated with the texture
 */
public record TextureData(
    String texture,
    @Nullable Integer modelData
) {
}
