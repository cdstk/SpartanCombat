package spartancombat.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import spartancombat.Tags;
import spartancombat.compat.ModLoadedUtil;

@MixinConfig(name = Tags.MODID)
public class CompatibilityConfig {

    @Config.Name("RLCombat")
    public RLCombatConfig rlcombat = new RLCombatConfig();

    @Config.Name("Spartan Weaponry")
    public SpartanWeaponryConfig spartanWeaponry = new SpartanWeaponryConfig();

    @Config.Comment("Handle Potion Hits in vanilla, improves immunity frame checks and duration effects only apply within 10 remaining duration ticks")
    @Config.Name("Mixin: Better Survival Potion Hit Handling (Vanilla/Better Survival)")
    @MixinConfig.MixinToggle(earlyMixin = "mixins.spartancombat.bettersurvival.vanilla.potionhit.json", lateMixin = "mixins.spartancombat.bettersurvival.potionhit.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.BETTER_SURVIVAL_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean betterSurvivalMixinPotion = true;

    @Config.Comment("Enable full compatibility with RLCombat")
    @Config.Name("Mixin: RLCombat Compatibility (RLCombat)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.rlcombat.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = spartancombat.compat.ModLoadedUtil.RLCOMBAT_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean rlcombatMixinCompat = true;

    @Config.Comment("Enable full compatibility with Spartan Weaponry")
    @Config.Name("Mixin: Spartan Weaponry Compatibility (Spartan Weaponry)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.spartanweaponry.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.SPARTAN_WEAPONRY_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean spartanMixinCompat = true;
}
