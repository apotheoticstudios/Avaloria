package io.github.soldierdonkey2.avaloria.mixin.bossbalance;

import io.github.soldierdonkey2.avaloria.bossbalance.BossDefences;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Boss balance: removes the damage-type, potion, cloud and arrow immunities from the MCreator bosses' and
 * bbv's {@code hurt} overrides. Redirecting the checks keeps the mods' own hurt procedures (Blot credit,
 * splotch spawns). Removed types: {@link BossDefences#REMOVED}; kept ones (fall, drowning, cactus) still
 * match. See docs/features/boss-balance.md.
 */
@Pseudo
@Mixin(targets = {
        "net.mcreator.theinkarena.entity.InkTitanEntity",
        "net.mcreator.theinkarena.entity.BlotEntity",
        "net.mcreator.foolish.entity.PyreEntity",
        "net.mcreator.foolish.entity.ThunderbirdEntity",
        "net.mcreator.foolish.entity.AstralisEntity",
        "net.mcreator.foolish.entity.EndKnightEntity",
        "net.mcreator.foolish.entity.VarmintKing2Entity",
        "net.mcreator.foolish.entity.SacilicAbominationEntity",
        "net.mcreator.luminousbeasts.entity.PiglinExecutionerEntity",
        "net.mcreator.luminousbeasts.entity.BasaltExecutionerEntity",
        "net.mcreator.luminousbeasts.entity.TheFurnaceEntity",
        "net.mcreator.luminousbeasts.entity.SoulFurnaceEntity",
        "net.mcreator.luminousbeasts.entity.HorselessHeadsmanEntity",
        "net.mcreator.luminousbeasts.entity.TheScarecrowEntity",
        "net.mcreator.luminousbeasts.entity.WitchDoctorEntity",
        "net.mcreator.luminousbeasts.entity.WoodlandWitchDoctorEntity",
        "net.mcreator.luminousbeasts.entity.PhoenixEntity",
        "net.mcreator.luminousbeasts.entity.WindPhoenixEntity",
        "net.mcreator.luminousbeasts.entity.LuminousMothEntity",
        "net.mcreator.luminousbeasts.entity.AlbinoMothEntity",
        "net.mcreator.luminousnether.entity.PiglinExecutionerEntity",
        "net.mcreator.luminousnether.entity.BasaltExecutionerEntity",
        "net.mcreator.luminousnether.entity.TheFurnaceEntity",
        "net.mcreator.luminousnether.entity.SoulFurnaceEntity",
        "net.mcreator.bbv.entity.TheEnderDragonEntity"
}, remap = false)
public abstract class McreatorBossHurtMixin {
    @Redirect(method = "m_6469_", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/damagesource/DamageSource;m_276093_(Lnet/minecraft/resources/ResourceKey;)Z"))
    private boolean avaloria$checkType(DamageSource source, ResourceKey<DamageType> key) {
        return BossDefences.checkType(source, key);
    }

    @Redirect(method = "m_6469_", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/damagesource/DamageSource;m_7640_()Lnet/minecraft/world/entity/Entity;"))
    private Entity avaloria$directEntity(DamageSource source) {
        return BossDefences.directForImmunityCheck(source);
    }
}
