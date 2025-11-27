package spartancombat.mixin.vanilla;

import net.minecraft.entity.ai.EntityAIAttackRangedBow;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spartancombat.handlers.ForgeConfigProvider;
import spartancombat.util.IAbstractSkeleton_CustomBowProfileMixin;
import spartancombat.util.bowprofile.ICustomBowProfile;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractEntitySkeleton_CustomBowProfileMixin extends EntityMob implements IAbstractSkeleton_CustomBowProfileMixin {

    @Unique
    private ICustomBowProfile spartanCombat$customBowProfile;

    @Shadow @Final private EntityAIAttackRangedBow<AbstractSkeleton> aiArrowAttack;

    public AbstractEntitySkeleton_CustomBowProfileMixin(World world) {
        super(world);
    }

    @Inject(
            method = "setCombatTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;removeTask(Lnet/minecraft/entity/ai/EntityAIBase;)V", ordinal = 0)
    )
    private void spartanCombat_vanillaAbstractSkeleton_setCombatTaskRemoveRangeBonus(CallbackInfo ci) {
        spartanCombat$customBowProfile = ForgeConfigProvider.getCustomBowProfile(this.getHeldItemMainhand().getItem());
    }

    @Unique
    @Override
    public ICustomBowProfile spartanCombat$getCustomBowProfile(){
        return this.spartanCombat$customBowProfile;
    }

    @Unique
    @Override
    public boolean spartanCombat$hasCustomBowProfile(){
        return spartanCombat$getCustomBowProfile() != null;
    }
}
