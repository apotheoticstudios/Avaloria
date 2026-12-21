package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * `data/avaloria/boss_credit.json`. `direct_awards`: entity type -> advancements whose remaining criteria
 * are granted outright to every credited player (for bosses whose mod keeps its own advancement).
 */
public record BossCreditSettings(Map<ResourceLocation, List<ResourceLocation>> directAwards) {
    public static final BossCreditSettings EMPTY = new BossCreditSettings(Map.of());

    public static final Codec<BossCreditSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC.listOf())
                    .optionalFieldOf("direct_awards", Map.of()).forGetter(BossCreditSettings::directAwards)
    ).apply(i, BossCreditSettings::new));
}
