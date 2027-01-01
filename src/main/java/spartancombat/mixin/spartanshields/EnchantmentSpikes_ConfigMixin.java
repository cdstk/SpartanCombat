package spartancombat.mixin.spartanshields;

import com.oblivioussp.spartanshields.enchantment.EnchantmentSpikes;
import net.minecraft.enchantment.EnchantmentThorns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import spartancombat.config.ConfigHandler;

import java.util.Random;

@Mixin(EnchantmentSpikes.class)
public abstract class EnchantmentSpikes_ConfigMixin {

    /** {@link EnchantmentThorns#shouldHit(int, java.util.Random)} **/
    @ModifyConstant(
            method = "shouldHit",
            constant = @Constant(floatValue = 0.20F),
            remap = false
    )
    private static float spartanCombat_spartanShieldsEnchantmentSpikes_shouldHitChance(float constant){
        if(ConfigHandler.compat.spartanShields.shieldEnchantmentsTrait) {
            constant *= (float) ConfigHandler.compat.spartanShields.shieldSpikes.x;
        }
        return constant;
    }

    /**
     * {@link EnchantmentThorns#getDamage(int, Random)}
     **/
    @ModifyVariable(
            method = "getDamage",
            at = @At("HEAD"),
            name = "level",
            remap = false
    )
    private static int spartanCombat_spartanShieldsEnchantmentSpikes_getDamageAmount(int value){
        if(ConfigHandler.compat.spartanShields.shieldEnchantmentsTrait) {
            value *= (int) ConfigHandler.compat.spartanShields.shieldSpikes.y;
        }
        return value;
    }

    @ModifyArg(
            method = "onUserAttacked",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"),
            index = 0
    )
    private int spartanCombat_spartanShieldsEnchantmentSpikes_onUserAttackedDurability(int value){
        if(ConfigHandler.compat.spartanShields.shieldEnchantmentsTrait) {
            return (int) ((value / 3.0D) * ConfigHandler.compat.spartanShields.shieldSpikes.z);
        }
        return value;
    }
}
