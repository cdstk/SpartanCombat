package spartancombat.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import spartancombat.config.ConfigHandler;

import java.util.UUID;

public class SpartanCombatAPI {

    private static final UUID BS_BATTLE_AXE_CLEAVE_UUID = UUID.fromString("14009c65-ec01-4e8e-b8fa-24553633b7a1");
    private static final UUID BS_HAMMER_GROUND_SLAM_UUID = UUID.fromString("40941b1a-5058-4e2e-8a81-c75512ae0093");
    private static final UUID SW_TWO_HANDED_CHARGE_UUID = UUID.fromString("a4334616-138a-4e1d-84ac-50ee968f5195");

    public static UUID getBSAxeCleaveUUID() { return BS_BATTLE_AXE_CLEAVE_UUID; }
    public static UUID getBSHammerSlamUUID() { return BS_HAMMER_GROUND_SLAM_UUID; }
    public static UUID getSWTwoHandedChargeUUID() { return SW_TWO_HANDED_CHARGE_UUID; }

    /** Max Op2 Attack Damage Attribute Modifier from Two-Handed Charge **/
    public static float getTwoHandedChargeMaxDamage(float magnitude) {
        return (magnitude * ConfigHandler.compat.spartanWeaponry.twoHandedMagnitudeMult) + ConfigHandler.compat.spartanWeaponry.twoHandedMagnitudeFlat;
    }

    /** Two-Handed Attack Charge Period, scales linearly with normal attack cooldown **/
    public static float getTwoHandedChargePeriod(EntityPlayer player, float magnitude) {
        return player.getCooldownPeriod() * getTwoHandedChargeMaxDamage(magnitude);
    }

    /** Two-Handed Attack Charged Strength, ensure that the standard 0.5 adjustment ticks are added to the charge ticks when calculating damage **/
    public static float getTwoHandedChargeStrength(EntityPlayer player, float magnitude, float chargeTicks) {
        return MathHelper.clamp(chargeTicks / getTwoHandedChargePeriod(player, magnitude), 0.0F, 1.0F);
    }
}
