package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.volitans.Volitans;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Boss balance, wild Volitans only: takes magic damage while poisoned and accepts Poison.
 * See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = Volitans.class, remap = false)
public abstract class VolitansMixin {
    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/volitans/Volitans;m_21023_(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private boolean avaloria$poisonedMagicImmunity(Volitans self, MobEffect effect) {
        return self.isTame() && self.hasEffect(effect);
    }

    @Redirect(method = "m_7301_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/effect/MobEffectInstance;m_19544_()Lnet/minecraft/world/effect/MobEffect;"))
    private MobEffect avaloria$poisonImmunity(MobEffectInstance instance) {
        return ((Volitans) (Object) this).isTame() ? instance.getEffect() : null;
    }
}
