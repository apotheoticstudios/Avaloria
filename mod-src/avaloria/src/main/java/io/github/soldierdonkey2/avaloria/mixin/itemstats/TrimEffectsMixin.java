package io.github.soldierdonkey2.avaloria.mixin.itemstats;

import io.github.soldierdonkey2.avaloria.itemstats.TrimEffectsGuard;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Item stats: skips Functional Armor Trim's attribute listener while the server has no overworld
 * (see {@link TrimEffectsGuard}). {@code @Pseudo}: does nothing if the mod is removed.
 */
@Pseudo
@Mixin(targets = "tfar.functionalarmortrim.TrimEffects", remap = false)
public abstract class TrimEffectsMixin {
    @Inject(method = "attributes", at = @At("HEAD"), cancellable = true, remap = false)
    private static void avaloria$skipWithoutLevel(ItemAttributeModifierEvent event, CallbackInfo ci) {
        if (TrimEffectsGuard.serverLevelMissing()) {
            ci.cancel();
        }
    }
}
