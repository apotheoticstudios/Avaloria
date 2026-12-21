package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.bossprogression.data.BossData;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Boss progression: spawn filter, kill records, Bad Omen ambushes, beast pit summons.
 * See docs/features/boss-progression.md.
 */
public final class BossProgression {
    private BossProgression() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> BossKilledTrigger.INSTANCE = CriteriaTriggers.register(new BossKilledTrigger())));

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(BossData::onAddReloadListeners);
        bus.addListener(SpawnFilter::onFinalizeSpawn);
        bus.addListener(SpawnFilter::onJoinLevel);
        bus.addListener(BossCredit::onLivingDamage);
        bus.addListener(BossCredit::onLivingDeath);
        bus.addListener(BossCredit::onPlayerLoggedIn);
        bus.addListener(DeathSceneCredit::onLeaveLevel);
        bus.addListener(BossBars::onJoinLevel);
        bus.addListener(BossBars::onLivingDeath);
        bus.addListener(BossBars::onServerTick);
        bus.addListener(BossBars::onServerStarted);
        bus.addListener(BossBars::onServerStopped);
        bus.addListener(TickScheduler::onServerTick);
        bus.addListener(TickScheduler::onServerStopped);
        bus.addListener(AmbushManager::onServerTick);
        bus.addListener(AmbushManager::onRightClickItem);
        bus.addListener(BeastPit::onRightClickBlock);
        bus.addListener(BossCommands::onRegisterCommands);
        bus.addListener(KubeJsRecordMigration::onServerStarted);
        bus.addListener(KubeJsRecordMigration::onPlayerLoggedIn);
    }
}
