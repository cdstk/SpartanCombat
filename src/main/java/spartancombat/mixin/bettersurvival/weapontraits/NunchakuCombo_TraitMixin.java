package spartancombat.mixin.bettersurvival.weapontraits;

import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.NunchakuCombo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import spartancombat.config.ConfigHandler;

@Mixin(NunchakuCombo.class)
public abstract class NunchakuCombo_TraitMixin {

    @ModifyConstant(
            method = "setComboPower",
            constant = @Constant(floatValue = 1.0F),
            remap = false
    )
    private float spartanCombat_betterSurvivalNunchakuCombo_setComboPowerGenericCombo(float constant) {
        return ConfigHandler.compat.betterSurvival.comboTrait ? (float) ConfigHandler.compat.betterSurvival.comboDamage.z : constant;
    }
}
