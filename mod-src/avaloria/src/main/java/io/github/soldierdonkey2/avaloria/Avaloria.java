package io.github.soldierdonkey2.avaloria;

import io.github.soldierdonkey2.avaloria.bossbalance.BossBalance;
import io.github.soldierdonkey2.avaloria.bossguidance.BossGuidance;
import io.github.soldierdonkey2.avaloria.bossprogression.BossProgression;
import io.github.soldierdonkey2.avaloria.dimensionlocks.DimensionLocks;
import io.github.soldierdonkey2.avaloria.remote.DevRcon;
import io.github.soldierdonkey2.avaloria.scrapping.Scrapping;
import io.github.soldierdonkey2.avaloria.villagerqol.VillagerQol;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Avaloria core: shared code the other Avaloria mods and the modpack datapacks build on, and
 * run-pack's single-player command listener. See docs/features/core.md; boss progression is in
 * {@code bossprogression/} (docs/features/boss-progression.md), scrapping in {@code scrapping/}
 * (docs/features/scrapping.md), dimension locks in {@code dimensionlocks/} (docs/features/dimension-locks.md),
 * boss guidance popups in {@code bossguidance/} (docs/features/boss-guidance.md), villager pickup and
 * persistent zombie villagers in {@code villagerqol/} (docs/features/villager-qol.md), boss balance in
 * {@code bossbalance/} (docs/features/boss-balance.md).
 */
@Mod(Avaloria.MOD_ID)
public class Avaloria {
    public static final String MOD_ID = "avaloria";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Avaloria() {
        BossProgression.register(FMLJavaModLoadingContext.get().getModEventBus());
        Scrapping.register(FMLJavaModLoadingContext.get().getModEventBus());
        VillagerQol.register(FMLJavaModLoadingContext.get().getModEventBus());
        DimensionLocks.register();
        BossGuidance.register();
        BossBalance.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            // run-pack's single-player command listener; off unless run-pack set AVALORIA_RCON.
            // Client only: DevRcon uses client classes, so it must never load on a dedicated server.
            MinecraftForge.EVENT_BUS.addListener(DevRcon::onServerStarted);
            MinecraftForge.EVENT_BUS.addListener(DevRcon::onServerStopping);
        }
        LOGGER.info("{} loaded", MOD_ID);
    }
}
