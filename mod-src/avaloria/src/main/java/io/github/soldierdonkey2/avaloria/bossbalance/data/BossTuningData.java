package io.github.soldierdonkey2.avaloria.bossbalance.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.HashMap;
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
        Avaloria.LOGGER.info("[BossBalance] Loaded {} boss_tuning files for {} entities", files.size(), map.size());
        afterReload.run();
    }
}
