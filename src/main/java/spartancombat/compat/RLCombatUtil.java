package spartancombat.compat;

import bettercombat.mod.util.ConfigurationHandler;
import net.minecraft.entity.Entity;
import spartancombat.config.ConfigHandler;
import spartancombat.util.EntityPartAttackedHelper;

public class RLCombatUtil {

    public static boolean isWithinJumpCritRange(Entity attacker, Entity target) {
        float distance = ConfigHandler.compat.rlcombat.jumpCritBBRange
                ? (float) EntityPartAttackedHelper.getBoundingBoxDistance(attacker.getEntityBoundingBox(), target.getEntityBoundingBox())
                : attacker.getDistance(target);
        return distance < ConfigurationHandler.server.distanceToJumpCrit;
    }
}
