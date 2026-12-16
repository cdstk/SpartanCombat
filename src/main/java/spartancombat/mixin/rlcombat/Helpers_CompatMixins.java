package spartancombat.mixin.rlcombat;

import bettercombat.mod.util.Helpers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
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
}
