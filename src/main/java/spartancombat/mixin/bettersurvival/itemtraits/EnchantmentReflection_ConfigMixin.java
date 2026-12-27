package spartancombat.mixin.bettersurvival.itemtraits;

import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentReflection;
import net.minecraft.enchantment.EnchantmentThorns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import spartancombat.config.ConfigHandler;

import java.util.Random;

@Mixin(EnchantmentReflection.class)
public abstract class EnchantmentReflection_ConfigMixin {

    /** {@link EnchantmentThorns#shouldHit(int, java.util.Random)} **/
    @ModifyConstant(
            method = "reflectDamage",
            constant = @Constant(floatValue = 0.15F),
            remap = false
    )
    private static float spartanCombat_betterSurvivalEnchantmentReflection_reflectDamageChance(float constant){
        if(ConfigHandler.compat.betterSurvival.shieldTrait) {
            constant *= (float) ConfigHandler.compat.betterSurvival.shieldReflection.x;
        }
        return constant;
    }

    /**
     * {@link EnchantmentThorns#getDamage(int, Random)}
     **/
    @ModifyVariable(
            method = "reflectDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"),
            name = "level"
    )
    private static int spartanCombat_betterSurvivalEnchantmentReflection_reflectDamageAmount(int value){
        if(ConfigHandler.compat.betterSurvival.shieldTrait) {
            value *= (int) ConfigHandler.compat.betterSurvival.shieldReflection.y;
        }
        return value;
    }

    @ModifyConstant(
            method = "reflectDamage",
            constant = @Constant(intValue = 1, ordinal = 1),
            remap = false
    )
    private static int spartanCombat_betterSurvivalEnchantmentReflection_reflectDamageDurability(int value){
        if(ConfigHandler.compat.betterSurvival.shieldTrait) {
            return  (int) ConfigHandler.compat.betterSurvival.shieldReflection.z;
        }
        return value;
    }
}
