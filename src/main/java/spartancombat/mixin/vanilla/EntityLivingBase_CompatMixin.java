package spartancombat.mixin.vanilla;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.mixininterface.IEntityLivingBase_HurtResistantMixin;
import spartancombat.wrapper.BetterSurvivalWrapper;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBase_CompatMixin implements IEntityLivingBase_HurtResistantMixin {

    @Shadow protected float lastDamage;

    // Affects DDD and ShieldBreak
    @ModifyVariable(
            method = "attackEntityFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/ForgeHooks;onLivingAttack(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/DamageSource;F)Z", remap = false),
            name = "amount"
    )
    private float spartanCombat_vanillaEntityLivingBase_attackEntityFromBetterSurvivalShieldTrait(float amount, DamageSource source){
        EntityLivingBase victim = (EntityLivingBase) (Object) this;
        ItemStack itemStack = victim.getActiveItemStack();
        Item item = itemStack.getItem();
        if(item instanceof ItemShield || item.isShield(itemStack, victim)) {
            if(!BetterSurvivalWrapper.isCustomShield(item)) {
                amount = BetterSurvivalUtil.onShieldAbsorbAttack(victim, victim.getActiveHand(), source, amount);
            }
        }
        return amount;
    }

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
