package spartancombat.mixin.bettersurvival.weapontraits;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mujmajnkraft.bettersurvival.eventhandlers.CommonEventHandler;
import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemDagger;
import com.mujmajnkraft.bettersurvival.items.ItemHammer;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import spartancombat.config.ConfigHandler;

@Mixin(CommonEventHandler.class)
public abstract class CommonEventHandler_TraitMixin {

    @Definition(id = "ItemDagger", type = ItemDagger.class)
    @Expression("? instanceof ItemDagger")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageDagger(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.assassinateTrait;
    }

    @Definition(id = "ItemNunchaku", type = ItemNunchaku.class)
    @Expression("? instanceof ItemNunchaku")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageNunchaku(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.comboTrait;
    }

    @Definition(id = "ItemHammer", type = ItemHammer.class)
    @Expression("? instanceof ItemHammer")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageHammer(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.bashTrait;
    }

    @Definition(id = "ItemBattleAxe", type = ItemBattleAxe.class)
    @Expression("? instanceof ItemBattleAxe")
    @ModifyExpressionValue(
            method = "onDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean spartanCombat_betterSurvivalCommonEventHandler_onDamageBattleAxe(boolean original){
        return original && !ConfigHandler.compat.betterSurvival.disarmTrait;
    }
}
