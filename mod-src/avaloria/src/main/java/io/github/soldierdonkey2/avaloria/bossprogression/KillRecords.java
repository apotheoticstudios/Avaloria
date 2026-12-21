package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;

/**
 * Kill records: hidden advancements whose criterion is {@link BossKilledTrigger}. Who gets credit is
 * decided in {@link BossCredit}.
 */
public final class KillRecords {
    // ForgeData keys shared with the old KubeJS scripts, so summoned beasts in old worlds keep working.
    public static final String BEAST_SUMMON = "IsBeastSummon";
    public static final String BEAST_MOB_ID = "BeastMobId";
    public static final String SUMMONER_UUID = "SummonerUUID";

    private static ServerAdvancementManager indexedFor;
    private static Map<ResourceLocation, List<Advancement>> index = Map.of();

    private KillRecords() {}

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

    /** Entity types that have a kill record advancement. */
    public static Set<ResourceLocation> recordedTypes(MinecraftServer server) {
        return index(server).keySet();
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
