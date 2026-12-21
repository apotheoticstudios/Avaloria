package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.saksolm.monsterexpansion.entity.custom.AbstractLargeMonster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Boss balance: Monster Expansion large monsters accept harmful effects from any source (other effects
 * stay blocked). See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = AbstractLargeMonster.class, remap = false)
public abstract class LargeMonsterMixin {
    @Inject(method = "m_7301_", at = @At("HEAD"), cancellable = true, remap = false)
    private void avaloria$harmfulEffects(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) cir.setReturnValue(true);
    }
}
