package spartancombat.compat;

import com.oblivioussp.spartanweaponry.entity.projectile.EntityBolt;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBoltSpectral;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBoltTipped;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBoomerang;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrowingAxe;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrowingKnife;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownJavelin;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.item.ItemBolt;
import com.oblivioussp.spartanweaponry.item.ItemBoomerang;
import com.oblivioussp.spartanweaponry.item.ItemCrossbow;
import com.oblivioussp.spartanweaponry.item.ItemJavelin;
import com.oblivioussp.spartanweaponry.item.ItemLongbow;
import com.oblivioussp.spartanweaponry.item.ItemThrowingAxe;
import com.oblivioussp.spartanweaponry.item.ItemThrowingKnife;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.Quaternion;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntitySpectralArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;
import spartancombat.SpartanCombat;
import spartancombat.mixin.spartanweaponry.IItemCrossbow_Mixin;
import spartancombat.mixin.spartanweaponry.IItemThrowingWeapon_Mixin;
import spartancombat.mixin.vanilla.IAbstractSkeleton_Mixin;

import static com.oblivioussp.spartanweaponry.item.ItemCrossbow.NBT_IS_LOADED;
import static com.oblivioussp.spartanweaponry.item.ItemCrossbow.nbtAmmoStack;

public abstract class SpartanWeaponryUtil {

    public static boolean isHoldingSpartanLongbowBow(EntityLiving shooter){
        return !shooter.getHeldItemMainhand().isEmpty() && shooter.getHeldItemMainhand().getItem() instanceof ItemLongbow;
    }

    public static boolean isHoldingAnySpartanRanged(EntityLiving shooter){
        if(!shooter.getHeldItemMainhand().isEmpty()){
            Item item = shooter.getHeldItemMainhand().getItem();
            if(item instanceof ItemLongbow) return true;
            else if(item instanceof IItemCrossbow_Mixin) return true;
            else if(item instanceof IItemThrowingWeapon_Mixin) return true;
        }
        return false;
    }

    public static double getMaxVelocity(ItemStack itemStack){
        if(itemStack.getItem() instanceof ItemLongbow) return ((ItemLongbow) itemStack.getItem()).getMaxArrowSpeed();
        else if(itemStack.getItem() instanceof ItemCrossbow) return ((ItemCrossbow)itemStack.getItem()).getBoltSpeed();
        else if(itemStack.getItem() instanceof IItemThrowingWeapon_Mixin){
            return ((IItemThrowingWeapon_Mixin)itemStack.getItem())
                    .accessorThrowVelocity()
                    * ((EnchantmentHelper.getEnchantmentLevel(EnchantmentRegistrySW.THROWING_RANGE, itemStack) * 0.2f)
                    + 1
            );
        }
        return 3.0D; // Vanilla Bow for player
    }

    public static double getDistanceFactorVelocity(ItemStack itemStack){
        if(itemStack.getItem() instanceof ItemThrowingWeapon) return 0;
        return getMaxVelocity(itemStack);
    }

    public static int getAimAndLoadingTicks(ItemStack itemStack){
        if(itemStack.getItem() instanceof ItemCrossbow){
            boolean loadedBefore = NBTHelper.getBoolean(itemStack, ItemCrossbow.NBT_IS_LOADED);
            NBTHelper.setBoolean(itemStack, ItemCrossbow.NBT_IS_LOADED, false);
            int cooldown = itemStack.getItem().getMaxItemUseDuration(itemStack) + ((ItemCrossbow)itemStack.getItem()).getAimTicks(itemStack);
            NBTHelper.setBoolean(itemStack, ItemCrossbow.NBT_IS_LOADED, loadedBefore);

            return cooldown;
        }
        return getDrawSpeedTicks(itemStack); // Bows Load and Draw simultaneously
    }

    public static int getDrawSpeedTicks(ItemStack itemStack){
        if(itemStack.getItem() instanceof ItemLongbow) return ((ItemLongbow) itemStack.getItem()).getDrawTicks();
        else if(itemStack.getItem() instanceof ItemCrossbow){
            return NBTHelper.getBoolean(itemStack, ItemCrossbow.NBT_IS_LOADED) ?
                    ((ItemCrossbow)itemStack.getItem()).getAimTicks(itemStack) :
                    itemStack.getItem().getMaxItemUseDuration(itemStack);
        }
        else if(itemStack.getItem() instanceof ItemThrowingWeapon) return ((ItemThrowingWeapon)itemStack.getItem()).getMaxChargeTicks(itemStack);
        return 20; // Vanilla Bow
    }

