package io.github.soldierdonkey2.avaloria.compat;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Supplies the BBV tick procedures with distances on both physical sides. */
public final class BbvViewDistance {
    private static final float BLOCKS_PER_CHUNK = 16.0F;
    private static final float DEFAULT_CLEANUP_DISTANCE = 10 * BLOCKS_PER_CHUNK;
    private static final float END_TRANSITION_DISTANCE = 336.0F;

    private BbvViewDistance() {}

    public static float dragonCleanup() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return Client.renderDistance();
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? DEFAULT_CLEANUP_DISTANCE
                : server.getPlayerList().getViewDistance() * BLOCKS_PER_CHUNK;
    }

    public static float endTransition() {
        // BBV already uses 336 blocks as its short-distance transition threshold.
        return FMLEnvironment.dist == Dist.CLIENT ? Client.renderDistance() : END_TRANSITION_DISTANCE;
    }

    private static final class Client {
        private static float renderDistance() {
            return Minecraft.getInstance().gameRenderer.getRenderDistance();
        }
    }
}
