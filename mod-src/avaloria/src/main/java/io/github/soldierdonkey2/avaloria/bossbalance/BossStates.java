package io.github.soldierdonkey2.avaloria.bossbalance;

import net.minecraft.world.entity.Entity;

/** The boss's current attack state for rule matching (filled in by the compat probes). */
public final class BossStates {
    private BossStates() {}

    public static String state(Entity entity) {
        return "-";
    }
}
