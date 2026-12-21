package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BossRestrictions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Keeps bosses from spawning on their own. Spawn eggs and /summon of ambush, ritual-only and rare
 * Luminous bosses get the {@link #ALLOW} flag; everything else is cancelled, except normal Luminous
 * variants near a player who has killed their rare variant. Entities loaded from disk are left alone.
 */
public final class SpawnFilter {
    /** ForgeData flag (shared with the old KubeJS scripts): this entity may join the level. */
    public static final String ALLOW = "allow_boss_spawn";

    private SpawnFilter() {}

    private static ResourceLocation typeOf(Entity entity) {
        return ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
    }

    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getLevel().isClientSide()) return;
        ResourceLocation type = typeOf(event.getEntity());
        BossData.Derived data = BossData.derived();
        boolean guarded = data.ambushBosses().contains(type) || data.ritualOnly().contains(type) || data.rares().contains(type);
        if (!guarded || event.getEntity().getPersistentData().getBoolean(ALLOW)) return;

        MobSpawnType spawnType = event.getSpawnType();
        if (spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.COMMAND) {
            event.getEntity().getPersistentData().putBoolean(ALLOW, true);
            Avaloria.LOGGER.info("[BossProgression] Allowed {} from {}", type, spawnType);
            return;
        }
        // Cancel before multipart mobs initialise; the join check below catches spawners that skip this event.
        event.setSpawnCancelled(true);
    }

    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        Entity entity = event.getEntity();
        ResourceLocation type = typeOf(entity);
        BossData.Derived data = BossData.derived();
        ResourceLocation rareOfNormal = data.normalToRare().get(type);
        boolean blocked = data.banned().contains(type) || data.ritualOnly().contains(type)
                || data.ambushBosses().contains(type) || data.rares().contains(type);
        if (!blocked && rareOfNormal == null) return;
        if (entity.getPersistentData().getBoolean(ALLOW)) return;

        if (blocked) {
            Avaloria.LOGGER.debug("[BossProgression] Blocked natural spawn of {}", type);
            event.setCanceled(true);
        } else if (!variantUnlocked((ServerLevel) event.getLevel(), entity, rareOfNormal)) {
            Avaloria.LOGGER.debug("[BossProgression] Blocked {}: no nearby player has killed {}", type, rareOfNormal);
            event.setCanceled(true);
        }
    }

    /** A player within the unlock range has the rare variant's kill record. */
    static boolean variantUnlocked(ServerLevel level, Entity entity, ResourceLocation rare) {
        BossRestrictions.UnlockRange range = BossData.restrictions().unlockRange();
        for (ServerPlayer player : level.players()) {
            if (Math.abs(player.getX() - entity.getX()) <= range.horizontal()
                    && Math.abs(player.getY() - entity.getY()) <= range.vertical()
                    && Math.abs(player.getZ() - entity.getZ()) <= range.horizontal()
                    && KillRecords.hasKilled(player, rare)) {
                return true;
            }
        }
        return false;
    }
}
