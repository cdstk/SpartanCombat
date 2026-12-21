package spartancombat.mixin.bettersurvival;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentSpecialBonus;
import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;
import spartancombat.config.data.bettersurvival.BSSpartanEnchantEntry;

@Mixin(EnchantmentSpecialBonus.class)
public abstract class EnchantmentSpecialBonus_SpartanMixin {

    @Definition(id = "ItemDagger", type = ItemDagger.class)
    @Expression("? instanceof ItemDagger")
    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalEnchantmentSpecialBonus_canApplyAtEnchantingTableDagger(boolean original, @Local(argsOnly = true) ItemStack stack){
        return original || spartanCombat$checkConfig(stack, EnchantmentSpecialBonus.EnumWeaponType.DAGGER.name());
    }

    @Definition(id = "ItemNunchaku", type = ItemNunchaku.class)
    @Expression("? instanceof ItemNunchaku")
    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalEnchantmentSpecialBonus_canApplyAtEnchantingTableNunchaku(boolean original, @Local(argsOnly = true) ItemStack stack){
        return original || spartanCombat$checkConfig(stack, EnchantmentSpecialBonus.EnumWeaponType.NUNCHAKU.name());
    }

    @Definition(id = "ItemHammer", type = ItemHammer.class)
    @Expression("? instanceof ItemHammer")
    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalEnchantmentSpecialBonus_canApplyAtEnchantingTableHammer(boolean original, @Local(argsOnly = true) ItemStack stack){
        return original || spartanCombat$checkConfig(stack, EnchantmentSpecialBonus.EnumWeaponType.HAMMER.name());
    }

    @Definition(id = "ItemBattleAxe", type = ItemBattleAxe.class)
    @Expression("? instanceof ItemBattleAxe")
    @ModifyExpressionValue(
            method = "canApplyAtEnchantingTable",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalEnchantmentSpecialBonus_canApplyAtEnchantingTableBattleAxe(boolean original, @Local(argsOnly = true) ItemStack stack){
        return original || spartanCombat$checkConfig(stack, EnchantmentSpecialBonus.EnumWeaponType.BATTLEAXE.name());
    }

    @Unique
    private static boolean spartanCombat$checkConfig(ItemStack stack, String enchantType) {
        if(EnchantmentSpecialBonus.EnumWeaponType.DAGGER.name().equals(enchantType) && !ConfigHandler.compat.betterSurvival.assassinateTrait) return false;
        if(EnchantmentSpecialBonus.EnumWeaponType.NUNCHAKU.name().equals(enchantType) && !ConfigHandler.compat.betterSurvival.comboTrait) return false;
        if(EnchantmentSpecialBonus.EnumWeaponType.HAMMER.name().equals(enchantType) && !ConfigHandler.compat.betterSurvival.bashTrait) return false;
        if(EnchantmentSpecialBonus.EnumWeaponType.BATTLEAXE.name().equals(enchantType) && !ConfigHandler.compat.betterSurvival.disarmTrait) return false;

        if(stack.getItem() instanceof IWeaponPropertyContainer) {
            for(BSSpartanEnchantEntry config : ConfigHandler.compat.betterSurvival.enchantmentSpartanProps) {
                if(config.enchantment.name().equals(enchantType)) {
                    IWeaponPropertyContainer<?> container = (IWeaponPropertyContainer<?>) stack.getItem();
                    for(String type : config.types) {
                        if(container.getFirstWeaponPropertyWithType(SpartanWeaponryUtil.getWeaponPropertyStringObject(type)) != null)
                            return true;
                    }
                    break;
                }
            }
        }
        return false;
    }
}
