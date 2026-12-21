package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Applies a boss_tuning file's base attributes (health, armor, armor toughness, attack damage) to a tuned
 * boss, keeping its health percentage. Runs when the boss joins a level (after spawn setup and after loading),
 * on {@code /reload} for every loaded boss, and from the mixins that run after a mod resets the stats
 * (saintsdragons {@code applyConfiguredHealthAndArmor}, Ignathos tempering). See docs/features/boss-balance.md.
 */
public final class StatApplier {
    private StatApplier() {}

    /** Persistent-data key: the max health last applied, so a mod's reset of the max doesn't change the percentage. */
    public static final String TUNED_MAX = "avaloria_tuned_max";

    private static final ResourceLocation AZAZEL = new ResourceLocation("netherman", "azazel");

    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.isCanceled()) return;
        apply(event.getEntity(), !event.loadedFromDisk());
    }

    /** Re-applies every loaded boss (after {@code /reload}); does nothing before the server has levels. */
    public static void reapplyAll() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        int count = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (apply(entity, false)) count++;
            }
        }
        if (count > 0) Avaloria.LOGGER.info("[BossBalance] Re-applied boss_tuning to {} loaded bosses", count);
    }

    /**
     * Applies the entity's tuning if it is a tuned boss on the server. {@code fresh}: a new boss joining for the
     * first time, which starts at full health (its mod may have set health before its max, as {@code /summon}
     * with NBT does). Returns whether it applied.
     */
    public static boolean apply(Entity entity, boolean fresh) {
        if (entity.level().isClientSide() || !(entity instanceof LivingEntity living)) return false;
        BossTuning tuning = BossDefences.tuning(living);
        if (tuning == null) return false;
        float oldMax = living.getMaxHealth();
        setBase(living, Attributes.MAX_HEALTH, tuning.health());
        setBase(living, Attributes.ARMOR, tuning.armor());
        setBase(living, Attributes.ARMOR_TOUGHNESS, tuning.armorToughness());
        setBase(living, Attributes.ATTACK_DAMAGE, tuning.attackDamage());
        if (fresh && !living.getPersistentData().contains(TUNED_MAX)) {
            living.getPersistentData().putFloat(TUNED_MAX, living.getMaxHealth());
            if (living.getHealth() > 0) living.setHealth(living.getMaxHealth());
        } else {
            keepPercentage(living, oldMax);
        }
        return true;
    }

    /**
     * Sets health to the same fraction of the new max as before. The fraction is taken against the max we
     * last applied when known (a mod may have reset the max since, as saintsdragons does on load), except
     * when the mod has just healed the boss to its own new max (Skyvern on load, Ignathos tempering): then full.
     */
    public static void keepPercentage(LivingEntity living, float oldMax) {
        float health = living.getHealth();
        float newMax = living.getMaxHealth();
        float stored = living.getPersistentData().contains(TUNED_MAX) ? living.getPersistentData().getFloat(TUNED_MAX) : 0;
        float fraction;
        boolean modHealedToItsMax = Math.abs(health - oldMax) < 0.01F && Math.abs(oldMax - stored) >= 0.01F;
        if (stored > 0 && !modHealedToItsMax) {
            fraction = health / stored;
        } else {
            fraction = oldMax > 0 ? health / oldMax : 1;
        }
        fraction = Math.min(1, Math.max(0, fraction));
        living.getPersistentData().putFloat(TUNED_MAX, newMax);
        float target = fraction * newMax;
        if (health <= 0 || Math.abs(target - health) < 0.01F) return;
        // Azazel's setHealth starts his death scene at 5% or less: he is already in it then.
        if (fraction <= 0.05F && AZAZEL.equals(ForgeRegistries.ENTITY_TYPES.getKey(living.getType()))) return;
        living.setHealth(target);
    }

    private static void setBase(LivingEntity living, Attribute attribute, Optional<Double> value) {
        if (value.isEmpty()) return;
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance != null && instance.getBaseValue() != value.get()) instance.setBaseValue(value.get());
    }
}
