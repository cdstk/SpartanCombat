package spartancombat.mixin.vanilla.bowplus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.monster.EntityMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.handlers.ForgeConfigProvider;
import spartancombat.util.bowprofile.ICustomBowProfile;

@Mixin(EntityAIAttackRangedBow.class)
public abstract class EntityAIAttackRangedBow_BowPlusMixin<T extends EntityMob & IRangedAttackMob> {

    @Unique
    private ICustomBowProfile spartanCombat$customBowProfile;

    @Shadow @Final private T entity;

    @WrapMethod(
            method = "shouldExecute"
    )
    private boolean spartanCombat_vanillaEntityAIAttackRangedBow_shouldExecuteCheckBowProfile(Operation<Boolean> original){
        boolean shouldExecute = original.call();
        if(!shouldExecute && spartanCombat$customBowProfile == null){
            spartanCombat$customBowProfile = ForgeConfigProvider.getCustomBowProfile(this.entity.getHeldItemMainhand().getItem());
            if(spartanCombat$customBowProfile != null) return true;
        }
        return shouldExecute;
    }

    @ModifyReturnValue(
            method = "isBowInMainhand",
            at = @At("RETURN")
    )
    private boolean spartanCombat_vanillaEntityAIAttackRangedBow_isBowInMainhandCustom(boolean original){
        return original || ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity) || spartanCombat$customBowProfile != null;
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;moveSpeedAmp:D")
    )
    private double spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomMoveSpeed(double original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity)){
            return original / SpartanWeaponryUtil.getMaxRangeVelocity(this.entity.getHeldItemMainhand());
        }
        else if(spartanCombat$customBowProfile != null){
            return original / spartanCombat$customBowProfile.getVelocity();
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;maxAttackDistance:F")
    )
    private float spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomAttackDistance(float original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity)){
            return (float) (original * SpartanWeaponryUtil.getMaxRangeVelocity(this.entity.getHeldItemMainhand()));
        }
        else if(spartanCombat$customBowProfile != null){
            return original * spartanCombat$customBowProfile.getVelocity();
        }
        return original;
    }

    @ModifyConstant(
            method = "updateTask",
            constant = @Constant(intValue = 20, ordinal = 2)
    )
    private int spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskCustomAttackDelay(int constant){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity)){
            return SpartanWeaponryUtil.getFireDelayTicks(this.entity.getHeldItemMainhand());
        }
        else if(spartanCombat$customBowProfile != null){
            return spartanCombat$customBowProfile.getDrawTime();
        }
        return constant;
    }

    @Inject(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityMob;resetActiveHand()V", ordinal = 1)
    )
    private void spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskResetWeaponState(CallbackInfo ci){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity)) {
            SpartanWeaponryUtil.resetCustomBow(this.entity.getHeldItemMainhand());
        }
    }

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemBow;getArrowVelocity(I)F")
    )
    private float spartanCombat_vanillaEntityAIAttackRangedBow_updateTaskGetDistanceFactorVelocity(float original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this.entity)) {
            return (float) SpartanWeaponryUtil.getDistanceFactorVelocity(this.entity.getHeldItemMainhand());
        }
        else if(spartanCombat$customBowProfile != null){
            return spartanCombat$customBowProfile.getVelocity();
        }
        return original;
    }
}
