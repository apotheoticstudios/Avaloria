package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.ignivorus.Ignivorus;
import com.leon.saintsdragons.server.entity.ability.DragonAbilityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.SaintsDragonsCompat;

/**
 * Boss balance, wild Ignivorus only: fire (in fire, on fire) hurts it, lava and hot floor stay immune
 * (its own magma), and its ultimate can be hit. See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = Ignivorus.class, remap = false)
public abstract class IgnivorusMixin {
    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/damagesource/DamageSource;m_276093_(Lnet/minecraft/resources/ResourceKey;)Z"))
    private boolean avaloria$fireImmunity(DamageSource source, ResourceKey<DamageType> key) {
        if ((key == DamageTypes.IN_FIRE || key == DamageTypes.ON_FIRE) && !((Ignivorus) (Object) this).isTame()) return false;
        return source.is(key);
    }

    /** In {@code hurt} this is only the ultimate's invulnerability check. */
    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/ignivorus/Ignivorus;isAbilityActive(Lcom/leon/saintsdragons/server/entity/ability/DragonAbilityType;)Z"))
    private boolean avaloria$ultimateInvulnerable(Ignivorus self, DragonAbilityType<?, ?> type) {
        return self.isTame() && self.isAbilityActive(type);
    }

    /** Wild taming stun: the threshold scales by tuned health / configured health. */
    @Inject(method = "getTamingThreshold", at = @At("RETURN"), cancellable = true, remap = false)
    private void avaloria$scaleTamingThreshold(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(SaintsDragonsCompat.scaleTamingThreshold((Ignivorus) (Object) this, cir.getReturnValueF()));
    }
}
