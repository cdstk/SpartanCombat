package spartancombat.compat.spartanshields;

import com.oblivioussp.spartanshields.item.ItemShieldBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.config.ConfigHandler;

public class SpartanShieldsHandler {

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        if(!ConfigHandler.compat.spartanShieldMixinRLCombat) return;

        Entity attacker = event.getOriginalAttacker();
        if(attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;

            for(EnumHand enumHand : EnumHand.values()) {
                ItemStack itemStack = player.getHeldItem(enumHand);
                Item item = itemStack.getItem();
                if(player.getCooldownTracker().hasCooldown(item) && player.getCooldownTracker().getCooldown(item, 0.0F) == 1.0F) {
                    // Try to modify only the knockback from EntityLivingBase.attackEntityFrom
                    if(event.getOriginalStrength() == 0.4F) {
                        // Only Spartan Shields get base KB
                        if(item instanceof ItemShieldBase) {
                            event.setStrength(1.0F);
                        }
                        else if(item instanceof ItemShield || item.isShield(itemStack, player)) {
                            event.setStrength(0.0F);
                        }
                        break;
                    }
                }
            }
        }
    }
}
