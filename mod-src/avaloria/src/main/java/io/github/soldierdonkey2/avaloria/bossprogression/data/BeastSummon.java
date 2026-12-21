package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/** One beast pit summon, from `data/<ns>/beast_summons/<name>.json`. */
public record BeastSummon(ResourceLocation entity, ResourceLocation bait, Optional<ResourceLocation> catalyst,
                          BiomeRule biome, int radius, boolean inWater, int padding) {
    public static final Codec<BeastSummon> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("entity").forGetter(BeastSummon::entity),
            ResourceLocation.CODEC.fieldOf("bait").forGetter(BeastSummon::bait),
            ResourceLocation.CODEC.optionalFieldOf("catalyst").forGetter(BeastSummon::catalyst),
            BiomeRule.CODEC.fieldOf("biome").forGetter(BeastSummon::biome),
            Codec.INT.optionalFieldOf("radius", 8).forGetter(BeastSummon::radius),
            Codec.BOOL.optionalFieldOf("in_water", false).forGetter(BeastSummon::inWater),
            Codec.INT.optionalFieldOf("padding", 1).forGetter(BeastSummon::padding)
    ).apply(i, BeastSummon::new));
}
