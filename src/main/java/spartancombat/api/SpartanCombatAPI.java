package spartancombat.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import spartancombat.config.ConfigHandler;

public class SpartanCombatAPI {

    /** Max Op2 Attack Damage Attribute Modifier from Two-Handed Charge **/
    public static float getTwoHandedChargeMaxDamage(float magnitude) {
        return magnitude * ConfigHandler.compat.spartanWeaponry.twoHandedMagnitudeMod;
    }

    /** Two-Handed Attack Charge Period, scales linearly with normal attack cooldown **/
    public static float getTwoHandedChargePeriod(EntityPlayer player, float magnitude) {
        return player.getCooldownPeriod() / (magnitude * ConfigHandler.compat.spartanWeaponry.twoHandedMagnitudeMod);
    }

    /** Two-Handed Attack Charged Strength **/
    public static float getTwoHandedChargeStrength(EntityPlayer player, float magnitude, float chargeTicks) {
        return MathHelper.clamp(chargeTicks / getTwoHandedChargePeriod(player, magnitude), 0.0F, 1.0F);
    }
}
