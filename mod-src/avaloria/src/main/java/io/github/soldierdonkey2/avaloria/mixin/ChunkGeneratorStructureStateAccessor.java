package io.github.soldierdonkey2.avaloria.mixin;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets {@link io.github.soldierdonkey2.avaloria.structurelimits.StructureLimits} replace a level's structure sets. */
@Mixin(ChunkGeneratorStructureState.class)
public interface ChunkGeneratorStructureStateAccessor {
    @Accessor("possibleStructureSets")
    @Mutable
    void avaloria$setPossibleStructureSets(List<Holder<StructureSet>> sets);
}
