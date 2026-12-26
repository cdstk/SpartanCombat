package spartancombat.mixin.bettersurvival.itemtraits;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mujmajnkraft.bettersurvival.BetterSurvival;
import com.mujmajnkraft.bettersurvival.integration.InFCompat;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import spartancombat.config.ConfigHandler;
import spartancombat.config.data.PotionEffectEntry;

@Mixin(ItemHammer.class)
public abstract class ItemHammer_ConfigMixin {

    @Inject(
            method = "onItemUse",
            at = @At("HEAD"),
            cancellable = true
    )
    private void spartanCombat_betterSurvivalItemHammer_onItemUseServerOnly(EntityPlayer playerIn, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ, CallbackInfoReturnable<EnumActionResult> cir){
        if(worldIn.isRemote) {
            if(hand == EnumHand.OFF_HAND) cir.setReturnValue(EnumActionResult.FAIL);

            Vec3d config = ConfigHandler.compat.betterSurvival.hammerGroundSlamCost;
            if(config.z != 0.0D && playerIn.getCooledAttackStrength(0.0F) <= config.z)
                cir.setReturnValue(EnumActionResult.FAIL);

            cir.setReturnValue(EnumActionResult.SUCCESS);
        }
    }

    @ModifyExpressionValue(
            method = "onItemUse",
            at = @At(value = "INVOKE", target = "Lcom/mujmajnkraft/bettersurvival/items/ItemCustomWeapon;getAttackDamage()F", remap = false)
    )
    private float spartanCombat_betterSurvivalItemHammer_onItemUseRangeRadius(float value){
        return (float) (value * ConfigHandler.compat.betterSurvival.hammerGroundSlam.z);
    }

    @ModifyConstant(
            method = "onItemUse",
            constant = @Constant(doubleValue = 9.0)
    )
    private double spartanCombat_betterSurvivalItemHammer_onItemUseRangeAABB(double constant, @Local(name = "d") float slamRange){
        return slamRange;
    }

    @ModifyConstant(
            method = "onItemUse",
            constant = @Constant(floatValue = 2.0F, ordinal = 0)
    )
    private float spartanCombat_betterSurvivalItemHammer_onItemUseRangeDamageCircle(float constant, @Local(name = "d") float slamRange){
        return slamRange;
    }

    @ModifyConstant(
            method = "onItemUse",
            constant = @Constant(floatValue = 2.0F),
            slice = @Slice(
                            from = @At(value = "CONSTANT", args = "floatValue=2.0", ordinal = 2),
                            to = @At(value = "CONSTANT", args = "floatValue=2.0", ordinal = 3)
                    )
    )
    private float spartanCombat_betterSurvivalItemHammer_onItemUseRangeBlockCircle(float constant, @Local(name = "d") float slamRange){
        return slamRange;
    }

    @ModifyArg(
            method = "onItemUse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"),
            index = 1
    )
    private float spartanCombat_betterSurvivalItemHammer_onItemUseSlamDamage(float amount, @Local(argsOnly = true) EntityPlayer playerIn, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) EnumHand hand, @Local(name = "d") float range, @Local EntityLivingBase target){
        Vec3d config = ConfigHandler.compat.betterSurvival.hammerGroundSlam;
        if(config.x != -1.0D) {
            IAttributeInstance attribute = playerIn.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
            double distFactor = target.getDistanceSq(pos) / (range * range);
            distFactor = 1.0D - distFactor;
            if(attribute != null) {
                double slamDamage = (attribute.getAttributeValue() * (1.0D + config.x)) + config.y;
                slamDamage *= distFactor;
                amount = (float) slamDamage;
            }
            if(ConfigHandler.compat.betterSurvival.hammerGroundSlamIaFEffects && BetterSurvival.isIafLoaded) {
                amount += (float) (distFactor * InFCompat.getMaterialModifier(playerIn.getHeldItem(hand), target, playerIn));
            }
        }
        return amount;
    }

    @ModifyArg(
            method = "onItemUse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V")
    )
    private PotionEffect spartanCombat_betterSurvivalItemHammer_onItemUseSlamStun(PotionEffect potioneffectIn){
        PotionEffectEntry stun = ConfigHandler.compat.betterSurvival.hammerStun;
        return stun.getPotionEffect() != null ? new PotionEffect(stun.getPotionEffect()) : potioneffectIn;
    }

    @ModifyExpressionValue(
            method = "onItemUse",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerCapabilities;allowEdit:Z")
    )
    private boolean spartanCombat_betterSurvivalItemHammer_onItemUseGriefFix(boolean allowEdit, EntityPlayer playerIn, World worldIn){
        if(ConfigHandler.compat.betterSurvival.hammerGroundSlamGriefFix) {
            allowEdit = allowEdit && ForgeEventFactory.getMobGriefingEvent(worldIn, playerIn);
        }
        return allowEdit;
    }

    @ModifyConstant(
            method = "onItemUse",
            constant = @Constant(intValue = 10)
    )
    private int spartanCombat_betterSurvivalItemHammer_onItemUseDura(int constant){
        return (int) ConfigHandler.compat.betterSurvival.hammerGroundSlamCost.x;
    }

    @ModifyConstant(
            method = "onItemUse",
            constant = @Constant(intValue = 200)
    )
    private int spartanCombat_betterSurvivalItemHammer_onItemUseCooldown(int constant){
        return (int) ConfigHandler.compat.betterSurvival.hammerGroundSlamCost.y;
    }
}
