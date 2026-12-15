package spartancombat.mixin.bettersurvival;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mujmajnkraft.bettersurvival.eventhandlers.CommonEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CommonEventHandler.class)
public abstract class CommonEventHandler_VanillaPotionHitMixin {

    // To be rehandled in vanilla
    @ModifyExpressionValue(
            method = "onAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;getInteger(Ljava/lang/String;)I")
    )
    public int spartanCombat_betterSurvivalCommonEventHandler_onAttackPotionHit(int original){
        return 0;
    }
}
