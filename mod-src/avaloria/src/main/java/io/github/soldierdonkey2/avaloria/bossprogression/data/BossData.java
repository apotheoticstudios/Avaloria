package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import io.github.soldierdonkey2.avaloria.Avaloria;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;

/**
 * Boss progression data from the datapacks (`datapacks/avaloria_core/data/avaloria/`), re-read on
 * `/reload`. See docs/features/boss-progression.md.
 */
public final class BossData {
    private static volatile List<Ambush> ambushes = List.of();
    private static volatile List<BeastSummon> beastSummons = List.of();
    private static volatile BossRestrictions restrictions = BossRestrictions.EMPTY;
    private static volatile Derived derived = Derived.of(BossRestrictions.EMPTY, List.of());
    private static volatile AmbushSettings settings = AmbushSettings.DEFAULT;
    private static volatile BossCreditSettings credit = BossCreditSettings.EMPTY;

    /** Lookups computed once per reload. */
    public record Derived(Set<ResourceLocation> banned, Set<ResourceLocation> ritualOnly, Set<ResourceLocation> ambushBosses,
                          Set<ResourceLocation> rares, Map<ResourceLocation, ResourceLocation> normalToRare) {
        static Derived of(BossRestrictions r, List<Ambush> ambushes) {
            Set<ResourceLocation> grid = new HashSet<>();
            for (Ambush a : ambushes) grid.add(a.boss());
            Set<ResourceLocation> rares = new HashSet<>();
            Map<ResourceLocation, ResourceLocation> normalToRare = new HashMap<>();
            for (BossRestrictions.Variant v : r.variants()) {
                rares.add(v.rare());
                for (ResourceLocation n : v.normal()) normalToRare.put(n, v.rare());
            }
            return new Derived(Set.copyOf(r.banned()), Set.copyOf(r.ritualOnly()), Set.copyOf(grid), Set.copyOf(rares), Map.copyOf(normalToRare));
        }
    }

    private BossData() {}

    public static List<Ambush> ambushes() { return ambushes; }
    public static List<BeastSummon> beastSummons() { return beastSummons; }
    public static BossRestrictions restrictions() { return restrictions; }
    public static Derived derived() { return derived; }
    public static AmbushSettings settings() { return settings; }
    public static BossCreditSettings credit() { return credit; }

    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new EntryLoader<>("ambushes", Ambush.CODEC, list -> {
            ambushes = list;
            derived = Derived.of(restrictions, list);
        }));
        event.addListener(new EntryLoader<>("beast_summons", BeastSummon.CODEC, list -> beastSummons = list));
        event.addListener(new SingleFileLoader<>("boss_restrictions.json", BossRestrictions.CODEC, BossRestrictions.EMPTY, r -> {
            restrictions = r;
            derived = Derived.of(r, ambushes);
        }));
        event.addListener(new SingleFileLoader<>("ambush_settings.json", AmbushSettings.CODEC, AmbushSettings.DEFAULT, s -> settings = s));
        event.addListener(new SingleFileLoader<>("boss_credit.json", BossCreditSettings.CODEC, BossCreditSettings.EMPTY, c -> credit = c));
    }

    /** One JSON file per entry in `data/<ns>/<folder>/`; entries sorted by file ID. */
    private static final class EntryLoader<T> extends SimpleJsonResourceReloadListener {
        private final String folder;
        private final Codec<T> codec;
        private final Consumer<List<T>> sink;

        EntryLoader(String folder, Codec<T> codec, Consumer<List<T>> sink) {
            super(new com.google.gson.Gson(), folder);
            this.folder = folder;
            this.codec = codec;
            this.sink = sink;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            List<T> list = new ArrayList<>();
            for (Map.Entry<ResourceLocation, JsonElement> e : new TreeMap<>(files).entrySet()) {
                codec.parse(JsonOps.INSTANCE, e.getValue())
                        .resultOrPartial(err -> Avaloria.LOGGER.warn("[BossProgression] Skipping {} {}: {}", folder, e.getKey(), err))
                        .ifPresent(list::add);
            }
            sink.accept(List.copyOf(list));
            Avaloria.LOGGER.info("[BossProgression] Loaded {} {}", list.size(), folder);
        }
    }

    /** A single file `data/avaloria/<name>`; the top pack wins. Missing or broken: defaults. */
    private static final class SingleFileLoader<T> extends SimplePreparableReloadListener<Optional<JsonElement>> {
        private final ResourceLocation location;
        private final Codec<T> codec;
        private final T fallback;
        private final Consumer<T> sink;

        SingleFileLoader(String name, Codec<T> codec, T fallback, Consumer<T> sink) {
            this.location = new ResourceLocation(Avaloria.MOD_ID, name);
            this.codec = codec;
            this.fallback = fallback;
            this.sink = sink;
        }

        @Override
        protected Optional<JsonElement> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Optional<Resource> resource = manager.getResource(location);
            if (resource.isEmpty()) return Optional.empty();
            try (Reader reader = resource.get().openAsReader()) {
                return Optional.of(JsonParser.parseReader(reader));
            } catch (Exception e) {
                Avaloria.LOGGER.warn("[BossProgression] Could not read {}: {}", location, e.toString());
                return Optional.empty();
            }
        }

        @Override
        protected void apply(Optional<JsonElement> json, ResourceManager manager, ProfilerFiller profiler) {
            if (json.isEmpty()) {
                Avaloria.LOGGER.warn("[BossProgression] {} missing, using defaults", location);
                sink.accept(fallback);
                return;
            }
            sink.accept(codec.parse(JsonOps.INSTANCE, json.get())
                    .resultOrPartial(err -> Avaloria.LOGGER.warn("[BossProgression] Bad {}: {}", location, err))
                    .orElse(fallback));
            Avaloria.LOGGER.info("[BossProgression] Loaded {}", location);
        }
    }
}
