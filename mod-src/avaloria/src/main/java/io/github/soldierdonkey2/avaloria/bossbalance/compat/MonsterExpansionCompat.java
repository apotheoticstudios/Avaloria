package io.github.soldierdonkey2.avaloria.bossbalance.compat;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.saksolm.monsterexpansion.entity.custom.AbstractLargeMonster;

/** Monster Expansion state for boss balance rules: the current ability's enum name ({@code SEISMIC_ROAR}). */
public final class MonsterExpansionCompat {
    private MonsterExpansionCompat() {}

    @Nullable
    public static String state(Entity entity) {
        if (!(entity instanceof AbstractLargeMonster<?, ?> monster)) return null;
        Enum<?> ability = monster.getCurrentAbility();
        return ability == null ? null : ability.name();
    }
}
