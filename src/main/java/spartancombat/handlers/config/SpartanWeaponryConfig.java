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

    @Config.Comment("Skeletons holding spartan bows/crossbows will have a movement speed penalty when strafing depending on the extra projectile speed they get from their spartan ranged weapon.")
    @Config.Name("Enable Move Speed Penalty")
    public boolean enableMoveSpeedPenalty = true;

    @Config.Comment("Skeletons holding spartan bows/crossbows will gain a (multiplicative/op1) follow range modifier depending on the extra shooting range they get due to their increased projectile speed.")
    @Config.Name("Enable Follow Range Bonus")
    public boolean enableFollowRangeBonus = true;

    @Config.Comment("Skeletons holding spartan bows/crossbows will gain a bonus on the distance in which they will strafe around a target entity based on the extra projectile range they get from their spartan ranged weapon.")
    @Config.Name("Enable AI Strafe Distance Bonus")
    public boolean enableStrafeDistanceBonus = true;

    // Vanilla Drowned is 40 ticks vs Player is 10 ticks
    @Config.Comment("The range/projectile speed stat will provide a strafing distance bonus based on the difference between the vanilla bow.")
    @Config.Name("Throwing Weapon Shot Cooldown Multiplier")
    public float throwingCooldown = 1.5F;

    @Config.Comment("The range/projectile speed stat will provide a strafing distance bonus based on the difference between the vanilla bow.")
    @Config.Name("Throwing Weapon Full Reload Cooldown Multiplier")
    public float throwingFullReload = 1.5F;
}
