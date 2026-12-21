package io.github.soldierdonkey2.avaloria.dimensionlocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * One locked dimension, from `data/<ns>/dimension_locks/<name>.json`: players need every advancement in
 * `requires` to travel into `dimension`. `title` and `message` are shown when travel is refused.
 */
public record DimensionLock(ResourceLocation dimension, List<ResourceLocation> requires, String title, String message) {
    public static final Codec<DimensionLock> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(DimensionLock::dimension),
            ResourceLocation.CODEC.listOf().fieldOf("requires").forGetter(DimensionLock::requires),
            Codec.STRING.fieldOf("title").forGetter(DimensionLock::title),
            Codec.STRING.fieldOf("message").forGetter(DimensionLock::message)
    ).apply(i, DimensionLock::new));
}
