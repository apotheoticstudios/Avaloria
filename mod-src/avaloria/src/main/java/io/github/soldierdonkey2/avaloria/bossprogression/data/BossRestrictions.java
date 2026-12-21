package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * `data/avaloria/boss_restrictions.json`: bosses that never spawn naturally, ritual-only bosses, and
 * Luminous variant pairs (a rare variant never spawns naturally; its normal variants need a nearby
 * player with the rare variant's kill record).
 */
public record BossRestrictions(List<ResourceLocation> banned, List<ResourceLocation> ritualOnly,
                               List<Variant> variants, UnlockRange unlockRange) {

    public record Variant(ResourceLocation rare, List<ResourceLocation> normal) {
        static final Codec<Variant> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("rare").forGetter(Variant::rare),
                ResourceLocation.CODEC.listOf().fieldOf("normal").forGetter(Variant::normal)
        ).apply(i, Variant::new));
    }

    public record UnlockRange(int horizontal, int vertical) {
        static final Codec<UnlockRange> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("horizontal", 128).forGetter(UnlockRange::horizontal),
                Codec.INT.optionalFieldOf("vertical", 64).forGetter(UnlockRange::vertical)
        ).apply(i, UnlockRange::new));
    }

    public static final Codec<BossRestrictions> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("banned", List.of()).forGetter(BossRestrictions::banned),
            ResourceLocation.CODEC.listOf().optionalFieldOf("ritual_only", List.of()).forGetter(BossRestrictions::ritualOnly),
            Variant.CODEC.listOf().optionalFieldOf("variants", List.of()).forGetter(BossRestrictions::variants),
            UnlockRange.CODEC.optionalFieldOf("variant_unlock_range", new UnlockRange(128, 64)).forGetter(BossRestrictions::unlockRange)
    ).apply(i, BossRestrictions::new));

    public static final BossRestrictions EMPTY = new BossRestrictions(List.of(), List.of(), List.of(), new UnlockRange(128, 64));
}