    public static void resetCustomBow(ItemStack itemStack){
        if(itemStack.getItem() instanceof ItemCrossbow) {
            NBTHelper.setBoolean(itemStack, NBT_IS_LOADED, false);
            NBTHelper.setTagCompound(itemStack, nbtAmmoStack, new NBTTagCompound());
        }
    }

    public static void shootCustomBow(EntityArrow entityArrow, double x, double y, double z, float velocity, float inaccuracy, EntityLiving shooter, float distanceFactor){
        ItemStack itemStack = shooter.getHeldItemMainhand();
        if (itemStack.getItem() instanceof ItemLongbow){
            entityArrow.shoot(
                    x,
                    y,
                    z,
                    velocity * ((ItemLongbow)itemStack.getItem()).getMaxArrowSpeed(),
                    inaccuracy * 0.5F
            );
        }
        else if (itemStack.getItem() instanceof IItemCrossbow_Mixin){
            int shots = 1;
            NBTTagCompound nbtLoadedBolt = NBTHelper.getTagCompound(itemStack, ItemCrossbow.nbtAmmoStack);
            if(nbtLoadedBolt.hasKey("Count") && nbtLoadedBolt.getInteger("Count") > 1){
                shots = 3;
            }

            float projectileAngle = 0F;
            Vec3d lookVec = shooter.getLook(1.0F);
            Vec3d vector = new Vec3d(lookVec.x, lookVec.y, lookVec.z);
            for(int i = 0; i < shots; i++){
                if(projectileAngle != 0F){
                    Vec3d shooterUpVec = ((IItemCrossbow_Mixin)itemStack.getItem()).invokeCalculateEntityViewVector(
                            shooter.rotationPitch - 90.0f,
                            shooter.rotationYaw
                    );
                    Quaternion quat = new Quaternion(shooterUpVec, projectileAngle, true);
                    vector = quat.transformVector(lookVec);
                }

                EntityArrow entityBolt = entityArrow;
                if(projectileAngle != 0F && shooter instanceof IAbstractSkeleton_Mixin) {
                    entityBolt = ((IAbstractSkeleton_Mixin)shooter).invokeGetArrow(distanceFactor);
                }
                entityBolt.shoot(
                        vector.x,
                        vector.y,
                        vector.z,
                        velocity * ((ItemCrossbow) itemStack.getItem()).getBoltSpeed(),
                        0F
                );

                if(projectileAngle != 0F) shooter.world.spawnEntity(entityBolt);
                projectileAngle = (1 - 2 * i) * 10F;
            }
        }
        else if (itemStack.getItem() instanceof IItemThrowingWeapon_Mixin){
            int velocityBonus = EnchantmentHelper.getEnchantmentLevel(EnchantmentRegistrySW.THROWING_RANGE, itemStack);
            entityArrow.shoot(
                    shooter,
                    shooter.rotationPitch,
                    shooter.rotationYaw,
                    0.0F,
                    ((IItemThrowingWeapon_Mixin) itemStack.getItem()).accessorThrowVelocity() * ((velocityBonus * 0.2f) + 1),
                    0.5f
            );
        }
    }

    public static EntityArrow getCustomArrow(EntityLiving shooter, float distanceFactor){
        ItemStack itemStack = shooter.getHeldItemMainhand();

        if (itemStack.getItem() instanceof ItemCrossbow){
            ItemStack itemstack = shooter.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);

            if (itemstack.getItem() == ItemRegistrySW.boltSpectral) {
                EntityBoltSpectral entityBoltSpectral = new EntityBoltSpectral(shooter.world, shooter);
                entityBoltSpectral.setEnchantmentEffectsFromEntity(shooter, (float) (entityBoltSpectral.getDamage() * (distanceFactor / 2F)));
                return entityBoltSpectral;
            }
            else if (itemstack.getItem() instanceof ItemBolt) {
                EntityBolt entityBolt = ((ItemBolt) itemstack.getItem()).createBolt(shooter.world, itemstack, shooter);
                entityBolt.setEnchantmentEffectsFromEntity(shooter, (float) (entityBolt.getDamage() * (distanceFactor / 2F)));
                return entityBolt;
            }
            else {
                EntityBoltTipped entityBoltTipped = new EntityBoltTipped(shooter.world, shooter);
                entityBoltTipped.setEnchantmentEffectsFromEntity(shooter, (float) (entityBoltTipped.getDamage() * (distanceFactor / 2F)));

                if(itemstack.getItem() == ItemRegistrySW.boltTipped && entityBoltTipped instanceof EntityBoltTipped){
                    entityBoltTipped.setPotionEffect(itemstack);
                }

                return entityBoltTipped;
            }
        }
        else if (itemStack.getItem() instanceof ItemThrowingWeapon) {
            EntityThrownWeapon entityArrow = SpartanWeaponryUtil.createThrownWeaponEntity((ItemThrowingWeapon) itemStack.getItem(), shooter.world, shooter);
            SpartanWeaponryUtil.setThrownWeaponEnchantmentEffectsFromEntity(entityArrow, shooter, distanceFactor);
            return entityArrow;
        }
        else if(itemStack.getItem() instanceof ItemLongbow) {
            ItemStack itemstack = shooter.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND);

