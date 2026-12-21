package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuningData;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Boss defences: which immunities the boss mixins remove, which bosses count as tuned, the self-hazard guard
 * (a boss ignores its own damage, ownerless explosions and lightning no player caused) and the lava rule
 * (bosses that were fire immune keep lava and hot-floor immunity), and the veto on self-applied Resistance IV+. See docs/features/boss-balance.md.
 */
public final class BossDefences {
    private BossDefences() {}

    /** Damage types a boss's own {@code hurt} override may no longer refuse (players can deal them). */
    public static final Set<ResourceKey<DamageType>> REMOVED = Set.of(
            DamageTypes.IN_FIRE, DamageTypes.ON_FIRE, DamageTypes.LAVA, DamageTypes.HOT_FLOOR,
            DamageTypes.EXPLOSION, DamageTypes.PLAYER_EXPLOSION, DamageTypes.LIGHTNING_BOLT,
            DamageTypes.DRAGON_BREATH, DamageTypes.WITHER, DamageTypes.WITHER_SKULL, DamageTypes.TRIDENT,
            DamageTypes.FALLING_ANVIL, DamageTypes.MAGIC, DamageTypes.INDIRECT_MAGIC);

    private static final ResourceLocation IGNIVORUS = new ResourceLocation("saintsdragons", "ignivorus");

    /** Entities struck this tick by a bolt a player caused (channeling trident): entity → game time. */
    private static final Map<Entity, Long> PLAYER_LIGHTNING = new WeakHashMap<>();

    /** The tuning for this entity if it is a wild, adult boss with a boss_tuning file; else null. */
    @Nullable
    public static BossTuning tuning(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return null;
        BossTuning tuning = BossTuningData.get(entity.getType());
        if (tuning == null || living.isBaby()) return null;
        if (entity instanceof TamableAnimal tamable && tamable.isTame()) return null;
        return tuning;
    }

    public static boolean isTuned(Entity entity) {
        return tuning(entity) != null;
    }

    /** For boss {@code hurt} redirects: {@code source.is(key)}, except that removed types never match. */
    public static boolean checkType(DamageSource source, ResourceKey<DamageType> key) {
        return !REMOVED.contains(key) && source.is(key);
    }

    /** For boss {@code hurt} redirects of {@code getDirectEntity()} used only in potion, cloud and arrow checks. */
    @Nullable
    public static Entity directForImmunityCheck(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct instanceof ThrownPotion || direct instanceof AreaEffectCloud || direct instanceof AbstractArrow ? null : direct;
    }

    /** True when a type-level {@code fireImmune()} should be ignored: a tuned boss whose type is fire immune. */
    public static boolean fireImmunityRemoved(Entity entity) {
        return entity.getType().fireImmune() && isTuned(entity);
    }

    /** Tuned bosses that keep lava and hot-floor immunity (their own lava and magma): the fire-immune types and Ignivorus. */
    public static boolean keepsLavaImmunity(Entity entity) {
        if (!isTuned(entity)) return false;
        if (entity.getType().fireImmune()) return true;
        return IGNIVORUS.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    public static void onStruckByLightning(EntityStruckByLightningEvent event) {
        if (event.getLightning().getCause() != null) {
            PLAYER_LIGHTNING.put(event.getEntity(), event.getEntity().level().getGameTime());
        }
    }

    /** Self-hazard guard and lava rule, before the boss's own hurt logic sees the hit. */
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !isTuned(victim)) return;
        if (refuses(victim, event.getSource())) event.setCanceled(true);
    }

    static boolean refuses(LivingEntity victim, DamageSource source) {
        if (source.getEntity() == victim) return true;
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getEntity() == null && source.getDirectEntity() == null) return true;
        if (source.is(DamageTypes.LIGHTNING_BOLT) && !(source.getEntity() instanceof Player)) {
            Long tick = PLAYER_LIGHTNING.get(victim);
            if (tick == null || tick != victim.level().getGameTime()) return true;
        }
        return (source.is(DamageTypes.LAVA) || source.is(DamageTypes.HOT_FLOOR)) && keepsLavaImmunity(victim);
    }

    /** Resistance at amplifier 4 or more (80%+ damage reduction) counts as invulnerability: refused unless the file allows it. */
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() != MobEffects.DAMAGE_RESISTANCE || event.getEffectInstance().getAmplifier() < 4) return;
        BossTuning tuning = tuning(event.getEntity());
        if (tuning != null && !tuning.allowFullResistance()) event.setResult(Event.Result.DENY);
    }
}
