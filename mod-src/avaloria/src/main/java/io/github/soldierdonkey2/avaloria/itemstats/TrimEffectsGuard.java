package io.github.soldierdonkey2.avaloria.itemstats;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Item stats: Functional Armor Trim's {@code TrimEffects.attributes} reads the server's overworld, which
 * doesn't exist yet at {@code ServerAboutToStartEvent}, when The Config of Alexandria first reads every
 * armor item's default modifiers. It would throw (~259 ERRORs, and Alexandria marks those defaults
 * unreadable until it recompiles at server start). A default stack has no trim, so the listener adds
 * nothing then anyway: skipping it while there is no overworld changes no attributes. See
 * docs/features/item-stats.md.
 */
public final class TrimEffectsGuard {
    private TrimEffectsGuard() {}

    /** True while a server exists but its overworld isn't loaded yet. */
    public static boolean serverLevelMissing() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.getLevel(Level.OVERWORLD) == null;
    }
}
