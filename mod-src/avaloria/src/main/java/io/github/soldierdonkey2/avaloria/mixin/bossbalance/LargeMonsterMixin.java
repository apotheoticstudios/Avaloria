package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.saksolm.monsterexpansion.entity.custom.AbstractLargeMonster;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Boss balance, Monster Expansion large monsters: harmful effects apply from any source (other effects stay
 * blocked); every hit queued during an attack is applied (the queue stays, the 2-tick check that dropped
 * hits goes); projectiles hit a monster that has been stuck for more than 6 s. Cactus immunity stays.
 * See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = AbstractLargeMonster.class, remap = false)
public abstract class LargeMonsterMixin {
    @Inject(method = "m_7301_", at = @At("HEAD"), cancellable = true, remap = false)
    private void avaloria$harmfulEffects(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) cir.setReturnValue(true);
    }

    /** The only read of {@code lastHurtTick} in {@code applyQueuedDamage}: {@code tickCount - lastHurtTick >= 2} always passes. */
    @Redirect(method = "applyQueuedDamage", remap = false, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, remap = false,
            target = "Lnet/saksolm/monsterexpansion/entity/custom/AbstractLargeMonster;lastHurtTick:I"))
    private int avaloria$applyEveryQueuedHit(AbstractLargeMonster<?, ?> self) {
        return self.tickCount - 2;
    }

    @Redirect(method = "m_6673_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/saksolm/monsterexpansion/entity/custom/AbstractLargeMonster;isStuckForLongerThan(I)Z"))
    private boolean avaloria$projectilesHitStuck(AbstractLargeMonster<?, ?> self, int seconds) {
        return false;
    }
}
