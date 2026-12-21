package io.github.soldierdonkey2.avaloria.bossbalance.compat;

import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.AzazelHumanEntity;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;

/** Cult of Azazel state for boss balance rules: Azazel's attack state or True Azazel's boss state, as a number. */
public final class NethermanCompat {
    private NethermanCompat() {}

    @Nullable
    public static String state(Entity entity) {
        if (entity instanceof AzazelEntity) return String.valueOf(entity.getEntityData().get(AzazelEntity.ATTACK_STATE));
        if (entity instanceof AzazelHumanEntity) return String.valueOf(entity.getEntityData().get(AzazelHumanEntity.BOSS_STATE));
        return null;
    }
}
