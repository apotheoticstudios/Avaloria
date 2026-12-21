package io.github.soldierdonkey2.avaloria.bossguidance;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.JsonOps;
import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossprogression.TickScheduler;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Boss guidance: {@code /avaloria guidance <player> <id> [force]} (run by invisible FTB Quests command rewards)
 * shows a title, subtitle, sound and chat copy telling the player what to do next. It fires after
 * {@code delay_ticks}, only once the guidance's requirements are met, once per player, and never during the
 * Ignivorus ending. {@code /avaloria guidance <player> reset} forgets what a player has seen.
 * See docs/features/boss-guidance.md.
 */
public final class BossGuidance {
    /** List of guidance IDs already shown, in the player's ForgeData.PlayerPersisted (kept across death). */
    static final String SEEN = "avaloria:boss_guidance_seen";
    /** Entity NBT key KubeJS saves its {@code persistentData} under. */
    static final String KUBEJS_DATA = "KubeJSPersistentData";
    /** Set by kubejs/server_scripts/boss_progression/ending.js while the ending credits are pending. */
    static final String CREDITS_PENDING = "fantasiaEndingCreditsPending";

    private static volatile Map<ResourceLocation, Guidance> entries = Map.of();

    private BossGuidance() {}

    public static void register() {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener((AddReloadListenerEvent event) -> event.addListener(new Loader()));
        bus.addListener(BossGuidance::onRegisterCommands);
    }

    static void onRegisterCommands(RegisterCommandsEvent event) {
        SuggestionProvider<CommandSourceStack> ids = (ctx, builder) -> SharedSuggestionProvider.suggestResource(entries.keySet(), builder);
        // Merges into the `avaloria` root from BossCommands (same permission level).
        event.getDispatcher().register(Commands.literal("avaloria")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("guidance")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("reset")
                                        .executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))
                                .then(Commands.argument("id", ResourceLocationArgument.id()).suggests(ids)
                                        .executes(ctx -> run(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"),
                                                ResourceLocationArgument.getId(ctx, "id"), false))
                                        .then(Commands.literal("force")
                                                .executes(ctx -> run(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"),
                                                        ResourceLocationArgument.getId(ctx, "id"), true)))))));
    }

    /** Schedules the popup. {@code force} (testing): shows it now, ignoring requirements, once and the ending guard; doesn't mark it seen. */
    static int run(CommandSourceStack source, ServerPlayer player, ResourceLocation id, boolean force) {
        Guidance guidance = entries.get(id);
        if (guidance == null) {
            source.sendFailure(Component.literal("Unknown boss guidance " + id));
            return 0;
        }
        String name = player.getGameProfile().getName();
        if (force) {
            show(player, id, guidance);
            source.sendSuccess(() -> Component.literal("Boss guidance " + id + " shown to " + name), false);
            return 1;
        }
        MinecraftServer server = player.server;
        UUID uuid = player.getUUID();
        TickScheduler.schedule(guidance.delayTicks(), () -> fire(server, uuid, id));
        Avaloria.LOGGER.info("[BossGuidance] Queued {} for {} in {} ticks", id, name, guidance.delayTicks());
        source.sendSuccess(() -> Component.literal("Boss guidance " + id + " queued for " + name), false);
        return 1;
    }

    /** Checks at fire time, not claim time, so boss credit given on login has landed first. A skipped popup isn't marked seen. */
    static void fire(MinecraftServer server, UUID uuid, ResourceLocation id) {
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        Guidance guidance = entries.get(id);
        if (player == null || guidance == null) return;
        String name = player.getGameProfile().getName();
        if (guidance.once() && seen(player).contains(id.toString())) {
            Avaloria.LOGGER.info("[BossGuidance] {} skipped for {}: already seen", id, name);
            return;
        }
        if (!guidance.requirements().test(player)) {
            Avaloria.LOGGER.info("[BossGuidance] {} skipped for {}: requirements not met", id, name);
            return;
        }
        if (endingActive(player)) {
            Avaloria.LOGGER.info("[BossGuidance] {} skipped for {}: ending in progress", id, name);
            return;
        }
        show(player, id, guidance);
        if (guidance.once()) markSeen(player, id);
    }

    static void show(ServerPlayer player, ResourceLocation id, Guidance guidance) {
        Component title = Component.literal(guidance.title()).withStyle(ChatFormatting.GOLD);
        Component subtitle = Component.literal(guidance.subtitle()).withStyle(ChatFormatting.YELLOW);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(guidance.sound());
        if (sound != null) player.playNotifySound(sound, SoundSource.MASTER, 1.0F, 1.0F);
        player.sendSystemMessage(Component.empty()
                .append(title.copy().withStyle(ChatFormatting.BOLD))
                .append(" ")
                .append(Component.literal(guidance.chatText()).withStyle(ChatFormatting.YELLOW)));
        Avaloria.LOGGER.info("[BossGuidance] Showed {} to {}: {} / {}", id, player.getGameProfile().getName(),
                guidance.title(), guidance.subtitle());
    }

    /** The Ignivorus ritual (ending.js gives hidden Levitation II) or ending credits pending (a KubeJS persistent data flag). */
    static boolean endingActive(ServerPlayer player) {
        MobEffectInstance levitation = player.getEffect(MobEffects.LEVITATION);
        if (levitation != null && levitation.getAmplifier() == 1 && !levitation.isVisible()) return true;
        return player.saveWithoutId(new CompoundTag()).getCompound(KUBEJS_DATA).getBoolean(CREDITS_PENDING);
    }

    private static CompoundTag persisted(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    static Set<String> seen(ServerPlayer player) {
        Set<String> ids = new HashSet<>();
        ListTag list = persisted(player).getList(SEEN, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) ids.add(list.getString(i));
        return ids;
    }

    static void markSeen(ServerPlayer player, ResourceLocation id) {
        CompoundTag persisted = persisted(player);
        ListTag list = persisted.getList(SEEN, Tag.TAG_STRING);
        list.add(StringTag.valueOf(id.toString()));
        persisted.put(SEEN, list);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    static int reset(CommandSourceStack source, ServerPlayer player) {
        CompoundTag persisted = persisted(player);
        persisted.remove(SEEN);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        String name = player.getGameProfile().getName();
        source.sendSuccess(() -> Component.literal("Cleared boss guidance for " + name), true);
        return 1;
    }

    /** {@code data/<ns>/boss_guidance/*.json}: guidance ID (the file ID) to its popup. */
    private static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(new Gson(), "boss_guidance");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Guidance> map = new HashMap<>();
            files.forEach((id, json) -> Guidance.CODEC.parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(err -> Avaloria.LOGGER.warn("[BossGuidance] Skipping {}: {}", id, err))
                    .ifPresent(guidance -> {
                        if (!BuiltInRegistries.SOUND_EVENT.containsKey(guidance.sound())) {
                            Avaloria.LOGGER.warn("[BossGuidance] {} has an unknown sound {}", id, guidance.sound());
                        }
                        map.put(id, guidance);
                    }));
            entries = Map.copyOf(map);
            Avaloria.LOGGER.info("[BossGuidance] Loaded {} boss guidance entries", map.size());
        }
    }
}
