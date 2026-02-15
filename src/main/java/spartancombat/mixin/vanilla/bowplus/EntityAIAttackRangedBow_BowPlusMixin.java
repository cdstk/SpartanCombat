package spartancombat.mixin.vanilla.bowplus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.monster.EntityMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import spartancombat.compat.FishUndeadRisingUtil;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.handlers.ForgeConfigHandler;
import spartancombat.util.IAbstractSkeleton_CustomBowProfileMixin;
import spartancombat.util.bowprofile.ICustomBowProfile;

@Mixin(EntityAIAttackRangedBow.class)
public abstract class EntityAIAttackRangedBow_BowPlusMixin<T extends EntityMob & IRangedAttackMob> {

    @Shadow @Final private T entity;

    @ModifyReturnValue(
            method = "isBowInMainhand",
            at = @At("RETURN")
    )
    private boolean spartanCombat_vanillaEntityAIAttackRangedBow_isBowInMainhandCustom(boolean original){
        return original
                || (ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity))
                || (ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity))
                || this.entity instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this.entity).spartanCombat$hasCustomBowProfile();
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;moveSpeedAmp:D")
    )
    private double spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomMoveSpeed(double original){
        if(ForgeConfigHandler.spartanWeaponry.enableMoveSpeedPenalty){
            if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity)){
                return original / SpartanWeaponryUtil.getMaxVelocity(this.entity.getHeldItemMainhand());
            }
            else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity)){
                return original / FishUndeadRisingUtil.getMaxVelocity(this.entity.getHeldItemMainhand());
            }
            else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
                ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
                return original / customBowProfile.getVelocity();
            }
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;maxAttackDistance:F")
    )
    private float spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomAttackDistance(float original){
        if(ForgeConfigHandler.spartanWeaponry.enableStrafeDistanceBonus) {
            if (ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity)) {
                return (float) (original * SpartanWeaponryUtil.getMaxVelocity(this.entity.getHeldItemMainhand()));
            }
            else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity)){
                return (float) (original * FishUndeadRisingUtil.getMaxVelocity(this.entity.getHeldItemMainhand()));
            }
            else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
                ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
                return original * customBowProfile.getVelocity();
            }
        }
        return original;
    }

    @ModifyConstant(
            method = "updateTask",
            constant = @Constant(intValue = 20, ordinal = 2)
    )
    private int spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomAttackDelay(int constant){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity)){
            return SpartanWeaponryUtil.getDrawSpeedTicks(this.entity.getHeldItemMainhand());
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity)){
            return FishUndeadRisingUtil.getDrawSpeedTicks(this.entity.getHeldItemMainhand());
        }
        else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
            ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
            return customBowProfile.getDrawTime();
        }
        return constant;
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemBow;getArrowVelocity(I)F")
    )
    private float spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskGetDistanceFactorVelocity(float original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity)) {
            return (float) SpartanWeaponryUtil.getDistanceFactorVelocity(this.entity.getHeldItemMainhand());
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity)){
            return (float) FishUndeadRisingUtil.getDistanceFactorVelocity(this.entity.getHeldItemMainhand());
        }
        else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
            ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
            return customBowProfile.getVelocity();
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;attackCooldown:I")
    )
    private int spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskResetWeaponState(int original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this.entity)) {
            return SpartanWeaponryUtil.resetCustomBow(this.entity.getHeldItemMainhand(), original);
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this.entity)) {
            return FishUndeadRisingUtil.resetCustomBow(this.entity.getHeldItemMainhand(), original);
        }
        return original;
    }
}
