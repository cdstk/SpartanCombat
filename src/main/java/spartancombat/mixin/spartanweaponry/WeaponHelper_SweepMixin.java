package spartancombat.mixin.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import com.oblivioussp.spartanweaponry.util.WeaponHelper;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.util.math.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import spartancombat.config.ConfigHandler;

@Mixin(WeaponHelper.class)
public abstract class WeaponHelper_SweepMixin {

    @Unique
    private static boolean spartanCombat$sweepDmgMax;
    @Unique
    private static boolean spartanCombat$sweepForce;
    @Unique
    private static double spartanCombat$sweepGrow;

    @ModifyExpressionValue(
            method = "inflictAttackDamage",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/item/ItemSwordBase;getFirstWeaponPropertyWithType(Ljava/lang/String;)Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;", ordinal = 1),
            remap = false
    )
    private static WeaponProperty spartanCompat_spartanWeaponrWeaponHelper_inflictAttackDamageSweepingEdge(WeaponProperty sweepProp, @Local(argsOnly = true) EntityPlayer player, @Local(name = "weaponItem") ItemSwordBase weaponItem, @Local(name = "d0") double tgtDistDelta){
        spartanCombat$sweepDmgMax = false;
        spartanCombat$sweepForce = false;
        spartanCombat$sweepGrow = 0D;

        WeaponProperty checkProp = sweepProp;
        if(checkProp == null) checkProp = weaponItem.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_SWEEP_DAMAGE);

        if(checkProp != null) {
            Integer levelMod = ConfigHandler.compat.spartanWeaponry.enhanceSweepingProps.get(checkProp.getType());
            if(levelMod != null) {
                int level = checkProp.getLevel() + levelMod;
                if(level >= 0) {
                    int sweepingEdge = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.SWEEPING, player);
                    level += sweepingEdge;
                    spartanCombat$sweepForce = level >= 3;
                    if(level == 2) spartanCombat$sweepForce = player.onGround && tgtDistDelta < player.getAIMoveSpeed();
                    spartanCombat$sweepDmgMax = level >= 1;

                    level = level - 3;
                    if(level > 0) spartanCombat$sweepGrow = level * ConfigHandler.compat.spartanWeaponry.enhanceSweepingAoE;
                }
            }
        }
        return sweepProp;
    }

    @ModifyVariable(
            method = "inflictAttackDamage",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/item/ItemSwordBase;getFirstWeaponPropertyWithType(Ljava/lang/String;)Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;"),
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/item/ItemSwordBase;getFirstWeaponPropertyWithType(Ljava/lang/String;)Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;", ordinal = 1),
                    to = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/item/ItemSwordBase;getFirstWeaponPropertyWithType(Ljava/lang/String;)Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;", ordinal = 2)
            ),
            remap = false,
            name = "flag3"
    )
    private static boolean spartanCompat_spartanWeaponrWeaponHelper_inflictAttackDamageSweepingForced(boolean doSweep){
        return doSweep || spartanCombat$sweepForce;
    }

    @ModifyExpressionValue(
            method = "inflictAttackDamage",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;getMagnitude()F", ordinal = 1),
            remap = false
    )
    private static float spartanCompat_spartanWeaponrWeaponHelper_inflictAttackDamageSweepingDamage(float sweepMagnitude, @Local(argsOnly = true) EntityPlayer player){
        if(sweepMagnitude < 100F && spartanCombat$sweepDmgMax) {
            sweepMagnitude = 100F;
        }
        return sweepMagnitude;
    }

    @ModifyExpressionValue(
            method = "inflictAttackDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/AxisAlignedBB;grow(DDD)Lnet/minecraft/util/math/AxisAlignedBB;")
    )
    private static AxisAlignedBB spartanCompat_spartanWeaponrWeaponHelper_inflictAttackDamageSweepingAoE(AxisAlignedBB original, @Local(argsOnly = true) EntityPlayer player, @Local(name = "sweepProp") WeaponProperty sweepProp){
        if(spartanCombat$sweepGrow > 0D) original.grow(spartanCombat$sweepGrow);
        return original;
    }
}
