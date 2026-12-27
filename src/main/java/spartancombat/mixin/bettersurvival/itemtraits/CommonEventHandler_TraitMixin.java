package spartancombat.mixin.bettersurvival.itemtraits;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mujmajnkraft.bettersurvival.eventhandlers.CommonEventHandler;
import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemCustomShield;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.config.ConfigHandler;

@Mixin(CommonEventHandler.class)
public abstract class CommonEventHandler_TraitMixin {

    @Definition(id = "EntityArrow", type = EntityArrow.class)
    @Expression("? instanceof EntityArrow")
    @ModifyExpressionValue(
            method = "onAttack",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalItemCustomShield_onAttackShieldProjectile(boolean original, LivingAttackEvent event){
        return original || (ConfigHandler.compat.betterSurvival.custShieldAnyProjectile && event.getSource().isProjectile());
    }

    @Inject(
            method = "onDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getActiveItemStack()Lnet/minecraft/item/ItemStack;", ordinal = 0)
    )
    private void spartanCombat_betterSurvivalItemCustomShield_onDamageGenericShield(LivingHurtEvent event, CallbackInfo ci, @Local EntityLivingBase target){
        float damagePortion = ConfigHandler.compat.betterSurvival.custShieldSneak;
        if(damagePortion == 0) return;

        if(target.isSneaking() && target.getActiveItemStack().isEmpty()) {
            for(EnumHand enumHand : EnumHand.values()) {
                ItemStack shieldStack = target.getHeldItem(enumHand);
                if(shieldStack.getItem() instanceof ItemCustomShield) {
                    event.setAmount(((1.0F - damagePortion) * event.getAmount())
                            + BetterSurvivalUtil.onShieldAbsorbAttack(target, enumHand,  event.getSource(), damagePortion * event.getAmount()));
                    break;
                }
            }
        }
    }

    @Definition(id = "ItemDagger", type = ItemDagger.class)
    @Expression("? instanceof ItemDagger")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageDagger(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.assassinateTrait;
    }

    @Definition(id = "ItemNunchaku", type = ItemNunchaku.class)
    @Expression("? instanceof ItemNunchaku")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageNunchaku(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.comboTrait;
    }

    @Definition(id = "ItemHammer", type = ItemHammer.class)
    @Expression("? instanceof ItemHammer")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageHammer(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.bashTrait;
    }

    @Definition(id = "ItemBattleAxe", type = ItemBattleAxe.class)
    @Expression("? instanceof ItemBattleAxe")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageBattleAxe(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.disarmTrait;
    }
}
