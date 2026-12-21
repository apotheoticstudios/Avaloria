package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import com.leon.saintsdragons.common.config.dragon.DragonAttributeConfig;
import com.leon.saintsdragons.server.entity.base.DragonEntity;
import io.github.soldierdonkey2.avaloria.bossbalance.compat.SaintsDragonsCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Boss balance: after Saints Dragons applies its configured health and armor (constructor, spawn, load,
 * growing up, breeding) a wild adult gets its boss_tuning values back; taming restores the configured values.
 * See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(value = DragonEntity.class, remap = false)
public abstract class DragonEntityMixin {
    @Inject(method = "applyConfiguredHealthAndArmor", at = @At("TAIL"), remap = false)
    private void avaloria$retune(DragonAttributeConfig config, double babyMaxHealth, double babyArmor, CallbackInfo ci) {
        SaintsDragonsCompat.afterConfiguredStats((DragonEntity) (Object) this);
    }

    @Inject(method = "m_21828_", at = @At("TAIL"), remap = false)
    private void avaloria$untuneOnTame(Player player, CallbackInfo ci) {
        SaintsDragonsCompat.afterTame((DragonEntity) (Object) this);
    }
}
