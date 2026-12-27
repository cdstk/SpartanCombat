package spartancombat.compat;

import com.google.common.collect.Sets;
import com.mujmajnkraft.bettersurvival.BetterSurvival;
import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.INunchakuCombo;
import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.NunchakuComboProvider;
import com.mujmajnkraft.bettersurvival.config.ForgeConfigHandler;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentSpecialBonus;
import com.mujmajnkraft.bettersurvival.init.ModEnchantments;
import com.mujmajnkraft.bettersurvival.integration.InFCompat;
import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemCustomShield;
import com.mujmajnkraft.bettersurvival.items.ItemCustomWeapon;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentThorns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import spartancombat.SpartanCombat;
import spartancombat.Tags;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.compat.bettersurvival.BetterSurvivalHandler;
import spartancombat.config.ConfigHandler;
import spartancombat.config.data.PotionEffectEntry;
import spartancombat.config.data.SoundEffectEntry;
import spartancombat.config.data.bettersurvival.BSSpartanEnchantEntry;
import spartancombat.mixin.vanilla.IEntityLivingBase_Mixin;
import spartancombat.mixin.vanilla.IEntityLiving_Mixin;
import spartancombat.util.EntityPartAttackedHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BetterSurvivalUtil {

    public static final String WEAPON_TYPE_CONFIG_KEY = "Weapon Trait Type";

    private static AttributeModifier SHIELD_KNOCKBACK = new AttributeModifier(ItemCustomShield.knockbackModifierUUID, "shield_knockback_adjustment", 1, 0);

    //Copy of EntityPlayer.canBlockDamageSource with a few changes to work with custom shields
    public static boolean canShieldDamage(DamageSource damageSourceIn, EntityLivingBase entity) {
        Vec3d vec3d = damageSourceIn.getDamageLocation();

        if (vec3d != null) {
            Vec3d vec3d1 = entity.getLook(1.0F);
            Vec3d vec3d2 = vec3d.subtractReverse(new Vec3d(entity.posX, entity.posY, entity.posZ)).normalize();
            vec3d2 = new Vec3d(vec3d2.x, 0.0D, vec3d2.z);

            return vec3d2.dotProduct(vec3d1) < 0.0D;
        }

        return false;
    }

    /** Spartan Backstab is independent **/
    public static float getBackstabMultiplier(EntityLivingBase user, Entity target, ItemStack itemStack) {
        double bonus = 1.0D;
        if(itemStack.getItem() instanceof ItemDagger) bonus += ConfigHandler.compat.betterSurvival.assassinateDamageDagger;
        if(BSSpartanEnchantEntry.hasBetterSurvivalTrait(itemStack, EnchantmentSpecialBonus.EnumWeaponType.DAGGER.name(), ConfigHandler.compat.betterSurvival.enchantmentSpartanProps)) {
            bonus += ConfigHandler.compat.betterSurvival.assassinateDamageDagger;
        }

        Vec3d config = ConfigHandler.compat.betterSurvival.assassinateDamage;
        bonus += config.x;
        int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.assassinate, itemStack);
        bonus += (enchLevel * config.y);

        if(bonus > 1.0D) {
            if(MathHelper.abs(MathHelper.wrapDegrees(target.rotationYaw - user.rotationYaw)) <= config.z) {
                return (float) bonus;
            }
        }
        return 1.0F;
    }

    public static float getPenetrationAmount(EntityLivingBase attacker) {
        int enchLevel = EnchantmentHelper.getMaxEnchantmentLevel(ModEnchantments.penetration, attacker);
        if(enchLevel > 0) {
            Vec3d config = ConfigHandler.compat.betterSurvival.penetrationDamage;
            return (float) Math.min(config.x + ((enchLevel + config.y) * config.z), 1.0D);
        }
        return 0.0F;
    }

    // Generic Handler, does not replace original handler unlike other Generic Trait mixins
    // Intended to affect DDD and ShieldBreak
    public static float onShieldAbsorbAttack(EntityLivingBase wielder, EnumHand enumHand, DamageSource source, float amount) {
        ItemStack shieldStack = wielder.getHeldItem(enumHand);
        if (amount > 0.0F && canShieldDamage(source, wielder)) {
            boolean isBSShield = shieldStack.getItem() instanceof ItemCustomShield;
            float blockingPower = isBSShield
                    ? ((ItemCustomShield) shieldStack.getItem()).blockpower
                    : (float) ConfigHandler.compat.betterSurvival.shieldBlockingPower.z;

            if (!source.isUnblockable()) {
                if (isBSShield && wielder instanceof EntityPlayer) {
                    wielder.world.setEntityState(wielder, (byte) 29);
                    applyShieldUseDurability((EntityPlayer) wielder, enumHand, amount);
                }
                int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.blockpower, shieldStack);
                if(enchLevel > 0 || isBSShield) {
                    amount *= (1.0F - blockingPower) / (1.0F + enchLevel);
                }
                if (!source.isProjectile()) {
                    Entity entity = source.getImmediateSource();
                    if (entity instanceof EntityLivingBase) {
                        if(isBSShield) ((EntityLivingBase) entity).knockBack(wielder, 0.5F, wielder.posX - entity.posX, wielder.posZ - entity.posZ);
                        applyReflectionEnchantment(entity, wielder, shieldStack);
                    }
                }
            }
            //Works partially against magic too with spellshield ench
            else if (source.isMagicDamage()) {
                int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.spellshield, shieldStack);
                if (enchLevel > 0) {
                    if (wielder instanceof EntityPlayer) {
                        wielder.world.setEntityState(wielder, (byte) 29);
                        applyShieldUseDurability((EntityPlayer) wielder, enumHand, amount);
                    }
                    amount *= 1.0F - (blockingPower * (enchLevel * ConfigHandler.compat.betterSurvival.shieldSpellShield));
                }
            }
        }
        return amount;
    }

    // Other Combo Config is in mixins
    public static void onComboAttack(EntityLivingBase attacker, ItemStack itemStack) {
        INunchakuCombo combo = attacker.getCapability(NunchakuComboProvider.NUNCHAKUCOMBO_CAP, null);
        if(combo != null) {
            double bonus = 0.0D;
            if(itemStack.getItem() instanceof ItemNunchaku) bonus += ConfigHandler.compat.betterSurvival.comboDamageNunchaku;
            if(BSSpartanEnchantEntry.hasBetterSurvivalTrait(itemStack, EnchantmentSpecialBonus.EnumWeaponType.NUNCHAKU.name(), ConfigHandler.compat.betterSurvival.enchantmentSpartanProps)) {
                bonus += ConfigHandler.compat.betterSurvival.comboDamageNunchaku;
            }

            Vec3d config = ConfigHandler.compat.betterSurvival.comboDamage;
            int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.combo, itemStack);
            bonus += config.x + (enchLevel * config.y);
            combo.setComboPower((float) (combo.getComboPower() + bonus));
        }
    }

    public static float getComboMultiplier(EntityLivingBase attacker) {
        INunchakuCombo combo = attacker.getCapability(NunchakuComboProvider.NUNCHAKUCOMBO_CAP, null);
        return combo == null ? 0.0F : combo.getComboPower();
    }

    public static void onCleaveTarget(ItemStack itemStack, EntityPlayer attacker, EntityLivingBase target, EnumHand hand) {
        Vec3d damageConfig = ConfigHandler.compat.betterSurvival.battleAxeCleave;
        Vec3d costConfig = ConfigHandler.compat.betterSurvival.battleAxeCleaveCost;
        if(damageConfig.x == -1.0D) return;
        World world = attacker.world;

        IAttributeInstance atkDmg = attacker.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if(ModLoadedUtil.rlCombat.isLoaded()) {
            if(!world.isRemote) {
                if(atkDmg != null && atkDmg.getModifier(SpartanCombatAPI.getBSAxeCleaveUUID()) == null) {
                    atkDmg.applyModifier(new AttributeModifier(
                            SpartanCombatAPI.getBSAxeCleaveUUID(),
                            Tags.MODID + "cleave",
                            damageConfig.x,
                            2
                    ));
                }
            }
            else {
                SpartanCombat.PROXY.playerAttackWithCurrentItem(attacker);
            }
        }
        else if(!world.isRemote) {
            if(atkDmg != null) {
                float configMult = (float) (1.0D - damageConfig.x);
                float sweepingDamage = (float) (1.0D + (configMult * atkDmg.getAttributeValue()));

                AxisAlignedBB sweepingAABB = target.getEntityBoundingBox().grow(1.0D + damageConfig.y, 0.25D + damageConfig.z, 1.0D + damageConfig.y);
                DamageSource sweepingDamageSource = DamageSource.causePlayerDamage(attacker);

                for(EntityLivingBase living : attacker.world.getEntitiesWithinAABB(EntityLivingBase.class, sweepingAABB)) {
                    if(living != attacker && !attacker.isOnSameTeam(living)) {
                        if(itemStack.getItem() instanceof ItemCustomWeapon) {
                            if(ConfigHandler.compat.betterSurvival.battleAxeCleaveIaFEffects && BetterSurvival.isIafLoaded) {
                                sweepingDamage += configMult * InFCompat.getMaterialModifier(itemStack, target, attacker);
                            }
                        }
                        living.knockBack(attacker, 0.4F, MathHelper.sin((float) (attacker.rotationYaw * Math.PI / 180D)), -MathHelper.cos((float) (attacker.rotationYaw * Math.PI / 180D)));
                        living.attackEntityFrom(sweepingDamageSource, sweepingDamage);

                        if(applyDisarmEquipment(attacker, living, living != target) == null) {
                            applyCleaveBleed(living);
                        }
                    }
                }
                attacker.spawnSweepParticles();
            }
        }

        if (!attacker.isCreative()) {
            attacker.getHeldItem(hand).damageItem((int) costConfig.x, attacker);
        }

        if (!attacker.capabilities.isCreativeMode) {
            attacker.getCooldownTracker().setCooldown(itemStack.getItem(), (int) costConfig.y);
        }

        SoundEffectEntry sfx = ConfigHandler.compat.betterSurvival.battleAxeCleaveSfx;
        if(sfx.getSoundEvent() != null)
            attacker.world.playSound(null, attacker.posX, attacker.posY, attacker.posZ, sfx.getSoundEvent(), sfx.category, sfx.volume, sfx.pitch);
    }

    public static boolean onDisarmHit(EntityLivingBase attacker, EntityLivingBase target, ItemStack itemStack) {
        float disarmChance = itemStack.getItem() instanceof ItemBattleAxe ? ForgeConfigHandler.weapons.disarmBaseChance : 0.0F;
        if(disarmChance < 1.0F && BSSpartanEnchantEntry.hasBetterSurvivalTrait(itemStack, EnchantmentSpecialBonus.EnumWeaponType.BATTLEAXE.name(), ConfigHandler.compat.betterSurvival.enchantmentSpartanProps)) {
            disarmChance = ForgeConfigHandler.weapons.disarmBaseChance;
        }

        int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.disarm, itemStack);
        disarmChance += enchLevel * ForgeConfigHandler.weapons.disarmModifier;

        if(attacker.world.rand.nextFloat() < disarmChance) {
            return applyDisarmEquipment(attacker, target, false) == null;
        }
        return false;
    }

    public static void onBashHit(EntityLivingBase attacker, EntityLivingBase target, ItemStack itemStack) {
        float stunChance = itemStack.getItem() instanceof ItemHammer ? ForgeConfigHandler.weapons.stunBaseChance : 0.0F;
        if(BSSpartanEnchantEntry.hasBetterSurvivalTrait(itemStack, EnchantmentSpecialBonus.EnumWeaponType.HAMMER.name(), ConfigHandler.compat.betterSurvival.enchantmentSpartanProps)) {
            stunChance = ForgeConfigHandler.weapons.stunBaseChance;
        }

        int enchLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.bash, itemStack);
        stunChance += enchLevel * ForgeConfigHandler.weapons.bashModifier;

        if(attacker.world.rand.nextFloat() < stunChance) {
            PotionEffectEntry stun = ConfigHandler.compat.betterSurvival.bashStun;
            if(stun.getPotionEffect() != null) target.addPotionEffect(new PotionEffect(stun.getPotionEffect()));
        }
    }

    public static void applyDisarmBleed(EntityLivingBase victim) {
        PotionEffectEntry bleed = ConfigHandler.compat.betterSurvival.disarmBleed;
        if(bleed.getPotionEffect() != null) {
            victim.addPotionEffect(new PotionEffect(bleed.getPotionEffect()));
            BetterSurvivalHandler.setBleedIgnoreImmunity(ConfigHandler.compat.betterSurvival.disarmBleedIgnoreImmunity);
        }
    }

    public static void applyCleaveBleed(EntityLivingBase victim) {
        PotionEffectEntry bleed = ConfigHandler.compat.betterSurvival.battleAxeBleed;
        if(bleed.getPotionEffect() != null) {
            victim.addPotionEffect(new PotionEffect(bleed.getPotionEffect()));
            BetterSurvivalHandler.setBleedIgnoreImmunity(ConfigHandler.compat.betterSurvival.battleAxeBleedIgnoreImmunity);
        }
    }

    public static EntityEquipmentSlot applyDisarmEquipment(EntityLivingBase attacker, EntityLivingBase target, boolean randomArmor) {
        EntityEquipmentSlot slot = null;
        Set<EntityEquipmentSlot> configSlots = Sets.newLinkedHashSet(ConfigHandler.compat.betterSurvival.disarmSlots);

        if(!target.getHeldItemMainhand().isEmpty() && configSlots.contains(EntityEquipmentSlot.MAINHAND))
            slot = EntityEquipmentSlot.MAINHAND;
        else if(!target.getHeldItemOffhand().isEmpty() && configSlots.contains(EntityEquipmentSlot.OFFHAND))
            slot = EntityEquipmentSlot.OFFHAND;

        if(slot == null) {
            if(ConfigHandler.compat.betterSurvival.disarmBodyPart && !randomArmor) {
                EntityEquipmentSlot slotHit = EntityPartAttackedHelper.getSlotTypeForHitScan(attacker, target);
                if(slotHit != null && configSlots.contains(slotHit)) {
                    if(!target.getItemStackFromSlot(slotHit).isEmpty()) {
                        slot = slotHit;
                    }
                }
            }
            else {
                configSlots.remove(EntityEquipmentSlot.MAINHAND);
                configSlots.remove(EntityEquipmentSlot.OFFHAND);
                List<EntityEquipmentSlot> list = new ArrayList<>(configSlots);

                while (!list.isEmpty()) {
                    int index = target.world.rand.nextInt(list.size());
                    slot = list.get(index);
                    list.remove(index);

                    if(target.getItemStackFromSlot(slot).isEmpty()) {
                        slot = null;
                    }
                    else {
                        list.clear();
                    }
                }
            }
        }

        if(slot != null) {
            ItemStack dropStack = ItemStack.EMPTY;
            if(target instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) target;
                InventoryPlayer inventory = player.inventory;
                switch (slot) {
                    case MAINHAND: dropStack = inventory.decrStackSize(inventory.currentItem, 1); break;
                    case OFFHAND: dropStack = inventory.decrStackSize(inventory.getSizeInventory() - 1, 1); break;
                    case HEAD:
                    case CHEST:
                    case LEGS:
                    case FEET: dropStack = inventory.decrStackSize(inventory.getSizeInventory() - 5 + slot.getIndex(), 1); break;
                }

                EntityItem drop = player.dropItem(dropStack, false);
                if(drop != null) {
                    drop.setPickupDelay(40);
                }
            }
            else if(target instanceof IEntityLiving_Mixin) {
                dropStack = target.getItemStackFromSlot(slot);

                target.setItemStackToSlot(slot, ItemStack.EMPTY);

                float lootChance = 0.0F;
                switch (slot.getSlotType()) {
                    case HAND: lootChance = ((IEntityLiving_Mixin) target).spartanCombat$getInventoryHandsDropChances()[slot.getIndex()]; break;
                    case ARMOR: lootChance = ((IEntityLiving_Mixin) target).spartanCombat$getInventoryArmorDropChances()[slot.getIndex()]; break;
                }
                boolean intendedDrop = lootChance > 1.0D; // Probably picked up
                lootChance += EnchantmentHelper.getLootingModifier(attacker) / 100F;

                if(!intendedDrop) {
                    if(ModLoadedUtil.eagleMixins.isLoaded() && !EagleMixinsUtil.isAllowedToDisarm(dropStack, target)) {
                        lootChance = 0.0F;
                    }
                }

                if(target.world.rand.nextFloat() < lootChance) {
                    EntityItem drop = target.entityDropItem(dropStack, 0.5F);
                }
                if(target instanceof IEntityLivingBase_Mixin) {
                    ((IEntityLivingBase_Mixin) target).spartanCombat$playEquipSound(dropStack);
                }
            }
        }
        return slot;
    }

    public static void applyShieldUseDurability(EntityPlayer defender, EnumHand enumHand, float damage) {
        if (damage >= 3.0F) {
            ItemStack itemStack = defender.getHeldItem(enumHand);
            ItemStack copyBeforeUse = itemStack.copy();
            int i = 1 + MathHelper.floor(damage);
            itemStack.damageItem(i, defender);

            if (itemStack.isEmpty()) {
                ForgeEventFactory.onPlayerDestroyItem(defender, copyBeforeUse, enumHand);

                if (enumHand == EnumHand.MAIN_HAND) {
                    defender.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, ItemStack.EMPTY);
                }
                else {
                    defender.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, ItemStack.EMPTY);
                }

                defender.playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8F, 0.8F + defender.world.rand.nextFloat() * 0.4F);
            }
        }
    }

    public static void applyReflectionEnchantment(Entity attacker, EntityLivingBase defender, ItemStack shieldStack) {
        int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.reflection, shieldStack);
        if(level > 0) {
            Vec3d config = ConfigHandler.compat.betterSurvival.shieldReflection;
            if(EnchantmentThorns.shouldHit((int) (level * config.x), defender.getRNG())) {
                attacker.attackEntityFrom(DamageSource.causeThornsDamage(defender), EnchantmentThorns.getDamage((int) (level * config.y), defender.getRNG()));
                if(config.z > 0) defender.getActiveItemStack().damageItem((int) config.z, defender);
            }
        }
    }

    // Cleared by CommonEventHandler LivingUpdateEvent
    public static void applyActiveShieldAttributes(EntityLivingBase entity) {
        if (EnchantmentHelper.getEnchantmentLevel(ModEnchantments.heavy, entity.getActiveItemStack()) > 0) {
            if (!entity.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).hasModifier(SHIELD_KNOCKBACK)) {
                entity.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).applyModifier(SHIELD_KNOCKBACK);
            }
        }
        else {
            entity.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).removeModifier(SHIELD_KNOCKBACK);
        }

        int weightlessLevel = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.weightless, entity.getActiveItemStack());
        double shieldWeight = ConfigHandler.compat.betterSurvival.shieldWeight.z;
        double speedAddMultTotal = weightlessLevel / shieldWeight;

        IAttributeInstance groundSpeed = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if(groundSpeed.getModifier(ItemCustomShield.weightModifierUUID) != null && groundSpeed.getModifier(ItemCustomShield.weightModifierUUID).getAmount() != speedAddMultTotal) {
            groundSpeed.removeModifier(ItemCustomShield.weightModifierUUID);
        }
        if(groundSpeed.getModifier(ItemCustomShield.weightModifierUUID) == null && speedAddMultTotal != 0.0D) {
            groundSpeed.applyModifier(new AttributeModifier(ItemCustomShield.weightModifierUUID, "shield_speed_adjustment", speedAddMultTotal, 2));
        }
    }

    public static void removeActiveShieldModifiers(EntityLivingBase entity) {
        entity.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).removeModifier(SHIELD_KNOCKBACK);
        entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).removeModifier(ItemCustomShield.weightModifierUUID);
    }
}
