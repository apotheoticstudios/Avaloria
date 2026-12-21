package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.server.entity.dragons.raevyx.Raevyx;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Boss balance, wild Raevyx only: lightning hurts it. See docs/features/boss-balance.md. */
@Pseudo
@Mixin(value = Raevyx.class, remap = false)
public abstract class RaevyxMixin {
    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/damagesource/DamageSource;m_269533_(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean avaloria$lightningImmunity(DamageSource source, TagKey<DamageType> tag) {
        if (tag == DamageTypeTags.IS_LIGHTNING && !((Raevyx) (Object) this).isTame()) return false;
        return source.is(tag);
    }
}
