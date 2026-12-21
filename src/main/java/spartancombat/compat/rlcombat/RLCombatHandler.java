package spartancombat.compat.rlcombat;

import bettercombat.mod.event.RLCombatSweepEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.handlers.CommonHandler;

public class RLCombatHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRLCombatSweep(RLCombatSweepEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        CommonHandler.removeSweepingModifier(player);
    }
}
