package spartancombat.mixin.rlcombat;

import bettercombat.mod.util.Helpers;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;
import spartancombat.util.EntityPartAttackedHelper;

@Mixin(Helpers.class)
public abstract class Helpers_CompatMixins {

    @Unique
    private static boolean spartanCombat$wasVanillaCrit;
    @Unique
    private static AxisAlignedBB spartanCombat$targetSweepAABB = null;

    @ModifyExpressionValue(
            method = "attackTargetEntityItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;getDistance(Lnet/minecraft/entity/Entity;)F")
    )
    private static float spartanCompat_rlCombatHelpers_attackTargetEntityItemCritRange(float distance, EntityPlayer player, Entity targetEntity, @Local ItemStack weapon){
        if(ModLoadedUtil.spartanWeaponry.isLoaded() && SpartanWeaponryUtil.getAnyWeaponPropertyFromList(weapon, ConfigHandler.compat.rlcombat.spartanCritReachProps) != null) {
            return 0;
        }
        return ConfigHandler.compat.rlcombat.jumpCritBBRange
                ? (float) EntityPartAttackedHelper.getBoundingBoxDistance(player.getEntityBoundingBox(), targetEntity.getEntityBoundingBox())
                : distance;
    }

    @ModifyVariable(
            method = "attackTargetEntityItem",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;distanceWalkedModified:F"),
            name = "isCrit"
    )
    private static boolean spartanCompat_rlCombatHelpers_attackTargetEntityItemCompatCritSweep(boolean isVanillaCrit, @Local ItemStack weapon){
        spartanCombat$wasVanillaCrit = isVanillaCrit;
        // Vanilla Sword
        if(ConfigHandler.compat.rlcombat.spartanRandCritSweepProps.contains("any_sweep")) {
            return false;
        }
        if(ModLoadedUtil.spartanWeaponry.isLoaded()) {
            if(SpartanWeaponryUtil.getAnyWeaponPropertyFromList(weapon, ConfigHandler.compat.rlcombat.spartanRandCritSweepProps) != null) {
                return false;
            }
        }
        return isVanillaCrit;
    }

    @ModifyVariable(
            method = "attackTargetEntityItem",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;motionX:D", ordinal = 0),
            name = "isCrit"
    )
    private static boolean spartanCompat_rlCombatHelpers_attackTargetEntityItemCompatPost(boolean isVanillaCrit, @Local ItemStack weapon){
        return spartanCombat$wasVanillaCrit;
    }

    @ModifyExpressionValue(
            method = "attackTargetEntityItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/AxisAlignedBB;grow(DDD)Lnet/minecraft/util/math/AxisAlignedBB;")
    )
    private static AxisAlignedBB spartanCompat_rlCombatHelpers_attackTargetEntityItemSweepGrowCirclePre(AxisAlignedBB original){
        spartanCombat$targetSweepAABB = null;
        if(ConfigHandler.compat.rlcombat.sweepGrowCircle) {
            spartanCombat$targetSweepAABB = original;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "attackTargetEntityItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;getDistanceSq(Lnet/minecraft/entity/Entity;)D")
    )
    private static double spartanCompat_rlCombatHelpers_attackTargetEntityItemSweepAABBDistance(double original, EntityPlayer player,  @Local EntityLivingBase living){
        if(ConfigHandler.compat.rlcombat.sweepCircleBBRange) {
            original = EntityPartAttackedHelper.getBoundingBoxDistanceSq(player.getEntityBoundingBox(), living.getEntityBoundingBox());
        }
        return original;
    }

    @Definition(id = "reach", local = @Local(type = double.class, name = "reach"))
    @Expression("reach * reach")
    @ModifyExpressionValue(
            method = "attackTargetEntityItem",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private static double spartanCompat_rlCombatHelpers_attackTargetEntityItemSweepGrowCirclePost(double original, @Local(argsOnly = true) Entity targetEntity, @Local AxisAlignedBB sweepingAABB){
        if(spartanCombat$targetSweepAABB != null) {
            double dx = ((sweepingAABB.maxX - sweepingAABB.minX) - (spartanCombat$targetSweepAABB.maxX - spartanCombat$targetSweepAABB.minX)) / 2.0D;
            double dy = ((sweepingAABB.maxY - sweepingAABB.minY) - (spartanCombat$targetSweepAABB.maxY - spartanCombat$targetSweepAABB.minY)) / 2.0D;
            double dz = ((sweepingAABB.maxZ - sweepingAABB.minZ) - (spartanCombat$targetSweepAABB.maxZ - spartanCombat$targetSweepAABB.minZ)) / 2.0D;

            // Find highest delta distance
            dx = Math.max(dx, dz);
            dx = Math.max(dx, dy);
            dx *= ConfigHandler.compat.rlcombat.sweepGrowCircleFactor;

            original = Math.sqrt(original);
            original += dx;
            original *= original;
        }
        return original;
    }
}
