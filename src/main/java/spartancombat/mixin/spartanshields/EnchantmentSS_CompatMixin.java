package spartancombat.mixin.spartanshields;

import com.google.common.base.Predicate;
import com.oblivioussp.spartanshields.enchantment.EnchantmentSS;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import spartancombat.config.ConfigHandler;

@Mixin(EnchantmentSS.class)
public abstract class EnchantmentSS_CompatMixin {

    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/util/EnumHelper;addEnchantmentType(Ljava/lang/String;Lcom/google/common/base/Predicate;)Lnet/minecraft/enchantment/EnumEnchantmentType;", remap = false),
            index = 1
    )
    private static Predicate<Item> spartanCombat_spartanShieldsEnchantmentSS_staticInitAllowAnyShield(Predicate<Item> delegate){
        return (item) -> {
            if(ConfigHandler.compat.spartanShields.shieldEnchantmentsTrait) {
                if(item instanceof ItemShield)
                    return true;
            }
            return delegate.apply(item);
        };
    }
}
