package spartancombat.mixin.bettersurvival;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mujmajnkraft.bettersurvival.eventhandlers.CommonEventHandler;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CommonEventHandler.class)
public abstract class CommonEventHandler_PenetrationMixin {

    @WrapWithCondition(
            method = "onAttack",
            at = @At(value = "INVOKE", target = "Lcom/mujmajnkraft/bettersurvival/enchantments/EnchantmentPenetration;dealPiercingDamage(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/EntityLivingBase;F)V"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onAttackPenetration(EntityLivingBase attacker, EntityLivingBase target, float amount){
        return false;
    }

}
