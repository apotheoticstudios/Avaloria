package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

/**
 * Turns the kill records the old KubeJS scripts kept in `<world>/kubejs_persistent_data.nbt`
 * (`grid_prereq_killed_<uuid>_<entity>` and `beasts_killed.<uuid>.<entity>`) into kill record
 * advancements, once per player. Ignathos is skipped (see docs/todo/ftb-quests-group-ink-arena.md).
 */
public final class KubeJsRecordMigration {
    static final String MARKER = "avaloria_kubejs_records_migrated";
    private static final String GRID_PREFIX = "grid_prereq_killed_";
    private static final ResourceLocation SKIPPED = new ResourceLocation("monsterexpansion", "ignathos");

    private static Map<UUID, Set<ResourceLocation>> records = Map.of();

    private KubeJsRecordMigration() {}

    public static void onServerStarted(ServerStartedEvent event) {
        records = Map.of();
        File file = event.getServer().getWorldPath(new LevelResource("kubejs_persistent_data.nbt")).toFile();
        if (!file.isFile()) return;
        try {
            records = parse(NbtIo.readCompressed(file));
            Avaloria.LOGGER.info("[BossProgression] Found old KubeJS kill records for {} players", records.size());
        } catch (Exception e) {
            Avaloria.LOGGER.warn("[BossProgression] Could not read {}: {}", file, e.toString());
        }
    }

    static Map<UUID, Set<ResourceLocation>> parse(CompoundTag root) {
        Map<UUID, Set<ResourceLocation>> out = new HashMap<>();
        for (String key : root.getAllKeys()) {
            // grid_prereq_killed_<36-char uuid>_<namespace:path>
            if (!key.startsWith(GRID_PREFIX) || !root.getBoolean(key)) continue;
            String rest = key.substring(GRID_PREFIX.length());
            if (rest.length() < 38 || rest.charAt(36) != '_') continue;
            add(out, rest.substring(0, 36), rest.substring(37));
        }
        CompoundTag beasts = root.getCompound("beasts_killed");
        for (String uuid : beasts.getAllKeys()) {
            if (beasts.getTagType(uuid) != Tag.TAG_COMPOUND) continue;
            for (String entity : beasts.getCompound(uuid).getAllKeys()) add(out, uuid, entity);
        }
        return out;
    }

    private static void add(Map<UUID, Set<ResourceLocation>> out, String uuid, String entity) {
        ResourceLocation id = ResourceLocation.tryParse(entity);
        if (id == null) return;
        try {
            out.computeIfAbsent(UUID.fromString(uuid), k -> new HashSet<>()).add(id);
        } catch (IllegalArgumentException ignored) {
            // not a UUID
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag forgeData = player.getPersistentData();
        CompoundTag persisted = forgeData.getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(MARKER)) return;
        int count = 0;
        for (ResourceLocation entity : records.getOrDefault(player.getUUID(), Set.of())) {
            if (entity.equals(SKIPPED)) continue;
            KillRecords.credit(player, entity);
            count++;
        }
        persisted.putBoolean(MARKER, true);
        forgeData.put(Player.PERSISTED_NBT_TAG, persisted);
        Avaloria.LOGGER.info("[BossProgression] Migrated {} old KubeJS kill records for {}", count, player.getGameProfile().getName());
    }
}
