package io.github.soldierdonkey2.avaloria.bossbalance.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * One boss_tuning file: the entities it covers (normal and rare variants share a file), base attributes
 * (a field left out keeps the mod's value), whether self-applied Resistance IV+ is allowed, and attack rules.
 * {@code file} is the file ID, filled in by the loader. See docs/features/boss-balance.md.
 */
public record BossTuning(List<ResourceLocation> entities, Optional<Double> health, Optional<Double> armor,
                         Optional<Double> armorToughness, Optional<Double> attackDamage, boolean allowFullResistance,
                         List<AttackRule> attacks, ResourceLocation file) {
    public static final Codec<BossTuning> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().fieldOf("entities").forGetter(BossTuning::entities),
            Codec.DOUBLE.optionalFieldOf("health").forGetter(BossTuning::health),
            Codec.DOUBLE.optionalFieldOf("armor").forGetter(BossTuning::armor),
            Codec.DOUBLE.optionalFieldOf("armor_toughness").forGetter(BossTuning::armorToughness),
            Codec.DOUBLE.optionalFieldOf("attack_damage").forGetter(BossTuning::attackDamage),
            Codec.BOOL.optionalFieldOf("allow_full_resistance", false).forGetter(BossTuning::allowFullResistance),
            AttackRule.CODEC.listOf().optionalFieldOf("attacks", List.of()).forGetter(BossTuning::attacks)
    ).apply(i, (e, h, a, t, d, r, at) -> new BossTuning(e, h, a, t, d, r, at, new ResourceLocation("avaloria", "unnamed"))));

    public BossTuning withFile(ResourceLocation id) {
        return new BossTuning(entities, health, armor, armorToughness, attackDamage, allowFullResistance, attacks, id);
    }
}
