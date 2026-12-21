package io.github.soldierdonkey2.avaloria.scrapping;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Scrapping: armor scrapping and the armorer removal that keeps it from being farmed.
 * See docs/features/scrapping.md.
 */
public final class Scrapping {
    private Scrapping() {}

    public static void register(IEventBus modBus) {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(ArmorerRemoval::onJoinLevel);
    }
}
