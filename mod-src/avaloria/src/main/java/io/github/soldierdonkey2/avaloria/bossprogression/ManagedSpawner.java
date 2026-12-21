package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.registries.ForgeRegistries;

/** Spawns a boss past the {@link SpawnFilter} (was KubeJS {@code global.spawnCustomBoss}). */
public final class ManagedSpawner {
    private ManagedSpawner() {}

    /** Returns the entity once it is in the level, or null if it couldn't be created, initialised or added. */
    @SuppressWarnings("deprecation")
    public static Entity spawn(ServerLevel level, ResourceLocation id, double x, double y, double z) {
        Avaloria.LOGGER.info("[BossProgression] Spawning managed boss {} at [{}, {}, {}]", id, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id) : null;
        Entity entity = type == null ? null : type.create(level);
        if (entity == null) {
            Avaloria.LOGGER.error("[BossProgression] Could not create {}", id);
            return null;
        }
        entity.moveTo(x, y, z, entity.getYRot(), entity.getXRot());
        entity.getPersistentData().putBoolean(SpawnFilter.ALLOW, true);
        // Modded mobs such as Skyvern build their body parts and combat data here.
        if (entity instanceof Mob mob) {
            try {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null, null);
            } catch (Exception e) {
                Avaloria.LOGGER.error("[BossProgression] Failed to initialise {}", id, e);
                return null;
            }
        }
        if (level.addFreshEntity(entity)) return entity;
        Avaloria.LOGGER.error("[BossProgression] Could not add {} to the level", id);
        return null;
    }
}
