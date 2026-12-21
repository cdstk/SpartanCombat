package spartancombat.mixin.bettersurvival.weapontraits;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.INunchakuCombo;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(ItemNunchaku.class)
public abstract class ItemNunchaku_TraitMixin {

    @WrapWithCondition(
            method = "hitEntity",
            at = @At(value = "INVOKE", target = "Lcom/mujmajnkraft/bettersurvival/capabilities/nunchakucombo/INunchakuCombo;setComboPower(F)V"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalItemNunchaku_hitEntityGenericCombo(INunchakuCombo instance, float v) {
        return !ConfigHandler.compat.betterSurvival.comboTrait;
    }
}
