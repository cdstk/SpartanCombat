package spartancombat.compat.spartanweaponry;

import bettercombat.mod.event.RLCombatSweepEvent;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;

public class RLCombatSpartanHandler {

    @SubscribeEvent(priority = EventPriority.LOW) // Run after Spartan Builtin
    public static void onRLCombatSweep(RLCombatSweepEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        ItemStack itemStack = event.getItemStack();
        double tgtDistDelta = player.distanceWalkedModified - player.prevDistanceWalkedModified;

        ConfigHandler.compat.spartanWeaponry.enhanceSweepingProps.forEach((type, startingLevel) -> {
            Object property = SpartanWeaponryUtil.getFirstWeaponPropertyWithType(itemStack, type);
            if(property instanceof WeaponProperty) {
                int level = ((WeaponProperty) property).getLevel() + startingLevel;
                if(level >= 0) {
                    int sweepingEdge = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.SWEEPING, player);
                    if(sweepingEdge >= 1) {
                        level += sweepingEdge;
                        if(level >= 3) if(!event.getDoSweep()) event.setDoSweep(true);
                        if(level >= 2) if(!event.getDoSweep() && player.onGround && tgtDistDelta < player.getAIMoveSpeed()) event.setDoSweep(true);
                        if(level >= 1) {
                            if(event.getSweepModifier() < 1.0F) {
                                // 1.0 Point of Damage
                                event.setSweepModifier((event.getBaseDamage() - 1.0F) / event.getBaseDamage());
                            }
                        }

                        level = level - 3;
                        if(level > 0) event.setSweepingAABB(event.getSweepingAABB().grow(level * ConfigHandler.compat.spartanWeaponry.enhanceSweepingAoE));
                    }
                }
            }
        });
    }
}
