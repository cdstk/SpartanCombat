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
}
