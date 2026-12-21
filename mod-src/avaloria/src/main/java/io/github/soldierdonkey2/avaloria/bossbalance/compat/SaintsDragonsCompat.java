package io.github.soldierdonkey2.avaloria.bossbalance.compat;

import com.leon.saintsdragons.common.config.dragon.DragonAttributeConfig;
import com.leon.saintsdragons.server.entity.ability.DragonAbility;
import com.leon.saintsdragons.server.entity.base.DragonEntity;
import io.github.soldierdonkey2.avaloria.bossbalance.BossDefences;
import io.github.soldierdonkey2.avaloria.bossbalance.StatApplier;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Saints Dragons hooks for boss balance (only loaded when the mod is present: called from its mixins and
 * through {@code BossStates}). See docs/features/boss-balance.md.
 */
public final class SaintsDragonsCompat {
    private SaintsDragonsCompat() {}

    /**
     * After the mod applies its configured health and armor: re-apply our tuning to a wild adult. Runs for a
     * dragon in a level (growing up, breeding) and while loading one we tuned before (before the mod clamps
     * its health to the configured max). A new dragon's construction and spawn setup are left to the join hook.
     */
    public static void afterConfiguredStats(DragonEntity dragon) {
        if (dragon.level().isClientSide()) return;
        if (!dragon.isAddedToWorld() && !dragon.getPersistentData().contains(StatApplier.TUNED_MAX)) return;
        StatApplier.apply(dragon, false);
    }

    /** After taming: the mod's configured health and armor again, same health percentage. */
    public static void afterTame(DragonEntity dragon) {
        if (dragon.level().isClientSide() || dragon.isBaby() || !dragon.getPersistentData().contains(StatApplier.TUNED_MAX)) return;
        DragonAttributeConfig config = dragon.getConfiguredDragonAttributes();
        float oldMax = dragon.getMaxHealth();
        AttributeInstance health = dragon.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance armor = dragon.getAttribute(Attributes.ARMOR);
        if (health != null) health.setBaseValue(config.maxHealth());
        if (armor != null) armor.setBaseValue(config.armor());
        StatApplier.keepPercentage(dragon, oldMax);
        dragon.getPersistentData().remove(StatApplier.TUNED_MAX);
    }

    /** The taming-stun threshold scaled by tuned health / configured health, for a wild tuned dragon. */
    public static float scaleTamingThreshold(DragonEntity dragon, float threshold) {
        BossTuning tuning = BossDefences.tuning(dragon);
        if (tuning == null || tuning.health().isEmpty()) return threshold;
        double configured = dragon.getConfiguredDragonAttributes().maxHealth();
        if (configured <= 0) return threshold;
        return (float) Math.min(threshold * tuning.health().get() / configured, dragon.getMaxHealth());
    }

    /** The active ability's name ({@code volitans_bite}), or null. */
    @Nullable
    public static String state(Entity entity) {
        if (!(entity instanceof DragonEntity dragon)) return null;
        DragonAbility<?> ability = dragon.getActiveAbility();
        return ability == null ? null : ability.getAbilityType().getName();
    }

    /** The species config's damage for {@code key}, or {@code fallback}. */
    public static double configDamage(Entity entity, String key, double fallback) {
        return entity instanceof DragonEntity dragon ? dragon.getConfiguredDragonAttributes().abilityDamage(key, fallback) : fallback;
    }
}
