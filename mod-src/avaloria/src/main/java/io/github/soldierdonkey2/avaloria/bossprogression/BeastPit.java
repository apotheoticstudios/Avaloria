package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BeastSummon;
import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Beast pit summons and the Ignivorus ritual (right-click `luminous_beasts:beast_pit`). Was beast_summoning.js. */
public final class BeastPit {
    private static final ResourceLocation BEAST_PIT = new ResourceLocation("luminous_beasts", "beast_pit");
    // Ignivorus ritual: hardcoded (see the todo's Decisions).
    private static final ResourceLocation RITUAL_DIMENSION = new ResourceLocation("bbv", "endnew");
    private static final ResourceLocation IGNIVORUS = new ResourceLocation("saintsdragons", "ignivorus");
    private static final int RITUAL_HEIGHT = 20;
    private static final int[] LIGHTNING_TICKS = {0, 20, 40, 60, 80, 95};
    private static final int SEARCH_TRIES = 40;

    private BeastPit() {}

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        BlockPos pit = event.getPos();
        if (!BEAST_PIT.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pit).getBlock()))) return;

        ResourceLocation held = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());
        ResourceLocation offhand = ForgeRegistries.ITEMS.getKey(player.getOffhandItem().getItem());

        // Ignivorus ritual: dragon egg on a pit on a two-block bedrock pillar in the bbv End.
        if (level.dimension().location().equals(RITUAL_DIMENSION) && player.getMainHandItem().is(net.minecraft.world.item.Items.DRAGON_EGG)
                && level.getBlockState(pit.below()).is(Blocks.BEDROCK) && level.getBlockState(pit.below(2)).is(Blocks.BEDROCK)) {
            BlockPos target = pit.above(RITUAL_HEIGHT);
            Entity spawned = cinematicSpawn(level, player, new Vec3(target.getX() + 0.5, target.getY(), target.getZ() + 0.5), IGNIVORUS);
            if (spawned == null) {
                status(player, "§cIgnivorus could not be summoned. Your ritual items were not consumed.§r");
            } else {
                if (!player.isCreative()) clearOne(player, net.minecraft.world.item.Items.DRAGON_EGG);
                level.setBlock(pit, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                status(player, "§6The skies tear open... Ignivorus descends!§r");
            }
            handled(event);
            return;
        }

        Holder<Biome> biome = level.getBiome(pit);
        boolean knownBait = false;
        BeastSummon match = null;
        for (BeastSummon summon : BossData.beastSummons()) {
            if (!summon.bait().equals(held)) continue;
            knownBait = true;
            if (summon.catalyst().isPresent() && !summon.catalyst().get().equals(offhand)) continue;
            if (summon.biome().matches(biome)) {
                match = summon;
                break;
            }
        }
        if (match == null) {
            if (knownBait) {
                status(player, "This bait cannot summon a beast here. Check the required biome and offhand catalyst.");
                handled(event);
            }
            return;
        }

        Vec3 spawnPos = findSpawnPosition(level, pit, match.radius(), match.inWater(), match.padding());
        if (spawnPos == null) {
            status(player, "No suitable space nearby to summon the beast!");
            handled(event);
            return;
        }
        Entity spawned = cinematicSpawn(level, player, spawnPos, match.entity());
        if (spawned == null) {
            status(player, "§cThe beast could not enter this world. Your bait and pit were not consumed.§r");
            handled(event);
            return;
        }
        if (!player.isCreative()) {
            clearOne(player, ForgeRegistries.ITEMS.getValue(match.bait()));
            match.catalyst().ifPresent(id -> clearOne(player, ForgeRegistries.ITEMS.getValue(id)));
        }
        level.setBlock(pit, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        status(player, "§6Something ancient stirs... prepare yourself!§r");
        handled(event);
    }

    private static void handled(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void status(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message), true);
    }

    /** Removes one item from anywhere in the inventory, like `/clear <player> <item> 1`. */
    private static void clearOne(ServerPlayer player, Item item) {
        if (item == null) return;
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), 1, player.inventoryMenu.getCraftSlots());
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.slotsChanged(player.getInventory());
    }

    /**
     * Up to 40 random spots around the pit: the spot must be air (or water) and so must a box
     * `padding` wide around and above it. Like the script, the spot needs no floor.
     */
    static Vec3 findSpawnPosition(ServerLevel level, BlockPos center, int radius, boolean inWater, int padding) {
        RandomSource random = level.getRandom();
        int pad = padding > 0 ? padding : 1;
        for (int i = 0; i < SEARCH_TRIES; i++) {
            int dx = (int) Math.floor((random.nextDouble() - 0.5) * 2 * radius);
            int dz = (int) Math.floor((random.nextDouble() - 0.5) * 2 * radius);
            int dy = (int) Math.floor((random.nextDouble() - 0.5) * 2 * (radius / 2.0));
            BlockPos target = center.above(dy).east(dx).north(dz);
            if (!matches(level, target, inWater)) continue;
            boolean clear = true;
            for (int x = -pad; x <= pad && clear; x++) {
                for (int y = 0; y <= pad && clear; y++) {
                    for (int z = -pad; z <= pad && clear; z++) {
                        clear = matches(level, target.above(y).east(x).north(z), inWater);
                    }
                }
            }
            if (clear) return new Vec3(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
        }
        return null;
    }

    private static boolean matches(ServerLevel level, BlockPos pos, boolean water) {
        return level.getBlockState(pos).is(water ? Blocks.WATER : Blocks.AIR);
    }

    /** Spawns the beast with a short protection window, a thunderstorm, lightning and, after 95 ticks, its bar. */
    static Entity cinematicSpawn(ServerLevel level, ServerPlayer player, Vec3 pos, ResourceLocation id) {
        Entity entity = ManagedSpawner.spawn(level, id, pos.x, pos.y, pos.z);
        if (entity == null) return null;
        CompoundTag data = entity.getPersistentData();
        data.putBoolean(KillRecords.BEAST_SUMMON, true);
        data.putString(KillRecords.BEAST_MOB_ID, id.toString());
        data.putString(KillRecords.SUMMONER_UUID, player.getUUID().toString());
        data.putBoolean(SpawnFilter.ALLOW, true);

        if (entity instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
            // Same as `effect give <uuid> <effect> <seconds> <amplifier> true` in the script.
            effect(living, MobEffects.HEAL, 1, 255);
            effect(living, MobEffects.GLOWING, 200, 0);
            effect(living, MobEffects.REGENERATION, 100, 255);
            effect(living, MobEffects.DAMAGE_RESISTANCE, 100, 255);
            effect(living, MobEffects.WEAKNESS, 100, 255);
        }

        MinecraftServer server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "weather thunder");

        RandomSource random = level.getRandom();
        for (int i = 0; i < LIGHTNING_TICKS.length; i++) {
            boolean last = i == LIGHTNING_TICKS.length - 1;
            TickScheduler.schedule(LIGHTNING_TICKS[i], () -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(pos.x + (random.nextDouble() - 0.5) * 4, pos.y, pos.z + (random.nextDouble() - 0.5) * 4);
                    level.addFreshEntity(bolt);
                }
                // The script also tried a wither spawn sound here, with an invalid source, so it never played.
                if (last && entity.isAlive() && !entity.isRemoved()) {
                    BossBars.attach(entity, BossBars.displayName(id), net.minecraft.world.BossEvent.BossBarColor.RED, BossBars.BEAST_BAR_RANGE);
                    Avaloria.LOGGER.info("[BossProgression] Summoned {}; bar attached", id);
                }
            });
        }
        return entity;
    }

    private static void effect(LivingEntity entity, MobEffect effect, int ticks, int amplifier) {
        entity.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false));
    }
}
