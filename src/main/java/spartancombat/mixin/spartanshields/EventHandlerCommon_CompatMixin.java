package spartancombat.mixin.spartanshields;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanshields.event.EventHandlerCommon;
import com.oblivioussp.spartanshields.item.ItemShieldBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(EventHandlerCommon.class)
public abstract class EventHandlerCommon_CompatMixin {

    @Definition(id = "ItemShieldBase", type = ItemShieldBase.class)
    @Expression("? instanceof ItemShieldBase")
    @ModifyExpressionValue(
            method = "attackEvent",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private static boolean spartanCombat_spartanShieldsEventHandlerCommon_attackEventGenericShield(boolean original, @Local EntityPlayer player){
        if(ConfigHandler.compat.spartanShields.shieldEnchantmentsTrait) {
            ItemStack itemStack = player.getActiveItemStack();
            Item item = itemStack.getItem();
            if(item instanceof ItemShield || item.isShield(itemStack, player)) {
                return true;
            }
        }
        return original;
    }
}
