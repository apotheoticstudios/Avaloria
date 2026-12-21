package io.github.soldierdonkey2.avaloria.bossbalance.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossbalance.DamageTuner;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.damagesource.DamageSource;
import java.util.Map;
import java.util.TreeMap;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Loads {@code data/<ns>/boss_tuning/*.json} (one file per boss, see {@link BossTuning}), re-read on
 * {@code /reload}. Indexed by entity type. See docs/features/boss-balance.md.
 */
public final class BossTuningData extends SimpleJsonResourceReloadListener {
    private static volatile Map<EntityType<?>, BossTuning> byType = Map.of();
    private static volatile Map<EntityType<?>, Set<EntityType<?>>> byDirect = Map.of();
    private static volatile List<Map.Entry<String, Set<EntityType<?>>>> noEntityRules = List.of();
    private static volatile Runnable afterReload = () -> {};

    private BossTuningData() {
        super(new Gson(), "boss_tuning");
    }

    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new BossTuningData());
    }

    /** Runs after every load (used to re-apply stats to loaded bosses). */
    public static void setAfterReload(Runnable hook) {
        afterReload = hook;
    }

    @Nullable
    public static BossTuning get(EntityType<?> type) {
        return byType.get(type);
    }

    public static Map<EntityType<?>, BossTuning> all() {
        return byType;
    }

    /** Boss types whose file has a rule naming this summon or projectile type in {@code direct}. */
    public static Set<EntityType<?>> bossesWithDirect(EntityType<?> direct) {
        return byDirect.getOrDefault(direct, Set.of());
    }

    /** Boss types whose file has a {@code no_entity} rule whose {@code type} matches this source. */
    public static Set<EntityType<?>> bossesWithNoEntityRule(DamageSource source) {
        Set<EntityType<?>> out = new HashSet<>();
        for (Map.Entry<String, Set<EntityType<?>>> e : noEntityRules) {
            if (DamageTuner.typeMatches(source, e.getKey())) out.addAll(e.getValue());
        }
        return out;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<EntityType<?>, BossTuning> map = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> e : new TreeMap<>(files).entrySet()) {
            BossTuning tuning = BossTuning.CODEC.parse(JsonOps.INSTANCE, e.getValue())
                    .resultOrPartial(err -> Avaloria.LOGGER.warn("[BossBalance] Skipping boss_tuning {}: {}", e.getKey(), err))
                    .map(t -> t.withFile(e.getKey()))
                    .orElse(null);
            if (tuning == null) continue;
            for (ResourceLocation id : tuning.entities()) {
                if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                    if (ModList.get() == null || ModList.get().isLoaded(id.getNamespace())) {
                        Avaloria.LOGGER.warn("[BossBalance] Unknown entity {} in boss_tuning {}", id, e.getKey());
                    }
                    continue;
                }
                EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
                BossTuning old = map.put(type, tuning);
                if (old != null) {
                    Avaloria.LOGGER.warn("[BossBalance] {} is in boss_tuning {} and {}; using {}", id, old.file(), e.getKey(), e.getKey());
                }
            }
        }
        byType = Map.copyOf(map);
        Map<EntityType<?>, Set<EntityType<?>>> direct = new HashMap<>();
        Map<String, Set<EntityType<?>>> noEntity = new HashMap<>();
        for (Map.Entry<EntityType<?>, BossTuning> e : map.entrySet()) {
            for (AttackRule rule : e.getValue().attacks()) {
                rule.direct().ifPresent(id -> {
                    if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                        direct.computeIfAbsent(ForgeRegistries.ENTITY_TYPES.getValue(id), k -> new HashSet<>()).add(e.getKey());
                    } else if (ModList.get() == null || ModList.get().isLoaded(id.getNamespace())) {
                        Avaloria.LOGGER.warn("[BossBalance] Unknown direct entity {} in boss_tuning {}", id, e.getValue().file());
                    }
                });
                if (rule.noEntity() && rule.type().isPresent()) {
                    noEntity.computeIfAbsent(rule.type().get(), k -> new HashSet<>()).add(e.getKey());
                }
            }
        }
        byDirect = Map.copyOf(direct);
        noEntityRules = List.copyOf(noEntity.entrySet());
        DamageTuner.clearLog();
        Avaloria.LOGGER.info("[BossBalance] Loaded {} boss_tuning files for {} entities", files.size(), map.size());
        afterReload.run();
    }
}
