package spartancombat.compat;

import bettercombat.mod.client.handler.EventHandlersClient;
import bettercombat.mod.util.ConfigurationHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import spartancombat.config.ConfigHandler;
import spartancombat.util.EntityPartAttackedHelper;

public class RLCombatUtil {

    public static boolean isWithinJumpCritRange(Entity attacker, Entity target) {
        float distance = ConfigHandler.compat.rlcombat.jumpCritBBRange
                ? (float) EntityPartAttackedHelper.getBoundingBoxDistance(attacker.getEntityBoundingBox(), target.getEntityBoundingBox())
                : attacker.getDistance(target);
        return distance < ConfigurationHandler.server.distanceToJumpCrit;
    }

    public static void playMainhandAnimation(EntityPlayer player) {
        EventHandlersClient.resetMainhandAnimationCooldown(player.getCooldownPeriod());
        EventHandlersClient.betterCombatMainhand.initiateAnimation();
    }
}
