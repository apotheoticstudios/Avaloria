package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.SaintsDragonsCompat;
import io.github.soldierdonkey2.avaloria.bossbalance.data.AttackRule;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Per-attack boss damage. {@code LivingAttackEvent} sees the raw amount (before a player's difficulty scaling):
 * the boss is found ({@link Attribution}), the first matching rule of its file gives a factor, stored for this
 * damage source. {@code LivingHurtEvent} multiplies the (difficulty-scaled) amount by it. Unmatched boss damage
 * is logged once per distinct attack. See docs/features/boss-balance.md.
 */
public final class DamageTuner {
    private DamageTuner() {}

    private static final Map<DamageSource, Float> PENDING = new IdentityHashMap<>();
    private static final Set<String> LOGGED = new HashSet<>();

    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        DamageSource source = event.getSource();
        Attribution.Result found = Attribution.find(source, victim);
        if (found == null) return;
        float raw = event.getAmount();
        String state = BossStates.state(found.boss());
        AttackRule rule = match(found, source, raw, state);
        if (rule == null) {
            logUnmatched(found, source, raw, state);
            return;
        }
        float factor = factor(rule, found.boss(), raw);
        if (BossProbe.logging()) {
            Avaloria.LOGGER.info("[BossBalance] rule: boss={} rule='{}' raw={} factor={}", id(found.boss()), rule.label(), raw, factor);
        }
        if (Math.abs(factor - 1) > 1.0E-4F) PENDING.put(source, factor);
    }

    public static void onLivingHurt(LivingHurtEvent event) {
        Float factor = PENDING.remove(event.getSource());
        if (factor != null) event.setAmount(event.getAmount() * factor);
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) PENDING.clear();
    }

    /** Clears the unmatched-attack log memory (each distinct attack is logged again after {@code /reload}). */
    public static void clearLog() {
        LOGGED.clear();
    }

    @Nullable
    static AttackRule match(Attribution.Result found, DamageSource source, float raw, @Nullable String state) {
        ResourceLocation bossId = ForgeRegistries.ENTITY_TYPES.getKey(found.boss().getType());
        Entity direct = source.getDirectEntity();
        ResourceLocation directId = direct == null ? null : ForgeRegistries.ENTITY_TYPES.getKey(direct.getType());
        boolean noEntity = source.getEntity() == null && direct == null;
        for (AttackRule rule : found.tuning().attacks()) {
            if (found.via() == Attribution.Via.NEAREST_SUMMON && rule.direct().isEmpty()) continue;
            if (found.via() == Attribution.Via.NEAREST_NO_ENTITY && !rule.noEntity()) continue;
            if (!rule.entities().isEmpty() && !rule.entities().contains(bossId)) continue;
            if (rule.noEntity() && !noEntity) continue;
            if (rule.ability().isPresent() && !rule.ability().get().equals(state)) continue;
            if (rule.direct().isPresent() && !rule.direct().get().equals(directId)) continue;
            if (rule.type().isPresent() && !typeMatches(source, rule.type().get())) continue;
            if (rule.amount().isPresent() && Math.abs(rule.amount().get() - raw) > 0.01F) continue;
            return rule;
        }
        return null;
    }

    public static boolean typeMatches(DamageSource source, String type) {
        if (type.startsWith("#")) {
            ResourceLocation tag = ResourceLocation.tryParse(type.substring(1));
            return tag != null && source.is(TagKey.create(Registries.DAMAGE_TYPE, tag));
        }
        ResourceLocation id = ResourceLocation.tryParse(type);
        return id != null && source.typeHolder().unwrapKey().map(k -> k.location().equals(id)).orElse(false);
    }

    static float factor(AttackRule rule, LivingEntity boss, float raw) {
        float factor = 1;
        if (rule.scale().isPresent()) {
            factor = rule.scale().get();
        } else if (rule.damage().isPresent()) {
            float damage = rule.damage().get();
            float base;
            if (rule.configKey().isPresent()) {
                float fallback = rule.base().orElse(damage);
                base = (float) SaintsDragonsCompat.configDamage(boss, rule.configKey().get(), fallback);
            } else {
                base = rule.base().orElse(rule.amount().orElse(raw));
            }
            if (base > 0) factor = damage / base;
        }
        if (rule.max().isPresent() && raw > 0) factor = Math.min(factor, rule.max().get() / raw);
        return factor;
    }

    private static void logUnmatched(Attribution.Result found, DamageSource source, float raw, @Nullable String state) {
        Entity direct = source.getDirectEntity();
        BossTuning tuning = found.tuning();
        // Plain melee is driven by the tuned ATTACK_DAMAGE attribute.
        if (direct == found.boss() && source.is(DamageTypes.MOB_ATTACK) && tuning.attackDamage().isPresent()) return;
        String key = String.format("boss=%s ability=%s direct=%s type=%s amount=%s", id(found.boss()), state == null ? "-" : state,
                id(direct), source.typeHolder().unwrapKey().map(k -> k.location().toString()).orElse("?"), raw);
        if (LOGGED.add(key)) Avaloria.LOGGER.info("[BossBalance] unmatched: {}", key);
    }

    private static String id(@Nullable Entity e) {
        return e == null ? "-" : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
    }
}
