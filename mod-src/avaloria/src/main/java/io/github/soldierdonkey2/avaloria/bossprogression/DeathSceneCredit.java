package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Bosses that never die: at low health they are held at 1, play a death scene and are then discarded
 * (after placing their loot barrel), so no {@code LivingDeathEvent} fires. When one is discarded while its
 * state field (a public static {@link EntityDataAccessor} on the mod's entity class) holds a death-scene
 * state, its damagers are credited through {@link BossCredit#creditDamagers}. Other discards (the True
 * Azazel's cult join in state 3, the Divine Chariot spared in state 8) credit nobody. `/kill` is a normal
 * death, credited by {@link BossCredit#onLivingDeath}; its removal reason is KILLED, so it isn't counted
 * twice. See docs/features/boss-credit.md.
 */
public final class DeathSceneCredit {
    private record Scene(String field, Set<Integer> states) {}

    private static final Map<ResourceLocation, Scene> SCENES = Map.of(
            // The Divine Chariot Azazel: ATTACK_STATE 9 is the death scene.
            new ResourceLocation("netherman", "azazel"), new Scene("ATTACK_STATE", Set.of(9)),
            // The True Azazel: BOSS_STATE 100, then 101, is the death scene.
            new ResourceLocation("netherman", "azazel_human"), new Scene("BOSS_STATE", Set.of(100, 101)));

    private static final Map<Class<?>, Optional<EntityDataAccessor<?>>> ACCESSORS = new ConcurrentHashMap<>();

    private DeathSceneCredit() {}

    public static void onLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof LivingEntity boss)) return;
        if (boss.getRemovalReason() != Entity.RemovalReason.DISCARDED) return;
        Scene scene = SCENES.get(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()));
        if (scene == null) return;
        Optional<EntityDataAccessor<?>> accessor = ACCESSORS.computeIfAbsent(boss.getClass(), c -> find(c, scene.field()));
        if (accessor.isEmpty()) return;
        if (!(boss.getEntityData().get(accessor.get()) instanceof Integer state) || !scene.states().contains(state)) return;
        BossCredit.creditDamagers(boss);
    }

    private static Optional<EntityDataAccessor<?>> find(Class<?> type, String name) {
        try {
            Field field = type.getField(name);
            if (Modifier.isStatic(field.getModifiers()) && field.get(null) instanceof EntityDataAccessor<?> accessor) {
                return Optional.of(accessor);
            }
        } catch (ReflectiveOperationException ignored) {
            // fall through to the warning
        }
        Avaloria.LOGGER.warn("[BossCredit] {} has no public static EntityDataAccessor {}: its death scene credits nobody", type.getName(), name);
        return Optional.empty();
    }
}
