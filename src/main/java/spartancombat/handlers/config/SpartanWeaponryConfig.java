package spartancombat.handlers.config;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import spartancombat.SpartanCombat;

@MixinConfig(name = SpartanCombat.MODID)
public class SpartanWeaponryConfig {

    @Config.Comment("Example Late Mixin Toggle Config")
    @Config.Name("Add Spartan Ranged Weapon Skeleton AI (SpartanWeaponry)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.spartanweaponry.rangedai.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "spartanweaponry",
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false //use this if the mixin is for an optional mod dependency that can be skipped with no issue if the mod is not present
    )
    public boolean enableSpartanRangedSkeletons = true;

    @Config.Comment("The range/projectile speed stat will provide a strafing penalty based on the difference between the vanilla bow.")
    @Config.Name("Enable Move Speed Penalty")
    public boolean enableMoveSpeedPenalty = true;

    @Config.Comment("The range/projectile speed stat will provide an op1 Follow Range Attribute bonus based on the difference between the vanilla bow.")
    @Config.Name("Enable Follow Range Bonus")
    public boolean enableFollowRangeBonus = true;

    @Config.Comment("The range/projectile speed stat will provide a strafing distance bonus based on the difference between the vanilla bow.")
    @Config.Name("Enable AI Strafe Distance Bonus")
    public boolean enableStrafeDistanceBonus = true;
}
