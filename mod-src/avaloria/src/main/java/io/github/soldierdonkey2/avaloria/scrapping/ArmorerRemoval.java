package io.github.soldierdonkey2.avaloria.scrapping;

import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

/**
 * Turns every armorer villager into an unemployed one with no trades, whenever it joins a level
 * (spawned, loaded from disk, placed by a structure, cured). New villagers can't take the job: the
 * datapack removes {@code minecraft:armorer} from {@code #minecraft:acquirable_job_site}.
 * See docs/features/scrapping.md.
 */
public final class ArmorerRemoval {
    private ArmorerRemoval() {}

    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Villager villager)) {
            return;
        }
        VillagerData data = villager.getVillagerData();
        if (data.getProfession() != VillagerProfession.ARMORER) {
            return;
        }
        // setVillagerData drops the offers when the profession changes; clear them anyway so a
        // stale list can't come back, and reset level and xp so it starts like a fresh villager.
        villager.setVillagerData(data.setProfession(VillagerProfession.NONE).setLevel(1));
        villager.setOffers(new MerchantOffers());
        villager.setVillagerXp(0);
        // Forget the blast furnace without releasePoi(): that touches the POI manager, which is
        // unsafe while the chunk is still loading.
        villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        // The brain's job behaviours were built for the old profession (an armorer's AcquirePoi looks
        // for blast furnaces, whatever the tag says), so rebuild them for an unemployed villager.
        villager.refreshBrain(level);
        Avaloria.LOGGER.info("[Scrapping] armorer {} at {} made unemployed", villager.getUUID(),
                villager.blockPosition());
    }
}
