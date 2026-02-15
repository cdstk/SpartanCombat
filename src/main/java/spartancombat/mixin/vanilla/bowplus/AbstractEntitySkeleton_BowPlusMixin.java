package spartancombat.mixin.vanilla.bowplus;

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
import net.minecraft.entity.projectile.EntityTippedArrow;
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
import spartancombat.compat.FishUndeadRisingUtil;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.handlers.ForgeConfigHandler;
import spartancombat.mixin.vanilla.IEntityTippedArrow_Accessor;
import spartancombat.util.IAbstractSkeleton_CustomBowProfileMixin;
import spartancombat.util.bowprofile.ICustomBowProfile;

import java.util.UUID;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractEntitySkeleton_BowPlusMixin extends EntityMob {

    @Unique
    private static final String UUID_WEAPON_RANGE = "a7c92128-9cd8-4309-9c94-352e3be1029b";
    @Unique
    private static final String CUSTOM_WEAPON_RANGE_MODIFIER = SpartanCombat.MODID + ":customWeaponRange";
    @Unique
    private AttributeModifier spartanCombat$customWeaponRange;

    @Shadow @Final private EntityAIAttackRangedBow<AbstractSkeleton> aiArrowAttack;

    @Shadow protected abstract EntityArrow getArrow(float p_190726_1_);

    public AbstractEntitySkeleton_BowPlusMixin(World world) {
        super(world);
    }

    @Inject(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;removeTask(Lnet/minecraft/entity/ai/EntityAIBase;)V", ordinal = 0)
    )
    private void spartanCombat_vanillaAbstractSkeleton_setCombatTaskRemoveRangeBonus(CallbackInfo ci) {
        if(this.spartanCombat$customWeaponRange != null) {
            IAttributeInstance followRange = this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.FOLLOW_RANGE);
            if (followRange.hasModifier(spartanCombat$customWeaponRange)) followRange.removeModifier(spartanCombat$customWeaponRange);
        }
    }

    @ModifyArg(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAIAttackRangedBow;setAttackCooldown(I)V")
    )
    private int spartanCombat_vanillaAbstractSkeleton_setCombatTaskModifyForLongbow(int cooldown) {
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingSpartanLongbowBow(this)){
            this.spartanCombat$applyBonusFollowRange(SpartanWeaponryUtil.getMaxVelocity(this.getHeldItemMainhand()));
            return (cooldown / 20) * SpartanWeaponryUtil.getAimAndLoadingTicks(this.getHeldItemMainhand());
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this)){
            this.spartanCombat$applyBonusFollowRange(FishUndeadRisingUtil.getMaxVelocity(this.getHeldItemMainhand()));
            return (cooldown / 20) * FishUndeadRisingUtil.getAimAndLoadingTicks(this.getHeldItemMainhand());
        }
        else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
            ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
            this.spartanCombat$applyBonusFollowRange(customBowProfile.getFollowRangeBonus());
            return (cooldown == 20 ? customBowProfile.getDrawTime() : 2 * customBowProfile.getDrawTime());
        }
        return cooldown;
    }

    @WrapOperation(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;addTask(ILnet/minecraft/entity/ai/EntityAIBase;)V", ordinal = 1)
    )
    private void spartanCombat_vanillaAbstractSkeleton_setCombatTaskCreateForCustomBow(EntityAITasks instance, int priority, EntityAIBase task, Operation<Void> original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this) && !SpartanWeaponryUtil.isHoldingSpartanLongbowBow(this)){
            ItemStack itemStack = this.getHeldItemMainhand();
            this.spartanCombat$applyBonusFollowRange(SpartanWeaponryUtil.getMaxVelocity(itemStack));

            int cooldown = SpartanWeaponryUtil.getAimAndLoadingTicks(itemStack);
            if(this.world.getDifficulty() != EnumDifficulty.HARD) cooldown *= 2;
            this.aiArrowAttack.setAttackCooldown(cooldown);

            original.call(instance, priority, this.aiArrowAttack);
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this)){
            ItemStack itemStack = this.getHeldItemMainhand();
            this.spartanCombat$applyBonusFollowRange(FishUndeadRisingUtil.getMaxVelocity(itemStack));

            int cooldown = SpartanWeaponryUtil.getAimAndLoadingTicks(itemStack);
            if(this.world.getDifficulty() != EnumDifficulty.HARD) cooldown *= 2;
            this.aiArrowAttack.setAttackCooldown(cooldown);

            original.call(instance, priority, this.aiArrowAttack);
        }
        else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
            ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
            this.spartanCombat$applyBonusFollowRange(customBowProfile.getFollowRangeBonus());

            int cooldown = customBowProfile.getDrawTime();
            if(this.world.getDifficulty() != EnumDifficulty.HARD) cooldown *= 2;
            this.aiArrowAttack.setAttackCooldown(cooldown);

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
    private void spartanCombat_vanillaAbstractSkeleton_attackEntityWithRangedAttackWithCustom(EntityArrow instance, double x, double y, double z, float velocity, float inaccuracy, Operation<Void> original, @Local(argsOnly = true) float distanceFactor){
        if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this)){
            SpartanWeaponryUtil.shootCustomBow(instance, x, y, z, velocity, inaccuracy, this, distanceFactor);
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this)){
            FishUndeadRisingUtil.shootCustomBow(instance, x, y, z, velocity, inaccuracy, this, distanceFactor);
        }
        else if(this instanceof IAbstractSkeleton_CustomBowProfileMixin && ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$hasCustomBowProfile()){
            ICustomBowProfile customBowProfile = ((IAbstractSkeleton_CustomBowProfileMixin) this).spartanCombat$getCustomBowProfile();
            instance.setDamage(instance.getDamage() * customBowProfile.getArrowDamageBonus());
            inaccuracy = customBowProfile.getInaccuracy();
            original.call(instance, x, y, z, velocity, inaccuracy);
        }
        else {
            original.call(instance, x, y, z, velocity, inaccuracy);
        }
    }

    @WrapOperation(
            method = "attackEntityWithRangedAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/AbstractSkeleton;playSound(Lnet/minecraft/util/SoundEvent;FF)V")
    )
    private void spartanCombat_vanillaAbstractSkeleton_attackEntityWithRangedAttackCustomSound(AbstractSkeleton instance, SoundEvent soundIn, float volume, float pitch, Operation<Void> original){
        if(ModLoadedUtil.isSpartanWeaponryLoaded()) soundIn = SpartanWeaponryUtil.getCustomShootSound(this.getHeldItemMainhand().getItem(), soundIn);
        if(ModLoadedUtil.isFishUndeadRisingLoaded()) soundIn = FishUndeadRisingUtil.getCustomShootSound(this.getHeldItemMainhand().getItem(), soundIn);
        original.call(instance, soundIn, volume, pitch);
    }

    @WrapOperation(
            method = "attackEntityWithRangedAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/AbstractSkeleton;getArrow(F)Lnet/minecraft/entity/projectile/EntityArrow;")
    )
    private EntityArrow spartanCombat_vanillaAbstractSkeleton_getArrowForCustom(AbstractSkeleton instance, float distanceFactor, Operation<EntityArrow> original){
        // Call getArrow override to check for (wither shoots flamed, stray shoots slowness tipped, forsaken shoots fur:fragile tipped)
        EntityArrow vanillaArrow = this.getArrow(distanceFactor);
        ItemStack offhandStack = this.getHeldItemOffhand();

        if(offhandStack.getItem() instanceof ItemArrow){
            EntityArrow offHandArrow = ((ItemArrow) offhandStack.getItem()).createArrow(this.world, offhandStack, this);
//            offHandArrow.setEnchantmentEffectsFromEntity(this, (float) ((offHandArrow.getDamage() / 2F) / distanceFactor));
            offHandArrow.setEnchantmentEffectsFromEntity(this, distanceFactor);

            if(vanillaArrow instanceof IEntityTippedArrow_Accessor){
                if(ModLoadedUtil.isSpartanWeaponryLoaded()){
                    SpartanWeaponryUtil.addPotionEffectsToArrow(
                            offHandArrow,
                            ((IEntityTippedArrow_Accessor) vanillaArrow).spartanCombat$getCustomPotionEffects()
                    );
                }
                else if(offHandArrow instanceof EntityTippedArrow){
                    ((IEntityTippedArrow_Accessor) vanillaArrow).spartanCombat$getCustomPotionEffects().forEach(potionEffect -> {
                        ((EntityTippedArrow) offHandArrow).addEffect(potionEffect);
                    });
                }
            }

            return offHandArrow;
        }
        else if(ModLoadedUtil.isSpartanWeaponryLoaded() && SpartanWeaponryUtil.isHoldingAnySpartanRanged(this)){
            EntityArrow spartanArrow = SpartanWeaponryUtil.getCustomArrow(this, distanceFactor);
            if(spartanArrow == null){
                spartanArrow = vanillaArrow;
            }
            else if (vanillaArrow instanceof IEntityTippedArrow_Accessor) {
                SpartanWeaponryUtil.addPotionEffectsToArrow(
                        spartanArrow,
                        ((IEntityTippedArrow_Accessor) vanillaArrow).spartanCombat$getCustomPotionEffects()
                );
            }
            return spartanArrow;
        }
        else if(ModLoadedUtil.isFishUndeadRisingLoaded() && FishUndeadRisingUtil.isHoldingAnyFURRanged(this)){
            EntityArrow fishUndeadArrow = FishUndeadRisingUtil.getCustomArrow(this, distanceFactor);
            if(fishUndeadArrow != null) return fishUndeadArrow;
        }
        return vanillaArrow;
    }

    @Unique
    private void spartanCombat$applyBonusFollowRange(double maxVelocityMultiplier){
        if(!ForgeConfigHandler.spartanWeaponry.enableFollowRangeBonus) return;
        if(maxVelocityMultiplier <= 1) return;

        IAttributeInstance followRange = this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.FOLLOW_RANGE);
        if(this.spartanCombat$customWeaponRange == null){
            this.spartanCombat$customWeaponRange = new AttributeModifier(
                    UUID.fromString(UUID_WEAPON_RANGE),
                    CUSTOM_WEAPON_RANGE_MODIFIER,
                    maxVelocityMultiplier - 1,
                    1
            );
        }
        if(!followRange.hasModifier(this.spartanCombat$customWeaponRange)) followRange.applyModifier(this.spartanCombat$customWeaponRange);
    }
}
