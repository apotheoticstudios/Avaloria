package io.github.soldierdonkey2.avaloria.villagerqol;

import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;

/**
 * Zombie villagers converted from a villager, or placed by a structure template (village
 * generation, modded villages, ruins), never despawn. Naturally spawned ones still do.
 *
 * <p>Vanilla persistence ({@code PersistenceRequired}) is not enough: letmedespawn resets that flag
 * whenever a mob picks up an item, so {@link #onAllowDespawn} denies the despawn as a backstop.
 */
public final class ZombieVillagerPersistence {
    private ZombieVillagerPersistence() {}

    /** Forge persistent data flag (under {@code ForgeData}), visible with {@code /data get}. */
    static final String KEEP = "AvaloriaKeep";

    /** Converted from a villager, or placed by a structure template. Forge saves the spawn type as {@code forge:spawn_type}. */
    static boolean shouldPersist(ZombieVillager zv) {
        if (zv.getPersistentData().getBoolean(KEEP)) {
            return true;
        }
        MobSpawnType type = zv.getSpawnType();
        return type == MobSpawnType.CONVERSION || type == MobSpawnType.STRUCTURE;
    }

    static void keep(ZombieVillager zv) {
        zv.getPersistentData().putBoolean(KEEP, true);
        zv.setPersistenceRequired();
        Avaloria.LOGGER.debug("[VillagerQoL] keeping zombie villager {} ({})", zv.getUUID(), zv.getSpawnType());
    }

    /** Villager to zombie villager (vanilla {@code Zombie.killedEntity} and any mod that fires the event). */
    public static void onConvert(LivingConversionEvent.Post event) {
        if (event.getEntity() instanceof Villager && event.getOutcome() instanceof ZombieVillager zv
                && !zv.level().isClientSide()) {
            keep(zv);
        }
    }

    /** Structure-placed ones arrive from the proto-chunk as saved entities: mark them when they join. */
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof ZombieVillager zv
                && !zv.getPersistentData().getBoolean(KEEP) && shouldPersist(zv)) {
            keep(zv);
        }
    }

    /** Backstop: fires only when the mob isn't persistent, e.g. after letmedespawn cleared the flag. */
    public static void onAllowDespawn(MobSpawnEvent.AllowDespawn event) {
        if (event.getEntity() instanceof ZombieVillager zv && shouldPersist(zv)) {
            event.setResult(Event.Result.DENY);
            zv.setPersistenceRequired();
        }
    }
}
