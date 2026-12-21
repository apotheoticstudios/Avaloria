package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.BossDefences;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Boss balance: bbv's Ender Dragon burns and is pushed by explosions while tuned. See docs/features/boss-balance.md. */
@Pseudo
@Mixin(targets = "net.mcreator.bbv.entity.TheEnderDragonEntity", remap = false)
public abstract class BbvDragonMixin {
    @Inject(method = "m_5825_", at = @At("HEAD"), cancellable = true, remap = false)
    private void avaloria$fireImmune(CallbackInfoReturnable<Boolean> cir) {
        if (BossDefences.isTuned((Entity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "m_6128_", at = @At("HEAD"), cancellable = true, remap = false)
    private void avaloria$ignoreExplosion(CallbackInfoReturnable<Boolean> cir) {
        if (BossDefences.isTuned((Entity) (Object) this)) cir.setReturnValue(false);
    }
}
