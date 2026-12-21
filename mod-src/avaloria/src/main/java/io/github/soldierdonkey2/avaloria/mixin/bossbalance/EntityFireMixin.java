package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.BossDefences;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Boss balance: a tuned boss whose type is fire immune burns like any mob ({@code fireImmune()} is false),
 * but lava neither hurts nor ignites the bosses that keep lava immunity. See docs/features/boss-balance.md.
 */
@Mixin(Entity.class)
public abstract class EntityFireMixin {
    @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
    private void avaloria$fireImmune(CallbackInfoReturnable<Boolean> cir) {
        if (BossDefences.fireImmunityRemoved((Entity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "lavaHurt", at = @At("HEAD"), cancellable = true)
    private void avaloria$lavaHurt(CallbackInfo ci) {
        if (BossDefences.keepsLavaImmunity((Entity) (Object) this)) ci.cancel();
    }
}
