package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.ignivorus.Ignivorus;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Boss balance, wild Ignivorus only: fire (in fire, on fire) hurts it; lava and hot floor stay immune
 * (its own magma). See docs/features/boss-balance.md.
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
}
