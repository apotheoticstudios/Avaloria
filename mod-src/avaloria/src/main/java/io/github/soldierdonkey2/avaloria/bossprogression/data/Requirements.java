package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.soldierdonkey2.avaloria.bossprogression.KillRecords;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Advancement requirements shared by datapack files (ambushes; later dimension locks and guidance).
 * Two fields, inlined into the owning JSON object:
 * <ul>
 *   <li>{@code requires}: advancement IDs the player must all have (default none);</li>
 *   <li>{@code requires_any}: optional {@code {"count": N, "of": [...]}}, at least N of these.</li>
 * </ul>
 * Both must hold. With neither field, everyone passes. See docs/features/boss-progression.md.
 */
public record Requirements(List<ResourceLocation> requires, Optional<AnyOf> requiresAny) {
    public static final Requirements NONE = new Requirements(List.of(), Optional.empty());

    /** At least {@code count} of the advancements in {@code of}. */
    public record AnyOf(int count, List<ResourceLocation> of) {
        public static final Codec<AnyOf> CODEC = RecordCodecBuilder.<AnyOf>create(i -> i.group(
                Codec.INT.optionalFieldOf("count", 1).forGetter(AnyOf::count),
                ResourceLocation.CODEC.listOf().fieldOf("of").forGetter(AnyOf::of)
        ).apply(i, AnyOf::new)).flatXmap(AnyOf::validate, AnyOf::validate);

        private static DataResult<AnyOf> validate(AnyOf a) {
            if (a.count < 1 || a.count > a.of.size()) {
                return DataResult.error(() -> "requires_any count " + a.count + " must be between 1 and " + a.of.size());
            }
            return DataResult.success(a);
        }

        public boolean test(ServerPlayer player) {
            int have = 0;
            for (ResourceLocation id : of) {
                if (KillRecords.hasAdvancement(player, id) && ++have >= count) return true;
            }
            return false;
        }
    }

    /** The two fields, for inlining into another record codec with {@code MAP_CODEC.forGetter(...)}. */
    public static final MapCodec<Requirements> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("requires", List.of()).forGetter(Requirements::requires),
            AnyOf.CODEC.optionalFieldOf("requires_any").forGetter(Requirements::requiresAny)
    ).apply(i, Requirements::new));

    /** The same fields as a standalone JSON object. */
    public static final Codec<Requirements> CODEC = MAP_CODEC.codec();

    /** True if the player has every {@code requires} advancement and enough of {@code requires_any}. */
    public boolean test(ServerPlayer player) {
        for (ResourceLocation id : requires) {
            if (!KillRecords.hasAdvancement(player, id)) return false;
        }
        return requiresAny.map(a -> a.test(player)).orElse(true);
    }

    /** True if the player has at least one of the advancements named anywhere here. */
    public boolean anyMet(ServerPlayer player) {
        return all().stream().anyMatch(id -> KillRecords.hasAdvancement(player, id));
    }

    /** Every advancement ID named in either field. */
    public List<ResourceLocation> all() {
        List<ResourceLocation> ids = new ArrayList<>(requires);
        requiresAny.ifPresent(a -> ids.addAll(a.of()));
        return ids;
    }

    public boolean isEmpty() {
        return requires.isEmpty() && requiresAny.isEmpty();
    }
}
