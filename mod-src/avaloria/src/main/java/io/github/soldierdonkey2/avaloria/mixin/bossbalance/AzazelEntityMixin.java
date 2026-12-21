package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.benji.netherman.entity.AzazelEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Boss balance: Azazel's shield stun no longer heals him 20. See docs/features/boss-balance.md. */
@Pseudo
@Mixin(value = AzazelEntity.class, remap = false)
public abstract class AzazelEntityMixin {
    @Redirect(method = "startDefenseStun", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/benji/netherman/entity/AzazelEntity;m_5634_(F)V"))
    private void avaloria$noShieldHeal(AzazelEntity self, float amount) {
    }
}
