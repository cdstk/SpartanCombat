package spartancombat.compat;

import bettercombat.mod.client.handler.EventHandlersClient;
import bettercombat.mod.compat.EnchantCompatHandler;
import bettercombat.mod.util.ConfigurationHandler;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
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

    public static int getKnockbackModifier(EntityLivingBase entityLivingBase, EnumHand enumHand, float cooledStr) {
        EnchantCompatHandler.knockbackFromOffhand = enumHand == EnumHand.OFF_HAND;
        EnchantCompatHandler.knockbackCooledStrength = cooledStr;
        return EnchantmentHelper.getKnockbackModifier(entityLivingBase);
    }
}
