package spartancombat.compat.spartanweaponry;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.RLCombatUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;
import spartancombat.config.data.SpartanBodyCritEntry;
import spartancombat.handlers.AttackBodyPartHandler;

public class SpartanWeaponryHandler {

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if(player.world.isRemote) return;
        if(event.getResult() != Event.Result.DEFAULT) return;
        if(ModLoadedUtil.rlCombat.isLoaded() && !RLCombatUtil.isWithinJumpCritRange(player, event.getTarget())) return;
        ItemStack itemStack = player.getHeldItemMainhand();

        for(SpartanBodyCritEntry config : ConfigHandler.compat.spartanWeaponry.bodyPartCriticalProps) {
            if(SpartanWeaponryUtil.getFirstWeaponPropertyWithType(itemStack, config.type) != null) {
                EntityEquipmentSlot slotHit = AttackBodyPartHandler.getClickedSlot(player);
                if(slotHit != null) {
                    if(config.slots.contains(slotHit)) {
                        if(event.getDamageModifier() < 1.5F) event.setDamageModifier(1.5F);
                        event.setResult(Event.Result.ALLOW);
                        return;
                    }
                }
            }
        }
    }
}
