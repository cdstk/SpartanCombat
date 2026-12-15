package spartancombat.mixin.bettersurvival;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mujmajnkraft.bettersurvival.integration.RLCombatCompatEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RLCombatCompatEventHandler.class)
public abstract class RLCombatCompatEventHandler_VanillaPotionHitMixin {

    // To be rehandled in vanilla
    @ModifyExpressionValue(
            method = "onDamageModifyPost",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;getInteger(Ljava/lang/String;)I"),
            remap = true
    )
    public int spartanCombat_betterSurvivalRLCombatCompatEventHandler_onDamageModifyPostPotionHit(int original){
        return 0;
    }
}
