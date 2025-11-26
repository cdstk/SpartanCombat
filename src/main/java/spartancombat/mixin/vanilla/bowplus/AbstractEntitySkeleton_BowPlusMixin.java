package spartancombat.mixin.vanilla.bowplus;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntitySpectralArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.SpartanCombat;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.handlers.ForgeConfigHandler;
import spartancombat.handlers.ForgeConfigProvider;
import spartancombat.util.bowprofile.ICustomBowProfile;

import java.util.UUID;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractEntitySkeleton_BowPlusMixin extends EntityMob {

    @Unique
    private static final String UUID_WEAPON_RANGE = "a7c92128-9cd8-4309-9c94-352e3be1029b";
    @Unique
    private static final String WEAPON_RANGE_MODIFIER = SpartanCombat.MODID + ":weaponRange";
    @Unique
    private AttributeModifier spartanCombat$weaponRange;
    @Unique
    private ICustomBowProfile spartanCombat$customBowProfile;

    @Shadow @Final private EntityAIAttackRangedBow<AbstractSkeleton> aiArrowAttack;

    public AbstractEntitySkeleton_BowPlusMixin(World world) {
        super(world);
    }

    @Inject(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;removeTask(Lnet/minecraft/entity/ai/EntityAIBase;)V", ordinal = 0)
    )
    private void spartanCombat_vanillaAbstractSkeleton_setCombatTaskRemoveRange(CallbackInfo ci) {
        spartanCombat$customBowProfile = ForgeConfigProvider.getCustomBowProfile(this.getHeldItemMainhand().getItem());
        if(this.spartanCombat$weaponRange != null) {
            IAttributeInstance followRange = this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.FOLLOW_RANGE);
            if (followRange.hasModifier(spartanCombat$weaponRange)) followRange.removeModifier(spartanCombat$weaponRange);
        }
    }

    @ModifyArg(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;setAttackCooldown(I)V")
    )
    private int spartanCombat_vanillaAbstractSkeleton_setCombatTaskModBow(int cooldown) {
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanLongbow(this)){
            this.spartanCombat$applyBonusFollowRange(SpartanWeaponryUtil.getMaxRangeVelocity(this.getHeldItemMainhand()));
            return (cooldown / 20) * SpartanWeaponryUtil.getCooldownTicks(this.getHeldItemMainhand());
        }
        else if(spartanCombat$customBowProfile != null){
            this.spartanCombat$applyBonusFollowRange(spartanCombat$customBowProfile.getFollowRangeBonus());
            return (cooldown == 20 ? spartanCombat$customBowProfile.getDrawTime() : 2 * spartanCombat$customBowProfile.getDrawTime());
        }
        return cooldown;
    }

    @WrapOperation(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;addTask(ILnet/minecraft/entity/ai/EntityAIBase;)V", ordinal = 1)
    )
    private void spartanCombat_vanillaAbstractSkeleton_setCombatTaskCustomBow(EntityAITasks instance, int priority, EntityAIBase task, Operation<Void> original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this) && !SpartanWeaponryUtil.isHoldingSpartanLongbow(this)){
            ItemStack itemStack = this.getHeldItemMainhand();
            double bonusRange = SpartanWeaponryUtil.getMaxRangeVelocity(itemStack) - 1;
            int cooldown = SpartanWeaponryUtil.getCooldownTicks(itemStack);

            if(this.world.getDifficulty() != EnumDifficulty.HARD) cooldown *= 2;
            this.aiArrowAttack.setAttackCooldown(cooldown);
            if(bonusRange != 0) this.spartanCombat$applyBonusFollowRange(bonusRange);

            original.call(instance, priority, this.aiArrowAttack);
        }
        else if(spartanCombat$customBowProfile != null){
            double bonusRange = spartanCombat$customBowProfile.getFollowRangeBonus() - 1;
            int cooldown = spartanCombat$customBowProfile.getDrawTime();

            if(this.world.getDifficulty() != EnumDifficulty.HARD) cooldown *= 2;
            this.aiArrowAttack.setAttackCooldown(cooldown);
            if(bonusRange != 0) this.spartanCombat$applyBonusFollowRange(bonusRange);

            original.call(instance, priority, this.aiArrowAttack);
        }
        else{
            original.call(instance, priority, task);
        }
    }

    @WrapOperation(
            method = "attackEntityWithRangedAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityArrow;shoot(DDDFF)V")
    )
    private void spartanCombat_vanillaAbstractSkeleton_attackEntityWithRangedAttackCustomBow(EntityArrow instance, double x, double y, double z, float velocity, float inaccuracy, Operation<Void> original, @Local(argsOnly = true) float distanceFactor){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this)){
            SpartanWeaponryUtil.shootCustomBow(instance, x, y, z, velocity, inaccuracy, this, distanceFactor);
        }
        if(spartanCombat$customBowProfile != null) {
            instance.setDamage(instance.getDamage() * spartanCombat$customBowProfile.getArrowDamageBonus());
            inaccuracy = spartanCombat$customBowProfile.getInaccuracy();
        }
        original.call(instance, x, y, z, velocity, inaccuracy);
    }

    @WrapOperation(
            method = "attackEntityWithRangedAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/AbstractSkeleton;playSound(Lnet/minecraft/util/SoundEvent;FF)V")
    )
    private void spartanCombat_vanillaAbstractSkeleton_attackEntityWithRangedAttackCustomBowSound(AbstractSkeleton instance, SoundEvent soundIn, float volume, float pitch, Operation<Void> original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded()) soundIn = SpartanWeaponryUtil.getCustomShootSound(this.getHeldItemMainhand().getItem(), soundIn);
        original.call(instance, soundIn, volume, pitch);
    }

    @WrapMethod(
            method = "getArrow"
    )
    private EntityArrow spartanCombat_vanillaAbstractSkeleton_getArrowCustomBow(float distanceFactor, Operation<EntityArrow> original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanCustomBow(this)){
            EntityArrow entityArrow = SpartanWeaponryUtil.getCustomArrow(this, distanceFactor);
            if(entityArrow != null) return entityArrow;
        }
        else if(ForgeConfigHandler.skeletonAI.exampleServerOption) {
            ItemStack itemstack = this.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);

            if (itemstack.getItem() == Items.SPECTRAL_ARROW) {
                EntitySpectralArrow entityspectralarrow = new EntitySpectralArrow(this.world, this);
                entityspectralarrow.setEnchantmentEffectsFromEntity(this, distanceFactor);
                return entityspectralarrow;
            } else if (itemstack.getItem() instanceof ItemArrow) {
                EntityArrow entityArrow = ((ItemArrow) itemstack.getItem()).createArrow(this.world, itemstack, this);
                entityArrow.setEnchantmentEffectsFromEntity(this, (float) (entityArrow.getDamage() * (distanceFactor / 2F)));
                return entityArrow;
            } else {
                EntityArrow entityarrow = original.call(distanceFactor);

                if (itemstack.getItem() == Items.TIPPED_ARROW && entityarrow instanceof EntityTippedArrow) {
                    ((EntityTippedArrow) entityarrow).setPotionEffect(itemstack);
                }

                return entityarrow;
            }
        }
        return original.call(distanceFactor);
    }

    @Unique
    private void spartanCombat$applyBonusFollowRange(double bonusRange){
        IAttributeInstance followRange = this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.FOLLOW_RANGE);
        if(this.spartanCombat$weaponRange == null){
            this.spartanCombat$weaponRange = new AttributeModifier(
                    UUID.fromString(UUID_WEAPON_RANGE),
                    WEAPON_RANGE_MODIFIER,
                    bonusRange,
                    1
            );
        }
        if(!followRange.hasModifier(this.spartanCombat$weaponRange)) followRange.applyModifier(this.spartanCombat$weaponRange);
    }
}
