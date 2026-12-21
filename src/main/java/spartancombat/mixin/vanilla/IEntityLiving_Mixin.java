package spartancombat.mixin.vanilla;

import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLiving.class)
public interface IEntityLiving_Mixin {

    @Accessor(value = "inventoryHandsDropChances")
    float[] spartanCombat$getInventoryHandsDropChances();

    @Accessor(value = "inventoryArmorDropChances")
    float[] spartanCombat$getInventoryArmorDropChances();
}