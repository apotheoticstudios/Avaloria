package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Boss credit: every player who damaged a tracked boss is credited when it dies. Tracked bosses are the
 * entity types with a kill record advancement ({@link KillRecords}) plus the keys of `direct_awards` in
 * `data/avaloria/boss_credit.json`. Damage counts through projectiles, owned entities (pets, tamed
 * dragons) and mounts. Offline players are credited when they next log in ({@link PendingCredit}).
 * A tamed boss credits nobody. See docs/features/boss-credit.md.
 */
public final class BossCredit {
    /** ForgeData key on the boss: list of int-array UUIDs of the players who damaged it. */
    public static final String DAMAGERS = "AvaloriaDamagers";
    private static final int MAX_RESOLVE_STEPS = 4;

    private BossCredit() {}

    static boolean tracked(LivingEntity entity) {
        ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (type == null || entity.getServer() == null) return false;
        return KillRecords.recordedTypes(entity.getServer()).contains(type) || BossData.credit().directAwards().containsKey(type);
    }

    /** A tamed boss (any owner) neither records damage nor credits anyone. */
    static boolean tamed(LivingEntity entity) {
        return entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null;
    }

    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity boss = event.getEntity();
        if (boss.level().isClientSide() || event.getAmount() <= 0 || tamed(boss) || !tracked(boss)) return;
        Entity source = event.getSource().getEntity() != null ? event.getSource().getEntity() : event.getSource().getDirectEntity();
        UUID player = resolve(source);
        if (player != null) addDamager(boss, player);
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;
        Entity source = event.getSource().getEntity() != null ? event.getSource().getEntity() : event.getSource().getDirectEntity();
        UUID killer = resolve(source);
        if (killer != null) addDamager(dead, killer);
        creditDamagers(dead);
    }

    /**
     * Credits everyone recorded as having damaged this boss (plus its kill credit, or for a beast pit summon
     * with no damager its summoner). Call it for a tracked boss removed without a death event.
     */
    public static void creditDamagers(LivingEntity dead) {
        MinecraftServer server = dead.getServer();
        ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
        if (server == null || type == null || tamed(dead) || !tracked(dead)) return;
        Set<UUID> credited = new LinkedHashSet<>(damagers(dead));
        UUID lastHurt = resolve(dead.getKillCredit());
        if (lastHurt != null) credited.add(lastHurt);
        CompoundTag data = dead.getPersistentData();
        if (credited.isEmpty() && data.getBoolean(KillRecords.BEAST_SUMMON)) {
            try {
                credited.add(UUID.fromString(data.getString(KillRecords.SUMMONER_UUID)));
            } catch (IllegalArgumentException ignored) {
                // no summoner recorded
            }
        }
        int pending = 0;
        for (UUID uuid : credited) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) {
                award(player, type);
            } else {
                PendingCredit.get(server).add(uuid, type);
                pending++;
            }
        }
        dead.getPersistentData().remove(DAMAGERS);
        if (!credited.isEmpty()) {
            Avaloria.LOGGER.info("[BossCredit] {} died: credited {} players ({} pending)", type, credited.size(), pending);
        }
    }

    /** Fires the kill record trigger and grants the type's direct awards. */
    static void award(ServerPlayer player, ResourceLocation type) {
        KillRecords.credit(player, type);
        for (ResourceLocation id : BossData.credit().directAwards().getOrDefault(type, List.of())) {
            Advancement advancement = player.server.getAdvancements().getAdvancement(id);
            if (advancement == null) {
                Avaloria.LOGGER.warn("[BossCredit] direct award {} for {} is not an advancement", id, type);
                continue;
            }
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
            for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Set<ResourceLocation> types = PendingCredit.get(player.server).take(player.getUUID());
        for (ResourceLocation type : types) award(player, type);
        if (!types.isEmpty()) {
            Avaloria.LOGGER.info("[BossCredit] Gave {} pending boss credits to {}: {}", types.size(), player.getGameProfile().getName(), types);
        }
    }

    /**
     * The player behind a damaging entity: a player itself, the owner of an owned entity (pet, tamed dragon,
     * horse; online or not), the player controlling a mount, or the owner of a projectile or other traceable
     * entity, followed up to {@link #MAX_RESOLVE_STEPS} times. Fake players count as nobody.
     */
    static UUID resolve(Entity entity) {
        for (int step = 0; entity != null && step < MAX_RESOLVE_STEPS; step++) {
            if (entity instanceof Player player) return player instanceof FakePlayer ? null : player.getUUID();
            if (entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
                Entity owner = ownable.getOwner();
                if (owner == null) return ownable.getOwnerUUID();
                entity = owner;
                continue;
            }
            if (entity.getControllingPassenger() instanceof Player rider) {
                entity = rider;
                continue;
            }
            entity = entity instanceof TraceableEntity traceable ? traceable.getOwner() : null;
        }
        return null;
    }

    static Set<UUID> damagers(LivingEntity boss) {
        Set<UUID> out = new HashSet<>();
        for (Tag tag : boss.getPersistentData().getList(DAMAGERS, Tag.TAG_INT_ARRAY)) {
            try {
                out.add(NbtUtils.loadUUID(tag));
            } catch (IllegalArgumentException ignored) {
                // malformed entry
            }
        }
        return out;
    }

    static void addDamager(LivingEntity boss, UUID player) {
        CompoundTag data = boss.getPersistentData();
        ListTag list = data.getList(DAMAGERS, Tag.TAG_INT_ARRAY);
        Tag entry = NbtUtils.createUUID(player);
        if (list.contains(entry)) return;
        list.add(entry);
        data.put(DAMAGERS, list);
    }
}
