package io.github.soldierdonkey2.avaloria.mixin;

import io.github.soldierdonkey2.avaloria.structurelimits.StructureLimits;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Structure limits: filters the level's structure sets right before the constructor computes structure
 * placements ({@code ensureStructuresGenerated}), so worldgen, {@code /locate} and compasses all see the
 * filtered list. A redirect, because Forge's Mixin 0.8.5 only allows {@code @Inject} at RETURN in a
 * constructor; {@code server} and {@code dimension} are already assigned at that call. See
 * docs/features/structure-limits.md.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkGeneratorStructureState;ensureStructuresGenerated()V"))
    private void avaloria$limitStructures(ChunkGeneratorStructureState state) {
        ServerLevel level = (ServerLevel) (Object) this;
        StructureLimits.apply(level.getServer(), level.dimension(), state);
        state.ensureStructuresGenerated();
    }
}
