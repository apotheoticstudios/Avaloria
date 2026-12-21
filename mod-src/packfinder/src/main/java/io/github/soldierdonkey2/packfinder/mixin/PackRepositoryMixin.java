package io.github.soldierdonkey2.packfinder.mixin;

import com.google.common.collect.ImmutableList;
import io.github.soldierdonkey2.packfinder.FolderPacks;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Vanilla keeps the saved selection order, which differs between players and worlds; this applies ours instead. It runs
 * after every method that assigns {@code selected}, rather than inside {@code rebuildSelected}, so a mod that replaces
 * {@code rebuildSelected}'s result by cancelling it at HEAD (Paxi does) doesn't skip it.
 */
@Mixin(PackRepository.class)
public class PackRepositoryMixin {
    @Shadow @Final private Set<RepositorySource> sources;
    @Shadow private Map<String, Pack> available;
    @Shadow private List<Pack> selected;

    @Inject(method = {"reload", "setSelected"}, at = @At("RETURN"))
    private void packfinder$applyOrder(CallbackInfo ci) {
        packfinder$apply();
    }

    @Inject(method = {"addPack", "removePack"}, at = @At("RETURN"))
    private void packfinder$applyOrderAfterChange(CallbackInfoReturnable<Boolean> cir) {
        packfinder$apply();
    }

    private void packfinder$apply() {
        for (RepositorySource source : sources) {
            if (source instanceof FolderPacks folder) {
                selected = ImmutableList.copyOf(folder.reorder(selected, available.keySet()));
            }
        }
    }
}
