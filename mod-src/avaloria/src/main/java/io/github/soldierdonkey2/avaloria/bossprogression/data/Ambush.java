package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;

/**
 * One Bad Omen ambush boss, from `data/<ns>/ambushes/<name>.json`.
 * `requires` lists advancement IDs (kill records) the player must all have.
 */
public record Ambush(ResourceLocation boss, BiomeRule biome, List<ResourceLocation> requires, int stage,
                     BossEvent.BossBarColor color, Placement placement) {

    public enum Placement { GROUND, ABOVE_CANOPY }

    static final Codec<BossEvent.BossBarColor> COLOR_CODEC = Codec.STRING.comapFlatMap(name -> {
        for (BossEvent.BossBarColor c : BossEvent.BossBarColor.values()) {
            if (c.getName().equals(name)) return DataResult.success(c);
        }
        return DataResult.error(() -> "Unknown boss bar colour: " + name);
    }, BossEvent.BossBarColor::getName);

    static final Codec<Placement> PLACEMENT_CODEC = Codec.STRING.comapFlatMap(name -> switch (name) {
        case "ground" -> DataResult.success(Placement.GROUND);
        case "above_canopy" -> DataResult.success(Placement.ABOVE_CANOPY);
        default -> DataResult.error(() -> "Unknown placement: " + name);
    }, p -> p == Placement.GROUND ? "ground" : "above_canopy");

    public static final Codec<Ambush> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("boss").forGetter(Ambush::boss),
            BiomeRule.CODEC.fieldOf("biome").forGetter(Ambush::biome),
            ResourceLocation.CODEC.listOf().optionalFieldOf("requires", List.of()).forGetter(Ambush::requires),
            Codec.INT.optionalFieldOf("stage", 0).forGetter(Ambush::stage),
            COLOR_CODEC.optionalFieldOf("color", BossEvent.BossBarColor.WHITE).forGetter(Ambush::color),
            PLACEMENT_CODEC.optionalFieldOf("placement", Placement.GROUND).forGetter(Ambush::placement)
    ).apply(i, Ambush::new));
}
