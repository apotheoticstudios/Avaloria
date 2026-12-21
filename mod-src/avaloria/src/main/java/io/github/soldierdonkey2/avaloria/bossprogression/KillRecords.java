package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Kill records: hidden advancements whose criterion is {@link BossKilledTrigger}. All kill credit is
 * decided in {@link #creditedPlayer}; change who gets credit there.
 */
public final class KillRecords {
    // ForgeData keys shared with the old KubeJS scripts, so summoned beasts in old worlds keep working.
    public static final String BEAST_SUMMON = "IsBeastSummon";
    public static final String BEAST_MOB_ID = "BeastMobId";
    public static final String SUMMONER_UUID = "SummonerUUID";

    private static ServerAdvancementManager indexedFor;
    private static Map<ResourceLocation, List<Advancement>> index = Map.of();

    private KillRecords() {}

    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;
        ServerPlayer player = creditedPlayer(dead, event.getSource());
        if (player == null) return;
        ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
        if (type == null) return;
        credit(player, type);
    }

    /**
     * The killing player; for a beast pit summon killed by anything else, its summoner if online.
     * Mirrors boss_filter.js (grid_prereq_killed_*) and beast_summoning.js (beasts_killed).
     */
    static ServerPlayer creditedPlayer(LivingEntity dead, DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer player) return player;
        CompoundTag data = dead.getPersistentData();
        if (data.getBoolean(BEAST_SUMMON) && dead.getServer() != null) {
            try {
                return dead.getServer().getPlayerList().getPlayer(UUID.fromString(data.getString(SUMMONER_UUID)));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    public static void credit(ServerPlayer player, ResourceLocation entity) {
        if (BossKilledTrigger.INSTANCE != null) BossKilledTrigger.INSTANCE.trigger(player, entity);
    }

    /** True if the player has any kill record advancement for this entity type. */
    public static boolean hasKilled(ServerPlayer player, ResourceLocation entity) {
        for (Advancement advancement : index(player.server).getOrDefault(entity, List.of())) {
            if (player.getAdvancements().getOrStartProgress(advancement).isDone()) return true;
        }
        return false;
    }

    public static boolean hasAdvancement(ServerPlayer player, ResourceLocation id) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /** Entity type -> the kill record advancements that track it; rebuilt after each reload. */
    private static synchronized Map<ResourceLocation, List<Advancement>> index(MinecraftServer server) {
        ServerAdvancementManager manager = server.getAdvancements();
        if (manager != indexedFor) {
            Map<ResourceLocation, List<Advancement>> map = new HashMap<>();
            for (Advancement advancement : manager.getAllAdvancements()) {
                for (Criterion criterion : advancement.getCriteria().values()) {
                    if (criterion.getTrigger() instanceof BossKilledTrigger.Instance instance) {
                        map.computeIfAbsent(instance.entity(), k -> new ArrayList<>()).add(advancement);
                    }
                }
            }
            index = map;
            indexedFor = manager;
            Avaloria.LOGGER.info("[BossProgression] {} entity types have kill records", map.size());
        }
        return index;
    }
}
