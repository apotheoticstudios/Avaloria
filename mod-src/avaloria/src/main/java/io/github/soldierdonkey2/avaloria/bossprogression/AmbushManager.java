package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossprogression.data.Ambush;
import io.github.soldierdonkey2.avaloria.bossprogression.data.AmbushSettings;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Bad Omen ambushes (selection, countdown, spawn) and the Ink Membrane. Was boss_filter.js. */
public final class AmbushManager {
    private static final ResourceLocation INK_MEMBRANE = new ResourceLocation("theinkarena", "ink_membrane");
    private static final ResourceLocation SKYVERN = new ResourceLocation("opposing_force", "skyvern");
    /** Players within this distance get the spawn sound (`playsound ... @a[distance=..64]` in the script). */
    private static final double SOUND_RANGE = 64;

    private AmbushManager() {}

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        int interval = Math.max(1, BossData.settings().checkIntervalTicks());
        if (event.getServer().getTickCount() % interval != 0) return;
        for (ServerPlayer player : List.copyOf(event.getServer().getPlayerList().getPlayers())) check(player, false);
    }

    /**
     * Runs the ambush check for one player. {@code now} (debug command) skips the countdown.
     * Returns what happened, for the debug command.
     */
    public static String check(ServerPlayer player, boolean now) {
        if (!player.isAlive() || player.isSpectator() || !player.hasEffect(MobEffects.BAD_OMEN)) {
            return "No ambush: player is dead, a spectator or has no Bad Omen";
        }
        ServerLevel level = player.serverLevel();
        Holder<Biome> biome = level.getBiome(player.blockPosition());
        List<Ambush> ambushes = BossData.ambushes();

        boolean anyPrerequisite = ambushes.stream().flatMap(a -> a.requires().stream())
                .anyMatch(id -> KillRecords.hasAdvancement(player, id));
        if (!anyPrerequisite) return "No ambush: no prerequisite kill records";

        List<Ambush> available = new ArrayList<>();
        for (Ambush a : ambushes) {
            if (a.requires().stream().allMatch(id -> KillRecords.hasAdvancement(player, id)) && a.biome().matches(biome)) {
                available.add(a);
            }
        }
        String biomeId = biome.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
        if (available.isEmpty()) return "No ambush: no unlocked boss matches biome " + biomeId;

        // Prefer bosses the player hasn't beaten, then the newest stage; older stages keep a small chance.
        List<Ambush> undefeated = available.stream().filter(a -> !KillRecords.hasKilled(player, a.boss())).toList();
        List<Ambush> candidates = undefeated.isEmpty() ? available : undefeated;
        int highest = candidates.stream().mapToInt(Ambush::stage).max().orElse(0);
        List<Ambush> latest = candidates.stream().filter(a -> a.stage() == highest).toList();
        List<Ambush> older = candidates.stream().filter(a -> a.stage() < highest).toList();
        RandomSource random = level.getRandom();
        List<Ambush> pool = !older.isEmpty() && random.nextDouble() > BossData.settings().newestStageChance() ? older : latest;
        Ambush selected = pool.get(random.nextInt(pool.size()));

        Vec3 target = spawnPosition(player, selected);
        if (target == null) {
            player.sendSystemMessage(Component.literal("Skyvern needs room above the canopy. Move to a lower clearing and try again.").withStyle(ChatFormatting.YELLOW));
            return "No ambush: no room above the canopy for " + selected.boss();
        }
        Avaloria.LOGGER.info("[BossProgression] Ambush: {} gets {} (rule {}) in {}", player.getGameProfile().getName(), selected.boss(), selected.biome().raw(), biomeId);
        if (now) {
            spawn(player, selected, target);
        } else {
            startCountdown(player, selected, target);
        }
        return "Ambush started: " + selected.boss() + (now ? " (no countdown)" : "");
    }

    private static Vec3 spawnPosition(ServerPlayer player, Ambush ambush) {
        BlockPos pos = player.blockPosition();
        int y = pos.getY();
        if (ambush.placement() == Ambush.Placement.ABOVE_CANOPY) {
            Level level = player.level();
            int canopy = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
            int ceiling = level.getMaxBuildHeight() - 8;
            // Use the top of the canopy even when the player is deep below it.
            y = Math.min(ceiling, Math.max(canopy + 12, y + 24));
            if (y < canopy + 4) return null;
        }
        return new Vec3(pos.getX() + 0.5, y, pos.getZ() + 0.5);
    }

    private static void startCountdown(ServerPlayer player, Ambush ambush, Vec3 target) {
        AmbushSettings settings = BossData.settings();
        int total = Math.max(1, settings.warningSeconds());
        double range = settings.bossBarRange();
        ServerBossEvent warning = new ServerBossEvent(Component.literal("INCOMING: " + BossBars.displayName(ambush.boss())),
                ambush.color(), BossEvent.BossBarOverlay.PROGRESS);
        warning.addPlayer(player);
        player.sendSystemMessage(Component.literal("Something ancient stirs in the area... Spawning in " + total + " seconds!").withStyle(ChatFormatting.RED));

        UUID playerId = player.getUUID();
        ResourceKey<Level> dimension = player.level().dimension();
        Runnable step = new Runnable() {
            int remaining = total;

            @Override
            public void run() {
                ServerPlayer current = player.server.getPlayerList().getPlayer(playerId);
                if (current == null || !current.isAlive() || current.isSpectator() || !current.hasEffect(MobEffects.BAD_OMEN)
                        || current.level().dimension() != dimension
                        || Math.hypot(current.getX() - target.x, current.getZ() - target.z) > range) {
                    warning.removeAllPlayers();
                    return;
                }
                remaining--;
                if (remaining > 0) {
                    warning.setProgress(remaining / (float) total);
                    current.sendSystemMessage(Component.literal("Spawning in " + remaining + "...").withStyle(ChatFormatting.YELLOW));
                    TickScheduler.schedule(20, this);
                } else {
                    warning.removeAllPlayers();
                    spawn(current, ambush, target);
                }
            }
        };
        TickScheduler.schedule(20, step);
    }

    private static void spawn(ServerPlayer player, Ambush ambush, Vec3 target) {
        ServerLevel level = player.serverLevel();
        Entity boss = ManagedSpawner.spawn(level, ambush.boss(), target.x, target.y, target.z);
        if (boss == null) {
            player.sendSystemMessage(Component.literal("The ambush failed to start. Bad Omen is still active.").withStyle(ChatFormatting.YELLOW));
            return;
        }
        player.removeEffect(MobEffects.BAD_OMEN);

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        long seed = level.getRandom().nextLong();
        for (ServerPlayer listener : level.players()) {
            if (listener.distanceToSqr(target) <= SOUND_RANGE * SOUND_RANGE) {
                listener.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WITHER_SPAWN),
                        SoundSource.HOSTILE, target.x, target.y, target.z, 1.0F, 1.0F, seed));
            }
        }

        String name = BossBars.displayName(ambush.boss());
        CompoundTag data = boss.getPersistentData();
        data.putBoolean(BossBars.AMBUSH_BOSS, true);
        data.putString(BossBars.AMBUSH_BAR_ID, "grid_bar_" + boss.getUUID().toString().replace('-', '_'));
        data.putString(BossBars.AMBUSH_BAR_COLOR, ambush.color().getName());
        data.putString(BossBars.AMBUSH_BAR_NAME, name);
        BossBars.attach(boss, name, ambush.color(), BossData.settings().bossBarRange());
        Avaloria.LOGGER.info("[BossProgression] Ambush boss {} spawned at [{}, {}, {}]", ambush.boss(), (int) Math.floor(target.x), (int) target.y, (int) Math.floor(target.z));
    }

    /** Ink Membrane: right-click for Bad Omen. */
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        ItemStack stack = event.getItemStack();
        if (!INK_MEMBRANE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return;

        if (player.hasEffect(MobEffects.BAD_OMEN)) {
            player.sendSystemMessage(Component.literal("Bad Omen is already active. Save this membrane for the next ambush.").withStyle(ChatFormatting.YELLOW));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, BossData.settings().badOmenTicks(), 0, false, true));
            if (!player.isCreative()) stack.shrink(1);
            player.playSound(SoundEvents.EVOKER_PREPARE_WOLOLO, 1.0F, 0.6F);
            player.sendSystemMessage(Component.literal("The membrane dissolves... A terrible curse settles over you.").withStyle(ChatFormatting.DARK_RED));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
