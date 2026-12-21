package spartancombat.mixin.bettersurvival.weapontraits;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(ItemDagger.class)
public abstract class ItemDagger_TraitMixin {

    @ModifyReturnValue(
            method = "getBackstabMultiplier",
            at = @At("RETURN"),
            remap = false
    )
    private float spartanCombat_betterSurvivalItemDagger_getBackstabMultiplierGenericAssassinate(float original) {
        return ConfigHandler.compat.betterSurvival.assassinateTrait ? 1.0F : original;
    }
}
