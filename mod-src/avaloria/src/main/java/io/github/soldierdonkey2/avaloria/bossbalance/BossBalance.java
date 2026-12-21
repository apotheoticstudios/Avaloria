package io.github.soldierdonkey2.avaloria.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuningData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;

/**
 * Boss balance: boss_tuning data and stats, removed boss immunities (with the mixins in {@code mixin/bossbalance/}),
 * per-attack damage rules, the self-hazard guard, the Resistance IV+ veto, the dev command {@code /bossbalance probe}. See docs/features/boss-balance.md.
 */
public final class BossBalance {
    private BossBalance() {}

    public static void register() {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(BossTuningData::onAddReloadListeners);
        BossTuningData.setAfterReload(StatApplier::reapplyAll);
        bus.addListener(EventPriority.LOW, false, EntityJoinLevelEvent.class, StatApplier::onJoinLevel);
        bus.addListener(EventPriority.HIGH, false, LivingAttackEvent.class, BossDefences::onLivingAttack);
        bus.addListener(EventPriority.NORMAL, false, EntityStruckByLightningEvent.class, BossDefences::onStruckByLightning);
        bus.addListener(EventPriority.NORMAL, false, MobEffectEvent.Applicable.class, BossDefences::onEffectApplicable);
        bus.addListener(EventPriority.LOWEST, false, LivingAttackEvent.class, DamageTuner::onLivingAttack);
        bus.addListener(EventPriority.HIGH, false, LivingHurtEvent.class, DamageTuner::onLivingHurt);
        bus.addListener(EventPriority.NORMAL, false, TickEvent.ServerTickEvent.class, DamageTuner::onServerTick);
        bus.addListener(BossProbe::onRegisterCommands);
        bus.addListener(EventPriority.LOWEST, false, LivingHurtEvent.class, BossProbe::onLivingHurt);
    }
}
