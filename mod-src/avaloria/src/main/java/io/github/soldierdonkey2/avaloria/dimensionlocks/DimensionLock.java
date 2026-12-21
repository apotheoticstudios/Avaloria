package io.github.soldierdonkey2.avaloria.dimensionlocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.soldierdonkey2.avaloria.bossprogression.data.Requirements;
import net.minecraft.resources.ResourceLocation;

/**
 * One locked dimension, from `data/<ns>/dimension_locks/<name>.json`: players must meet the lock's
 * {@link Requirements} (`requires` all-of advancement IDs, optional `requires_any {count, of}`) to travel into
 * `dimension`. `title` and `message` are shown when travel is refused.
 */
public record DimensionLock(ResourceLocation dimension, Requirements requirements, String title, String message) {
    public static final Codec<DimensionLock> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(DimensionLock::dimension),
            Requirements.MAP_CODEC.forGetter(DimensionLock::requirements),
            Codec.STRING.fieldOf("title").forGetter(DimensionLock::title),
            Codec.STRING.fieldOf("message").forGetter(DimensionLock::message)
    ).apply(i, DimensionLock::new));
}
