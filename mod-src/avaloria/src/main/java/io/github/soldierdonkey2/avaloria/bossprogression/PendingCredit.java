package io.github.soldierdonkey2.avaloria.bossprogression;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Boss credit for players who were offline when the boss died: player UUID -> entity types, saved in
 * `<world>/data/avaloria_boss_credit.dat` (overworld storage) and handed out on login by {@link BossCredit}.
 */
public final class PendingCredit extends SavedData {
    static final String NAME = "avaloria_boss_credit";
    private final Map<UUID, Set<ResourceLocation>> pending = new HashMap<>();

    public static PendingCredit get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PendingCredit::load, PendingCredit::new, NAME);
    }

    static PendingCredit load(CompoundTag tag) {
        PendingCredit data = new PendingCredit();
        CompoundTag players = tag.getCompound("pending");
        for (String key : players.getAllKeys()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            for (Tag type : players.getList(key, Tag.TAG_STRING)) {
                ResourceLocation id = ResourceLocation.tryParse(type.getAsString());
                if (id != null) data.pending.computeIfAbsent(uuid, k -> new LinkedHashSet<>()).add(id);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag players = new CompoundTag();
        pending.forEach((uuid, types) -> {
            ListTag list = new ListTag();
            for (ResourceLocation type : types) list.add(StringTag.valueOf(type.toString()));
            players.put(uuid.toString(), list);
        });
        tag.put("pending", players);
        return tag;
    }

    void add(UUID player, ResourceLocation type) {
        if (pending.computeIfAbsent(player, k -> new LinkedHashSet<>()).add(type)) setDirty();
    }

    /** Removes and returns the player's pending credit. */
    Set<ResourceLocation> take(UUID player) {
        Set<ResourceLocation> types = pending.remove(player);
        if (types == null) return Set.of();
        setDirty();
        return types;
    }
}
