package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.StatApplier;
import net.minecraft.world.entity.Entity;
import net.saksolm.monsterexpansion.entity.custom.IgnathosEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Boss balance: re-applies the tuning after Ignathos turns tempered (the mod resets it to 550 / 13). See docs/features/boss-balance.md. */
@Pseudo
@Mixin(value = IgnathosEntity.class, remap = false)
public abstract class IgnathosEntityMixin {
    @Inject(method = "onBecomeTempered", at = @At("TAIL"), remap = false)
    private void avaloria$retune(CallbackInfo ci) {
        StatApplier.apply((Entity) (Object) this, false);
    }
}
