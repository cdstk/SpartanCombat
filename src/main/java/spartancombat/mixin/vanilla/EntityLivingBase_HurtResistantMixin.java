package spartancombat.mixin.vanilla;

import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import spartancombat.mixininterface.IEntityLivingBase_HurtResistantMixin;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBase_HurtResistantMixin implements IEntityLivingBase_HurtResistantMixin {

    @Shadow protected float lastDamage;

    @Unique
    @Override
    public float spartanCombat$getLastDamage() {
        return this.lastDamage;
    }

    @Unique
    @Override
    public void spartanCombat$setLastDamage(float lastDamage) {
        this.lastDamage = lastDamage;
    }
}
