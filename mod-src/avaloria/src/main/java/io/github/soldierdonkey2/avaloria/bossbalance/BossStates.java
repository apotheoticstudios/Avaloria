package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.compat.MonsterExpansionCompat;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.NethermanCompat;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.SaintsDragonsCompat;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A boss's current attack state, matched by the {@code ability} field of attack rules: the saintsdragons ability
 * name, the Monster Expansion ability enum name, or the netherman state number. The compat class is only touched
 * for an entity of its own mod, so a missing mod never loads it. See docs/features/boss-balance.md.
 */
public final class BossStates {
    private BossStates() {}

    @Nullable
    public static String state(Entity entity) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null) return null;
        return switch (id.getNamespace()) {
            case "saintsdragons" -> SaintsDragonsCompat.state(entity);
            case "monsterexpansion" -> MonsterExpansionCompat.state(entity);
            case "netherman" -> NethermanCompat.state(entity);
            default -> null;
        };
    }
}
