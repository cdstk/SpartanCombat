package spartancombat.mixin.bettersurvival.weapontraits;

import com.mujmajnkraft.bettersurvival.items.ItemBattleAxe;
import com.mujmajnkraft.bettersurvival.items.ItemCustomWeapon;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.config.ConfigHandler;

@Mixin(ItemBattleAxe.class)
public abstract class ItemBattleAxe_ConfigMixin extends ItemCustomWeapon {

    public ItemBattleAxe_ConfigMixin(ToolMaterial material, float damageModifier, float delayModifier) {
        super(material, damageModifier, delayModifier);
    }

    @Unique
    @Override
    public boolean itemInteractionForEntity(ItemStack itemstack, EntityPlayer player, EntityLivingBase entity, EnumHand hand) {
        if(hand == EnumHand.MAIN_HAND && ConfigHandler.compat.betterSurvival.battleAxeCleave.x != -1.0D) {
            if(!player.getCooldownTracker().hasCooldown(itemstack.getItem())) {
                if(!player.world.isRemote || player.getCooledAttackStrength(0.0F) >= ConfigHandler.compat.betterSurvival.battleAxeCleaveCost.z) {
                    BetterSurvivalUtil.onCleaveTarget(itemstack, player, entity, hand);
                    return true;
                }
            }
        }
        return super.itemInteractionForEntity(itemstack, player, entity, hand);
    }
}
