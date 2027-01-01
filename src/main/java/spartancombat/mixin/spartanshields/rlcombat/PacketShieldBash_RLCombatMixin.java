package spartancombat.mixin.spartanshields.rlcombat;

import bettercombat.mod.util.Helpers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanshields.network.PacketShieldBash;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CooldownTracker;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import spartancombat.compat.RLCombatUtil;
import spartancombat.compat.spartanshields.SpartanShieldsHandler;
import spartancombat.config.ConfigHandler;

@Mixin(PacketShieldBash.class)
public abstract class PacketShieldBash_RLCombatMixin {

    @Unique
    private boolean spartanCombat$rlCombatAttack = false;

    @ModifyVariable(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At("STORE"),
            name = "attackEntity",
            remap = false
    )
    private boolean spartanCombat_spartanShieldsPacketShieldBash_handleServerSideRLCombatPre(boolean value){
        if(ConfigHandler.compat.spartanShieldMixinRLCombat) {
            this.spartanCombat$rlCombatAttack = value;
            value = false;
        }
        return value;
    }

    @ModifyExpressionValue(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;getEnchantmentLevel(Lnet/minecraft/enchantment/Enchantment;Lnet/minecraft/item/ItemStack;)I")
    )
    private int spartanCombat_spartanShieldsPacketShieldBash_handleServerSideModdedKnockback(int original, @Local(argsOnly = true) EntityPlayerMP player, @Local EnumHand shieldHand){
        return RLCombatUtil.getKnockbackModifier(player, shieldHand, player.getCooledAttackStrength(0.5F));
    }

    @ModifyArgs(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/EntityPlayer;DDDLnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FF)V", ordinal = 1)
    )
    private void spartanCombat_spartanShieldsPacketShieldBash_handleServerSideRLCombatSfx(Args args, @Local(argsOnly = true) EntityPlayerMP attacker, @Local EnumHand shieldHand, @Local Entity victim, @Local ItemStack shield){
        if(this.spartanCombat$rlCombatAttack && victim instanceof EntityLivingBase) {
            args.set(4, SoundEvents.ITEM_SHIELD_BLOCK);
            args.set(6, 1.0F);
            args.set(7, 1.0F);
        }
    }

    @WrapWithCondition(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;swingArm(Lnet/minecraft/util/EnumHand;)V")
    )
    private boolean spartanCombat_spartanShieldsPacketShieldBash_handleServerSideRLCombatSwing(EntityPlayerMP instance, EnumHand hand){
        return false;
    }

    @WrapOperation(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/CooldownTracker;setCooldown(Lnet/minecraft/item/Item;I)V")
    )
    private void spartanCombat_spartanShieldsPacketShieldBash_handleServerSideRLCombatPost(CooldownTracker instance, Item itemIn, int ticksIn, Operation<Void> original, @Local(argsOnly = true) EntityPlayerMP attacker, @Local EnumHand shieldHand, @Local Entity victim, @Local ItemStack shield){
        original.call(instance, itemIn, ticksIn);
        if(this.spartanCombat$rlCombatAttack && victim instanceof EntityLivingBase) {
            /** Knockback handled in  {@link SpartanShieldsHandler#onLivingKnockBack(LivingKnockBackEvent) **/
            Helpers.attackTargetEntityItem(attacker, victim, shieldHand == EnumHand.OFF_HAND, 0, 0, 0);
            attacker.onCriticalHit(victim);
        }
        attacker.swingArm(shieldHand);
    }
}