            if (itemstack.getItem() == Items.SPECTRAL_ARROW) {
                EntitySpectralArrow entityspectralarrow = new EntitySpectralArrow(shooter.world, shooter);
                entityspectralarrow.setEnchantmentEffectsFromEntity(shooter, distanceFactor);
                return entityspectralarrow;
            } else if (itemstack.getItem() instanceof ItemArrow) {
                EntityArrow entityArrow = ((ItemArrow) itemstack.getItem()).createArrow(shooter.world, itemstack, shooter);
                entityArrow.setEnchantmentEffectsFromEntity(shooter, (float) (entityArrow.getDamage() * (distanceFactor / 2F)));
                return entityArrow;
            }
        }
        return null;
    }

    public static SoundEvent getCustomShootSound(Item item, SoundEvent soundEvent){
        if (item instanceof ItemThrowingWeapon) return SoundRegistry.THROWING_WEAPON_THROW;
        if (item instanceof ItemCrossbow) return SoundRegistry.CROSSBOW_FIRE;
        return soundEvent;
    }

    public static EntityThrownWeapon createThrownWeaponEntity(ItemThrowingWeapon throwingWeapon, World world, EntityLivingBase shooter){
        if(throwingWeapon instanceof ItemBoomerang) return new EntityBoomerang(world, shooter);
        else if(throwingWeapon instanceof ItemJavelin) return new EntityThrownJavelin(world, shooter);
        else if(throwingWeapon instanceof ItemThrowingAxe) return new EntityThrowingAxe(world, shooter);
        else if(throwingWeapon instanceof ItemThrowingKnife) return new EntityThrowingKnife(world, shooter);
        else return new EntityThrownWeapon(world, shooter);
    }

    public static void setThrownWeaponEnchantmentEffectsFromEntity(EntityThrownWeapon entityThrownWeapon, EntityLivingBase shooter, float distanceFactor){
        ItemStack itemStack = shooter.getHeldItemMainhand();
        if(!(itemStack.getItem() instanceof ItemThrowingWeapon)) return;
        entityThrownWeapon.setWeapon(itemStack);

        double damageMultiplier = (((ItemThrowingWeapon) itemStack.getItem()).getThrownDamageMultiplier() - 1.0f) + 1.0f;
        entityThrownWeapon.setDamage(
            MathHelper.ceil((
                    (((ItemThrowingWeapon) itemStack.getItem()).getDirectAttackDamage() * (1.6F / 3F))
                    + 1.0D
                    + shooter.getRNG().nextGaussian() * 0.25D
                    + shooter.world.getDifficulty().getId() * 0.11F
                )
                * damageMultiplier
            )
        );

        // Apply enchantments as necessary
        int propulsion = EnchantmentHelper.getEnchantmentLevel(EnchantmentRegistrySW.THROWING_DAMAGE, itemStack);
        if (propulsion > 0) {
            entityThrownWeapon.setDamage(entityThrownWeapon.getDamage() + propulsion * 0.5D + 0.5D);
        }
        int knockback = EnchantmentHelper.getEnchantmentLevel(Enchantments.KNOCKBACK, itemStack);
        if (knockback > 0) {
            entityThrownWeapon.setKnockbackStrength(knockback);
        }
        if (EnchantmentHelper.getEnchantmentLevel(EnchantmentRegistrySW.THROWING_FIRE, itemStack) > 0) {
            entityThrownWeapon.setFire(100);
        }
    }
}
