package io.github.soldierdonkey2.avaloria.dimensionlocks;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Dimension locks: refuses travel into a locked dimension (portal, `/tp`, Waystones: anything that fires
 * {@link EntityTravelToDimensionEvent}) for players without the lock's advancements; creative and spectator
 * players are exempt. Travel out of a dimension is never checked. Locks come from `data/<ns>/dimension_locks/`. See docs/features/dimension-locks.md.
 */
public final class DimensionLocks {
    /** Minimum ticks between two refusal messages to one player (a portal re-fires every 10 ticks). */
    static final int FEEDBACK_COOLDOWN_TICKS = 60;

    private static volatile Map<ResourceLocation, DimensionLock> locks = Map.of();
    private static final Map<UUID, Long> lastFeedback = new HashMap<>();

    private DimensionLocks() {}

    public static void register() {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(DimensionLocks::onAddReloadListeners);
        bus.addListener(DimensionLocks::onTravel);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> lastFeedback.remove(event.getEntity().getUUID()));
    }

    static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new Loader());
    }

    static void onTravel(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        DimensionLock lock = locks.get(event.getDimension().location());
        if (lock == null) return;
        // A vehicle carries its passengers along, so check every player riding it too.
        boolean refused = false;
        for (Entity e : entity.getSelfAndPassengers().toList()) {
            if (e instanceof ServerPlayer player && !allowed(player, lock)) {
                refused = true;
                feedback(player, lock);
            }
        }
        if (refused) event.setCanceled(true);
    }

    /** Creative and spectator players are never blocked; everyone else needs the lock's requirements. */
    static boolean allowed(ServerPlayer player, DimensionLock lock) {
        if (player.isCreative() || player.isSpectator()) return true;
        return lock.requirements().test(player);
    }

    private static void feedback(ServerPlayer player, DimensionLock lock) {
        long now = player.server.getTickCount();
        Long last = lastFeedback.get(player.getUUID());
        if (last != null && now - last < FEEDBACK_COOLDOWN_TICKS && now >= last) return;
        lastFeedback.put(player.getUUID(), now);
        Component title = Component.literal(lock.title()).withStyle(ChatFormatting.DARK_PURPLE);
        Component message = Component.literal(lock.message()).withStyle(ChatFormatting.RED);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(message));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
        player.sendSystemMessage(Component.empty().append(title.copy().withStyle(ChatFormatting.BOLD)).append(" ").append(message));
    }

    /** `data/<ns>/dimension_locks/*.json`; for two files naming one dimension, the later file ID wins. */
    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(new Gson(), "dimension_locks");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, DimensionLock> map = new HashMap<>();
            for (Map.Entry<ResourceLocation, JsonElement> e : new TreeMap<>(files).entrySet()) {
                DimensionLock.CODEC.parse(JsonOps.INSTANCE, e.getValue())
                        .resultOrPartial(err -> Avaloria.LOGGER.warn("[DimensionLocks] Skipping {}: {}", e.getKey(), err))
                        .ifPresent(lock -> {
                            if (lock.requirements().isEmpty()) {
                                Avaloria.LOGGER.warn("[DimensionLocks] {} has no requires or requires_any; it locks nothing", e.getKey());
                            }
                            map.put(lock.dimension(), lock);
                        });
            }
            locks = Map.copyOf(map);
            Avaloria.LOGGER.info("[DimensionLocks] Loaded {} dimension locks: {}", map.size(), map.keySet());
        }
    }
}
