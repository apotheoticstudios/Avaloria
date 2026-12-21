package io.github.soldierdonkey2.avaloria.structurelimits;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.mixin.ChunkGeneratorStructureStateAccessor;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/**
 * Structure limits: keeps listed structures out of every dimension not in their `only_in` list, by removing
 * them from each level's structure sets while the level is built (see {@code mixin/ServerLevelMixin}). A set
 * whose structures are all blocked is dropped; a mixed set is rebuilt without the blocked ones. Data:
 * `data/avaloria/structure_limits.json`, read from the server's datapacks when each level is created, so a
 * change needs a restart, not `/reload`. See docs/features/structure-limits.md.
 */
public final class StructureLimits {
    public static final ResourceLocation FILE = new ResourceLocation(Avaloria.MOD_ID, "structure_limits.json");

    /** `only_in`: structure ID -> the only dimensions it may generate in. */
    public record Limits(Map<ResourceLocation, List<ResourceLocation>> onlyIn) {
        static final Limits EMPTY = new Limits(Map.of());
        static final Codec<Limits> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC.listOf())
                        .optionalFieldOf("only_in", Map.of()).forGetter(Limits::onlyIn)
        ).apply(i, Limits::new));

        boolean allows(Holder<Structure> structure, ResourceLocation dimension) {
            Optional<ResourceKey<Structure>> key = structure.unwrapKey();
            if (key.isEmpty()) return true;
            List<ResourceLocation> dims = onlyIn.get(key.get().location());
            return dims == null || dims.contains(dimension);
        }
    }

    private StructureLimits() {}

    public static void apply(MinecraftServer server, ResourceKey<Level> dimension, ChunkGeneratorStructureState state) {
        Limits limits = read(server);
        boolean first = dimension.equals(Level.OVERWORLD);
        if (first) validate(server, limits);
        if (limits.onlyIn().isEmpty()) return;

        ResourceLocation dim = dimension.location();
        List<Holder<StructureSet>> sets = state.possibleStructureSets();
        List<Holder<StructureSet>> kept = new ArrayList<>(sets.size());
        TreeSet<String> removed = new TreeSet<>();
        TreeSet<String> trimmed = new TreeSet<>();
        for (Holder<StructureSet> holder : sets) {
            StructureSet set = holder.value();
            List<StructureSet.StructureSelectionEntry> entries = set.structures().stream()
                    .filter(e -> limits.allows(e.structure(), dim)).toList();
            String name = holder.unwrapKey().map(k -> k.location().toString()).orElse(set.toString());
            if (entries.size() == set.structures().size()) {
                kept.add(holder);
            } else if (entries.isEmpty()) {
                removed.add(name);
            } else {
                kept.add(Holder.direct(new StructureSet(entries, set.placement())));
                trimmed.add(name);
            }
        }
        if (removed.isEmpty() && trimmed.isEmpty()) return;
        ((ChunkGeneratorStructureStateAccessor) state).avaloria$setPossibleStructureSets(List.copyOf(kept));
        Avaloria.LOGGER.info("[StructureLimits] {}: removed {} structure sets {}{}", dim, removed.size(), removed,
                trimmed.isEmpty() ? "" : ", trimmed " + trimmed);
    }

    /** The top pack's file wins; missing or broken means no limits. */
    static Limits read(MinecraftServer server) {
        Optional<Resource> resource = server.getResourceManager().getResource(FILE);
        if (resource.isEmpty()) return Limits.EMPTY;
        try (Reader reader = resource.get().openAsReader()) {
            JsonElement json = JsonParser.parseReader(reader);
            return Limits.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(err -> Avaloria.LOGGER.warn("[StructureLimits] Bad {}: {}", FILE, err))
                    .orElse(Limits.EMPTY);
        } catch (Exception e) {
            Avaloria.LOGGER.warn("[StructureLimits] Could not read {}: {}", FILE, e.toString());
            return Limits.EMPTY;
        }
    }

    /** Logged once per server start (when the overworld is built): rule count and IDs that match nothing. */
    private static void validate(MinecraftServer server, Limits limits) {
        Registry<Structure> structures = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        TreeSet<ResourceLocation> unknown = new TreeSet<>();
        for (ResourceLocation id : limits.onlyIn().keySet()) {
            if (!structures.containsKey(id)) unknown.add(id);
        }
        Avaloria.LOGGER.info("[StructureLimits] Loaded {} structure limits from {}", limits.onlyIn().size(), FILE);
        if (!unknown.isEmpty()) Avaloria.LOGGER.warn("[StructureLimits] Unknown structures in {}: {}", FILE, unknown);
    }
}
