package spartancombat.mixin.spartanshields;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanshields.item.ItemShieldBase;
import com.oblivioussp.spartanshields.network.PacketShieldBash;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(PacketShieldBash.class)
public abstract class PacketShieldBash_CompatMixin {

    @Definition(id = "ItemShieldBase", type = ItemShieldBase.class)
    @Expression("? instanceof ItemShieldBase")
    @ModifyExpressionValue(
            method = "handleServerSide(Lcom/oblivioussp/spartanshields/network/PacketShieldBash;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_spartanShieldsPacketShieldBash_handleServerSideGenericShield(boolean original, @Local(argsOnly = true) EntityPlayerMP player, @Local ItemStack shield){
        if(ConfigHandler.compat.spartanShields.shieldBashTrait) {
            Item item = shield.getItem();
            if(item instanceof ItemShield || item.isShield(shield, player)) {
                return true;
            }
        }
        return original;
    }
}
