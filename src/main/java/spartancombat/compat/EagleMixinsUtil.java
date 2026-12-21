package spartancombat.compat;

import eaglemixins.util.DisarmingUtility;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;

public class EagleMixinsUtil {

    public static boolean isAllowedToDisarm(ItemStack stack, Entity entityDisarmed){
        return DisarmingUtility.isAllowedToDisarm(stack, entityDisarmed);
    }
}
