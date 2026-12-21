package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.volitans.Volitans;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.SaintsDragonsCompat;

/**
 * Boss balance, wild Volitans only: takes magic damage while poisoned, accepts Poison and no longer evades
 * hits at random. Tamed Volitans behave as the mod intends. See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = Volitans.class, remap = false)
public abstract class VolitansMixin {
    @Shadow(remap = false)
    private boolean tryReactiveHitEvade(DamageSource source, float amount) {
        throw new AssertionError();
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/volitans/Volitans;m_21023_(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private boolean avaloria$poisonedMagicImmunity(Volitans self, MobEffect effect) {
        return self.isTame() && self.hasEffect(effect);
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/volitans/Volitans;tryReactiveHitEvade(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean avaloria$reactiveEvade(Volitans self, DamageSource source, float amount) {
        return self.isTame() && tryReactiveHitEvade(source, amount);
    }

    @Redirect(method = "m_7301_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/effect/MobEffectInstance;m_19544_()Lnet/minecraft/world/effect/MobEffect;"))
    private MobEffect avaloria$poisonImmunity(MobEffectInstance instance) {
        return ((Volitans) (Object) this).isTame() ? instance.getEffect() : null;
    }

    /** Wild taming stun: the threshold scales by tuned health / configured health. */
    @Inject(method = "getTamingThreshold", at = @At("RETURN"), cancellable = true, remap = false)
    private void avaloria$scaleTamingThreshold(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(SaintsDragonsCompat.scaleTamingThreshold((Volitans) (Object) this, cir.getReturnValueF()));
    }
}
