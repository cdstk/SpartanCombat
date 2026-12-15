package spartancombat.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;

public class ReachFixUtil {

    /** Reach with Spartan **/
    public static double getEntityReach(EntityPlayer player, EnumHand hand) {
        return meldexun.reachfix.util.ReachFixUtil.getEntityReach(player, hand);
    }
}
