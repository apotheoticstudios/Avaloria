package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.raevyx.Raevyx;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Boss balance, wild Raevyx only: lightning hurts it, and it is hittable during dodge i-frames and ground
 * rend and no longer dodges hits at random. Fall damage stays off. Tamed Raevyx behave as the mod intends.
 * See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = Raevyx.class, remap = false)
public abstract class RaevyxMixin {
    @Shadow(remap = false)
    int dodgeIFramesTicks;

    @Shadow(remap = false)
    private boolean tryReactiveHitDodge(DamageSource source, float amount) {
        throw new AssertionError();
    }

    private boolean avaloria$wild() {
        return !((Raevyx) (Object) this).isTame();
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/damagesource/DamageSource;m_269533_(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean avaloria$lightningImmunity(DamageSource source, TagKey<DamageType> tag) {
        if (tag == DamageTypeTags.IS_LIGHTNING && avaloria$wild()) return false;
        return source.is(tag);
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/raevyx/Raevyx;dodgeIFramesTicks:I"))
    private int avaloria$dodgeIFrames(Raevyx self) {
        return avaloria$wild() ? 0 : dodgeIFramesTicks;
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/raevyx/Raevyx;isGroundRending()Z"))
    private boolean avaloria$groundRend(Raevyx self) {
        return !avaloria$wild() && self.isGroundRending();
    }

    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/leon/saintsdragons/server/entity/dragons/raevyx/Raevyx;tryReactiveHitDodge(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean avaloria$reactiveDodge(Raevyx self, DamageSource source, float amount) {
        return !avaloria$wild() && tryReactiveHitDodge(source, amount);
    }
}
