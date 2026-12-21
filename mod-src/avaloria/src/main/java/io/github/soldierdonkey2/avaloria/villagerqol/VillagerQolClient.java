package io.github.soldierdonkey2.avaloria.villagerqol;

import net.minecraftforge.client.event.RegisterColorHandlersEvent;

/** Client only: tints {@code avaloria:villager}'s spawn egg model in the villager spawn egg colours. */
public final class VillagerQolClient {
    private VillagerQolClient() {}

    // Items.VILLAGER_SPAWN_EGG's colours.
    private static final int BASE = 0xFF000000 | 5651507;
    private static final int SPOTS = 0xFF000000 | 12422002;

    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? BASE : SPOTS, VillagerQol.VILLAGER.get());
    }
}
