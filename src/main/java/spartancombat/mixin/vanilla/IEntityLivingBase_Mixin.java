package spartancombat.mixin.vanilla;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityLivingBase.class)
public interface IEntityLivingBase_Mixin {

    @Invoker(value = "playEquipSound")
    void spartanCombat$playEquipSound(ItemStack stack);
}