package spartancombat.mixin.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import spartancombat.handlers.ForgeConfigHandler;

@Mixin(EntityArrow.class)
public abstract class EntityArrow_CustomDamageMixin extends Entity {

    @Shadow public abstract double getDamage();

    public EntityArrow_CustomDamageMixin(World world) {
        super(world);
    }

    @ModifyConstant(
            method = "setEnchantmentEffectsFromEntity",
            constant = @Constant(floatValue = 2F)
    )
    private float spartanCombat_vanillaAbstractSkeleton_setCombatTaskRemoveRangeBonus(float constant){
        // 2.0F is vanilla Arrow Damage
        if(ForgeConfigHandler.skeletonAI.flag) return constant;
        return (float) this.getDamage();
    }

    @ModifyVariable(
            method = "setEnchantmentEffectsFromEntity",
            at = @At("HEAD"),
            argsOnly = true,
            index = 2
    )
    private float ddd(float distanceFactor){
        // Vanilla always uses 1.0, however bigger means more velocity/damage, hence need to turn into a reduction
        return Math.max(1F, 1F / distanceFactor);
    }
}
