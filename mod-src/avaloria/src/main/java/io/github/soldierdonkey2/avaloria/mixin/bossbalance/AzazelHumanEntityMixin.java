package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.benji.netherman.entity.AzazelHumanEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Boss balance: True Azazel can be hit during his jump attack (boss state 13) and no longer dodges 25% of
 * hits. His guard (11, 12, 22), phase change (70), intro and death states stay invulnerable.
 * See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = AzazelHumanEntity.class, remap = false)
public abstract class AzazelHumanEntityMixin {
    /** {@code bipush 13} occurs once in {@code hurt}: the jump attack in the invulnerable-state list. */
    @ModifyConstant(method = "m_6469_", remap = false, constant = @Constant(intValue = 13))
    private int avaloria$jumpAttackHittable(int state) {
        return Integer.MIN_VALUE;
    }

    /** {@code 0.25f} occurs once in {@code hurt}: the dodge chance. */
    @ModifyConstant(method = "m_6469_", remap = false, constant = @Constant(floatValue = 0.25F))
    private float avaloria$noDodge(float chance) {
        return 0.0F;
    }
}
