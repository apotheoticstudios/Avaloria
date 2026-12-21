package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuningData;
import java.util.Comparator;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * Finds the tuned boss responsible for a damage source: its attacker, its direct entity, the owner of a
 * projectile or summon, or (for summons listed in a rule's {@code direct}, and for hits with no entity whose
 * type a {@code no_entity} rule names) the nearest such boss within {@link #RADIUS} blocks of the victim.
 * See docs/features/boss-balance.md.
 */
public final class Attribution {
    private Attribution() {}

    public static final double RADIUS = 32;

    /** How the boss was found: rules must name the summon ({@code direct}) or be {@code no_entity} for the nearest-boss paths. */
    public enum Via { BOSS, NEAREST_SUMMON, NEAREST_NO_ENTITY }

    public record Result(LivingEntity boss, BossTuning tuning, Via via) {}

    @Nullable
    public static Result find(DamageSource source, LivingEntity victim) {
        Entity attacker = source.getEntity();
        Entity direct = source.getDirectEntity();
        Result r = tuned(attacker);
        if (r == null) r = tuned(direct);
        if (r == null) r = tuned(owner(direct));
        if (r != null) return r.boss() == victim ? null : r;

        if (direct != null || attacker != null) {
            Set<EntityType<?>> types = BossTuningData.bossesWithDirect(direct != null ? direct.getType() : attacker.getType());
            return nearest(victim, types, Via.NEAREST_SUMMON);
        }
        return nearest(victim, BossTuningData.bossesWithNoEntityRule(source), Via.NEAREST_NO_ENTITY);
    }

    @Nullable
    private static Entity owner(@Nullable Entity direct) {
        if (direct instanceof Projectile projectile) return projectile.getOwner();
        if (direct instanceof TraceableEntity traceable) return traceable.getOwner();
        if (direct instanceof OwnableEntity ownable) return ownable.getOwner();
        return null;
    }

    @Nullable
    private static Result tuned(@Nullable Entity entity) {
        if (entity == null) return null;
        BossTuning tuning = BossDefences.tuning(entity);
        return tuning == null ? null : new Result((LivingEntity) entity, tuning, Via.BOSS);
    }

    @Nullable
    private static Result nearest(LivingEntity victim, Set<EntityType<?>> types, Via via) {
        if (types.isEmpty()) return null;
        return victim.level().getEntitiesOfClass(LivingEntity.class, victim.getBoundingBox().inflate(RADIUS),
                        e -> e != victim && types.contains(e.getType()) && e.isAlive() && BossDefences.isTuned(e))
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(victim)))
                .map(e -> new Result(e, BossDefences.tuning(e), via)).orElse(null);
    }
}
