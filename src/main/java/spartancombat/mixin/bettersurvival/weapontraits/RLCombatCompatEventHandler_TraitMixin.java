package spartancombat.mixin.bettersurvival.weapontraits;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mujmajnkraft.bettersurvival.integration.RLCombatCompatEventHandler;
import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(RLCombatCompatEventHandler.class)
public abstract class RLCombatCompatEventHandler_TraitMixin {

    @Definition(id = "ItemDagger", type = ItemDagger.class)
    @Expression("? instanceof ItemDagger")
    @ModifyExpressionValue(
            method = "onDamageModifyPost",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalRLCombatCompatEventHandler_onDamageModifyPostDagger(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.assassinateTrait;
    }

    @Definition(id = "ItemNunchaku", type = ItemNunchaku.class)
    @Expression("? instanceof ItemNunchaku")
    @ModifyExpressionValue(
            method = "onDamageModifyPost",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalRLCombatCompatEventHandler_onDamageModifyPostNunchaku(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.comboTrait;
    }

    @Definition(id = "ItemHammer", type = ItemHammer.class)
    @Expression("? instanceof ItemHammer")
    @ModifyExpressionValue(
            method = "onDamageModifyPost",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalRLCombatCompatEventHandler_onDamageModifyPostHammer(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.bashTrait;
    }

    @Definition(id = "ItemBattleAxe", type = ItemBattleAxe.class)
    @Expression("? instanceof ItemBattleAxe")
    @ModifyExpressionValue(
            method = "onDamageModifyPost",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalRLCombatCompatEventHandler_onDamageModifyPostBattleAxe(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.disarmTrait;
    }
}
