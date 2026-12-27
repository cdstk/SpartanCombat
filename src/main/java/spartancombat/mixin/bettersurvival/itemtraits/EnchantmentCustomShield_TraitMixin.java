package spartancombat.mixin.bettersurvival.itemtraits;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentBlockPower;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentHeavy;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentReflection;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentSpellShield;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentWeightless;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(value = {
        EnchantmentBlockPower.class,
        EnchantmentHeavy.class,
        EnchantmentReflection.class,
        EnchantmentSpellShield.class,
        EnchantmentWeightless.class
})
public abstract class EnchantmentCustomShield_TraitMixin extends Enchantment {

    protected EnchantmentCustomShield_TraitMixin(Rarity rarityIn, EnumEnchantmentType typeIn, EntityEquipmentSlot[] slots) {
        super(rarityIn, typeIn, slots);
    }

    @ModifyReturnValue(
            method = "canApplyAtEnchantingTable",
            at = @At("RETURN"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalEnchantmentCustomShield_canApplyAtEnchantingTableGeneric(boolean original, ItemStack stack){
        return original || (ConfigHandler.compat.betterSurvival.shieldTrait && stack.getItem() instanceof ItemShield);
    }
}
