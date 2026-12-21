package io.github.soldierdonkey2.avaloria.bossbalance.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * One per-attack damage rule in a boss_tuning file. Match fields (all optional, ANDed): {@code entities},
 * {@code ability}, {@code direct}, {@code type} (ID or #tag), {@code amount} (raw, ±0.01), {@code no_entity}.
 * Result: {@code damage} (target; factor = damage / base, base = config value for {@code config_key},
 * else {@code base}, else {@code amount}, else the raw amount) or {@code scale} (factor directly), and an
 * optional {@code max} cap on the result. See docs/features/boss-balance.md.
 */
public record AttackRule(List<ResourceLocation> entities, Optional<String> ability, Optional<ResourceLocation> direct,
                         Optional<String> type, Optional<Float> amount, boolean noEntity, Optional<Float> damage,
                         Optional<String> configKey, Optional<Float> base, Optional<Float> scale, Optional<Float> max,
                         Optional<String> name) {
    public static final Codec<AttackRule> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("entities", List.of()).forGetter(AttackRule::entities),
            Codec.STRING.optionalFieldOf("ability").forGetter(AttackRule::ability),
            ResourceLocation.CODEC.optionalFieldOf("direct").forGetter(AttackRule::direct),
            Codec.STRING.optionalFieldOf("type").forGetter(AttackRule::type),
            Codec.FLOAT.optionalFieldOf("amount").forGetter(AttackRule::amount),
            Codec.BOOL.optionalFieldOf("no_entity", false).forGetter(AttackRule::noEntity),
            Codec.FLOAT.optionalFieldOf("damage").forGetter(AttackRule::damage),
            Codec.STRING.optionalFieldOf("config_key").forGetter(AttackRule::configKey),
            Codec.FLOAT.optionalFieldOf("base").forGetter(AttackRule::base),
            Codec.FLOAT.optionalFieldOf("scale").forGetter(AttackRule::scale),
            Codec.FLOAT.optionalFieldOf("max").forGetter(AttackRule::max),
            Codec.STRING.optionalFieldOf("name").forGetter(AttackRule::name)
    ).apply(i, AttackRule::new));

    public String label() {
        return name.orElseGet(() -> ability.or(() -> direct.map(ResourceLocation::toString)).or(() -> type).orElse("rule"));
    }
}
