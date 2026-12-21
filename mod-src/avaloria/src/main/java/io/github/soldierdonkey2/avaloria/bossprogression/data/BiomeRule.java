package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** A biome ID (`minecraft:swamp`) or, with a leading `#`, a biome tag (`#kubejs:wildlife_spawns/wetlands`). */
public record BiomeRule(String raw, ResourceLocation id, boolean tag) {
    public static final Codec<BiomeRule> CODEC = Codec.STRING.comapFlatMap(BiomeRule::parse, BiomeRule::raw);

    public static DataResult<BiomeRule> parse(String raw) {
        boolean tag = raw.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? raw.substring(1) : raw);
        if (id == null) return DataResult.error(() -> "Invalid biome or tag: " + raw);
        return DataResult.success(new BiomeRule(raw, id, tag));
    }

    public boolean matches(Holder<Biome> biome) {
        return tag ? biome.is(TagKey.create(Registries.BIOME, id)) : biome.is(id);
    }
}
