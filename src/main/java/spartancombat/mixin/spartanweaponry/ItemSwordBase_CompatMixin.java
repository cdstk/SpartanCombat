package spartancombat.mixin.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.SpartanCombat;
import spartancombat.Tags;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.config.ConfigHandler;

@Mixin(ItemSwordBase.class)
public abstract class ItemSwordBase_CompatMixin extends ItemSword {

    @Shadow(remap = false) public abstract WeaponProperty getFirstWeaponPropertyWithType(String type);

    public ItemSwordBase_CompatMixin(ToolMaterial material) {
        super(material);
    }

    @ModifyReturnValue(
            method = "onItemRightClick",
            at = @At(value = "RETURN", ordinal = 1)
    )
    private ActionResult<ItemStack> spartanCompat_spartanWeaponryItemSwordBase_onItemRightClickTwoHanded(ActionResult<ItemStack> original, World worldIn, EntityPlayer playerIn, EnumHand hand){
        if(ConfigHandler.compat.spartanWeaponry.twoHandedCharge) {
            if(this.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_TWO_HANDED) != null) {
                ItemStack stack = playerIn.getHeldItem(hand);
                if(playerIn.getHeldItemOffhand().isEmpty()) {
                    boolean isStrong;
                    if(worldIn.isRemote) isStrong = playerIn.getCooledAttackStrength(0.0F) == 1.0;
                    else isStrong = playerIn.getCooledAttackStrength(0.5F) == 1.0;
                    if(isStrong) {
                        playerIn.setActiveHand(hand);
                        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                    }
                }
                return new ActionResult<>(EnumActionResult.FAIL, stack);
            }
        }
        return original;
    }

    @Inject(
            method = "onPlayerStoppedUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemSword;onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;I)V")
    )
    private void spartanCompat_spartanWeaponryItemSwordBase_onPlayerStoppedUsingTwoHanded(ItemStack stack, World worldIn, EntityLivingBase entityLiving, int timeLeft, CallbackInfo ci) {
        if (ConfigHandler.compat.spartanWeaponry.twoHandedCharge) {
            if(!worldIn.isRemote) {
                if(entityLiving instanceof EntityPlayer) {
                    WeaponProperty property = this.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_TWO_HANDED);
                    if(property != null) {
                        EntityPlayer attacker = (EntityPlayer) entityLiving;
                        IAttributeInstance atkDmg = attacker.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
                        if(atkDmg != null && atkDmg.getModifier(SpartanCombatAPI.getSWTwoHandedChargeUUID()) == null) {
                            float magnitude = property.getMagnitude();
                            float chargeTicks = this.getMaxItemUseDuration(stack) - timeLeft;
                            float chargeStrength = SpartanCombatAPI.getTwoHandedChargeStrength(attacker, magnitude, chargeTicks + 0.5F);

//                            chargeStrength = (0.2F + chargeStrength * chargeStrength * 0.8F); // Vanilla atk dmg
//                            chargeStrength = Math.max(0F, -0.05F + chargeStrength * chargeStrength * 1.05F);
                            chargeStrength *= SpartanCombatAPI.getTwoHandedChargeMaxDamage(magnitude);
                            if(chargeStrength > 0) {
                                atkDmg.applyModifier(new AttributeModifier(
                                        SpartanCombatAPI.getSWTwoHandedChargeUUID(),
                                        Tags.MODID + WeaponProperties.PROPERTY_TYPE_TWO_HANDED,
                                        chargeStrength,
                                        2
                                ));
                            }
                        }
                    }
                }
            }
            else {
                SpartanCombat.PROXY.playerAttackWithCurrentItem(entityLiving);
            }
        }
    }

    @ModifyReturnValue(
            method = "getMaxItemUseDuration",
            at = @At(value = "RETURN", ordinal = 1)
    )
    private int spartanCompat_spartanWeaponryItemSwordBase_getMaxItemUseDurationTwoHanded(int maxItemUseDuration){
        if(ConfigHandler.compat.spartanWeaponry.twoHandedCharge) {
            if(this.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_TWO_HANDED) != null) {
                return 72000;
            }
        }
        return maxItemUseDuration;
    }

    @ModifyExpressionValue(
            method = "getItemUseAction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemSword;getItemUseAction(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/EnumAction;")
    )
    private EnumAction spartanCompat_spartanWeaponryItemSwordBase_getItemUseActionTwoHanded(EnumAction itemUseAction){
        if(ConfigHandler.compat.spartanWeaponry.twoHandedCharge) {
            if(this.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_TWO_HANDED) != null) {
                return ConfigHandler.compat.spartanWeaponry.twoHandedAction;
            }
        }
        return itemUseAction;
    }

    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/item/ItemSwordBase;getFirstWeaponPropertyWithType(Ljava/lang/String;)Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;"),
            remap = false
    )
    private WeaponProperty spartanCompat_spartanWeaponryItemSwordBase_canApplyAtEnchantingTableSweeping(WeaponProperty original){
        if(ConfigHandler.compat.spartanWeaponry.enhanceSweepingProps.containsKey(WeaponProperties.PROPERTY_TYPE_WIDE_SWEEP)) {
            return original != null ? original : this.getFirstWeaponPropertyWithType(WeaponProperties.PROPERTY_TYPE_WIDE_SWEEP);
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/api/weaponproperty/WeaponProperty;getLevel()I"),
            remap = false
    )
    private int spartanCompat_spartanWeaponryItemSwordBase_canApplyAtEnchantingTableSweepingLevel(int level, @Local WeaponProperty prop){
        if(ConfigHandler.compat.spartanWeaponry.enhanceSweepingProps.containsKey(prop.getType()))
            return 1;
        return level;
    }
}
