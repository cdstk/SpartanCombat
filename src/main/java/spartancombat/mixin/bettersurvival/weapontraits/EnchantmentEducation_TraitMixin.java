package spartancombat.mixin.bettersurvival.weapontraits;

import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentEducation;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import spartancombat.config.ConfigHandler;

import java.util.Arrays;

@Mixin(EnchantmentEducation.class)
public abstract class EnchantmentEducation_TraitMixin extends Enchantment {

    protected EnchantmentEducation_TraitMixin(Rarity rarityIn, EnumEnchantmentType typeIn, EntityEquipmentSlot[] slots) {
        super(rarityIn, typeIn, slots);
    }

    @ModifyArg(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;<init>(Lnet/minecraft/enchantment/Enchantment$Rarity;Lnet/minecraft/enchantment/EnumEnchantmentType;[Lnet/minecraft/inventory/EntityEquipmentSlot;)V"),
            index = 2
    )
    private static EntityEquipmentSlot[] spartanCombat_betterSurvivalEnchantmentEducation_initOffhand(EntityEquipmentSlot[] slots){
        if(slots.length == 1 && ConfigHandler.compat.betterSurvival.educationOffhand) {
            EntityEquipmentSlot[] updated = Arrays.copyOf(slots, slots.length + 1);
            updated[updated.length - 1] = EntityEquipmentSlot.OFFHAND;
            return updated;
        }
        return slots;
    }
}
