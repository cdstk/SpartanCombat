package spartancombat.mixin.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.ItemGreatsword;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import net.minecraft.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(ItemGreatsword.class)
public abstract class ItemGreatSword_CompatMixin extends ItemSwordBase {


    public ItemGreatSword_CompatMixin(String unlocName, ToolMaterialEx material, float weaponBaseDamage, float weaponDamageMultiplier, double weaponSpeed, WeaponProperty... weaponProperties) {
        super(unlocName, material, weaponBaseDamage, weaponDamageMultiplier, weaponSpeed, weaponProperties);
    }

    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At(value = "FIELD", target = "Lnet/minecraft/init/Enchantments;SWEEPING:Lnet/minecraft/enchantment/Enchantment;")
    )
    private Enchantment spartanCompat_spartanWeaponryItemGreatsword_canApplyAtEnchantingTableSweeping(Enchantment sweeping){
        return ConfigHandler.compat.spartanWeaponry.enhanceSweepingProps.containsKey(WeaponProperties.PROPERTY_TYPE_SWEEP_DAMAGE)
                ? null
                : sweeping;
    }

}
