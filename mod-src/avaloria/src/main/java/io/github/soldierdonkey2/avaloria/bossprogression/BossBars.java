package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/**
 * Health bars for ambush bosses and beast pit summons. Not saved: bars are re-attached from the
 * entity's ForgeData when it loads, and dropped when it dies or unloads.
 */
public final class BossBars {
    // ForgeData keys shared with the old KubeJS scripts.
    public static final String AMBUSH_BOSS = "IsGridAmbushBoss";
    public static final String AMBUSH_BAR_ID = "GridBossBarId";
    public static final String AMBUSH_BAR_COLOR = "GridBossBarColor";
    public static final String AMBUSH_BAR_NAME = "GridBossBarName";
    /** Players within this many blocks see a beast pit summon's bar (constant, as in beast_summoning.js). */
    public static final double BEAST_BAR_RANGE = 60;

    private record Tracked(ResourceKey<Level> dimension, ServerBossEvent bar, double range) {}

    private static final Map<UUID, Tracked> BARS = new HashMap<>();

    private BossBars() {}

    /** Bar title used by the scripts: the entity path in capitals, `_` as spaces. */
    public static String displayName(ResourceLocation id) {
        return id.getPath().replace('_', ' ').toUpperCase(Locale.ROOT);
    }

    public static void attach(Entity entity, String name, BossEvent.BossBarColor color, double range) {
        detach(entity.getUUID());
        ServerBossEvent bar = new ServerBossEvent(Component.literal(name), color, BossEvent.BossBarOverlay.PROGRESS);
        BARS.put(entity.getUUID(), new Tracked(entity.level().dimension(), bar, range));
        update(entity, BARS.get(entity.getUUID()));
    }

    public static void detach(UUID entity) {
        Tracked tracked = BARS.remove(entity);
        if (tracked != null) tracked.bar.removeAllPlayers();
    }

    /** Re-attaches the bar of an ambush boss or beast pit summon (including Ignivorus) loaded from disk. */
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk()) return;
        Entity entity = event.getEntity();
        CompoundTag data = entity.getPersistentData();
        if (data.getBoolean(AMBUSH_BOSS)) {
            BossEvent.BossBarColor color = BossEvent.BossBarColor.byName(data.getString(AMBUSH_BAR_COLOR));
            attach(entity, data.getString(AMBUSH_BAR_NAME), color, BossData.settings().bossBarRange());
        } else if (data.getBoolean(KillRecords.BEAST_SUMMON)) {
            ResourceLocation id = ResourceLocation.tryParse(data.getString(KillRecords.BEAST_MOB_ID));
            if (id != null) attach(entity, displayName(id), BossEvent.BossBarColor.RED, BEAST_BAR_RANGE);
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()) detach(event.getEntity().getUUID());
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 10 != 0 || BARS.isEmpty()) return;
        MinecraftServer server = event.getServer();
        List<UUID> gone = new ArrayList<>();
        for (Map.Entry<UUID, Tracked> e : BARS.entrySet()) {
            ServerLevel level = server.getLevel(e.getValue().dimension);
            Entity entity = level == null ? null : level.getEntity(e.getKey());
            if (entity == null || entity.isRemoved() || !entity.isAlive()) gone.add(e.getKey());
            else update(entity, e.getValue());
        }
        gone.forEach(BossBars::detach);
    }

    private static void update(Entity entity, Tracked tracked) {
        if (entity instanceof LivingEntity living) {
            float max = (float) Math.ceil(living.getMaxHealth());
            tracked.bar.setProgress(max <= 0 ? 0 : Math.min(1, (float) Math.ceil(Math.max(0, living.getHealth())) / max));
        }
        double rangeSqr = tracked.range * tracked.range;
        for (ServerPlayer player : entity.getServer().getPlayerList().getPlayers()) {
            if (player.level() == entity.level() && player.distanceToSqr(entity) <= rangeSqr) tracked.bar.addPlayer(player);
            else tracked.bar.removePlayer(player);
        }
    }

    /** Removes the `/bossbar` custom bars the scripts saved in level.dat. */
    public static void onServerStarted(ServerStartedEvent event) {
        CustomBossEvents events = event.getServer().getCustomBossEvents();
        for (CustomBossEvent bar : new ArrayList<>(events.getEvents())) {
            String path = bar.getTextId().getPath();
            if (path.startsWith("grid_bar_") || path.startsWith("ambush_warn_") || path.startsWith("beast_bar_")) {
                bar.removeAllPlayers();
                events.remove(bar);
            }
        }
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        BARS.values().forEach(t -> t.bar.removeAllPlayers());
        BARS.clear();
    }
}
