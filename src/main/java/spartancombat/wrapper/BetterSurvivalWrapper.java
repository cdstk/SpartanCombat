package spartancombat.wrapper;

import com.mujmajnkraft.bettersurvival.config.ForgeConfigHandler;
import com.mujmajnkraft.bettersurvival.enchantments.EnchantmentSpecialBonus;
import net.minecraftforge.common.util.EnumHelper;
import spartancombat.compat.BetterSurvivalUtil;

public class BetterSurvivalWrapper {

    public static int getPotionDivisor() { return ForgeConfigHandler.potions.potionDivisor; }

    // TODO Verify if safe
    /** Called Early in Core Mod **/
    public static void initEnums() {
        for(EnchantmentSpecialBonus.EnumWeaponType value : EnchantmentSpecialBonus.EnumWeaponType.values()) {
            EnumHelper.addEnum(BetterSurvivalUtil.WeaponTypeWrapper.class, value.name(), new Class[0]);
        }
    }
}
