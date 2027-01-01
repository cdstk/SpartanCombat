package spartancombat.mixin.spartanshields.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.oblivioussp.spartanshields.event.EventHandlerClient;
import com.oblivioussp.spartanshields.network.PacketBase;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.RLCombatUtil;
import spartancombat.config.ConfigHandler;

@Mixin(EventHandlerClient.class)
public abstract class EventHandlerClient_CompatMixin {

    @Inject(
            method = "onInputEvent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;", ordinal = 0)
    )
    private static void spartanCombat_spartanShieldsEventHandlerClient_onInputEventGenericShield(InputEvent ev, CallbackInfo ci, @Local EntityPlayer player, @Local(name = "shieldStack") LocalRef<ItemStack> shieldStackRef, @Local(name = "shieldHand") LocalRef<EnumHand> shieldHandRef){
        if(ConfigHandler.compat.spartanShields.shieldBashTrait && shieldHandRef.get() == null) {
            for(EnumHand enumHand : EnumHand.values()) {
                ItemStack itemStack = player.getHeldItem(enumHand);
                Item item = itemStack.getItem();
                if(item instanceof ItemShield || item.isShield(itemStack, player)) {
                    boolean hasKnockback;
                    if(ConfigHandler.compat.spartanShieldMixinRLCombat && ModLoadedUtil.rlCombat.isLoaded()) {
                        hasKnockback = RLCombatUtil.getKnockbackModifier(player, enumHand, player.getCooledAttackStrength(0.0F)) > 0;
                    }
                    else {
                        hasKnockback = EnchantmentHelper.getEnchantmentLevel(Enchantments.KNOCKBACK, itemStack) > 0;
                    }

                    if(hasKnockback) {
                        shieldStackRef.set(itemStack);
                        shieldHandRef.set(enumHand);
                        break;
                    }
                }
            }
        }
    }

    @WrapWithCondition(
            method = "onInputEvent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;swingArm(Lnet/minecraft/util/EnumHand;)V")
    )
    private static boolean spartanCombat_spartanShieldsEventHandlerClient_onInputEventLateSwingPre(EntityPlayer instance, EnumHand enumHand){
        return false;
    }

    @WrapOperation(
            method = "onInputEvent",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanshields/network/NetworkHandler;sendPacketToServer(Lcom/oblivioussp/spartanshields/network/PacketBase;)V"),
            remap = false
    )
    private static void spartanCombat_spartanShieldsEventHandlerClient_onInputEventLateSwingPost(PacketBase<?> packet, Operation<Void> original, @Local EntityPlayer player, @Local EnumHand shieldHand){
        original.call(packet);
        player.swingArm(shieldHand);
    }
}
