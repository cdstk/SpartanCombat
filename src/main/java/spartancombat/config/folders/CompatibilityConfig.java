package spartancombat.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import spartancombat.Tags;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.config.ConfigHandler;

@MixinConfig(name = Tags.MODID)
public class CompatibilityConfig {

    public static final String NAME = "Mod Compatibility";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    @Config.Name(BetterSurvivalConfig.NAME)
    public BetterSurvivalConfig betterSurvival = new BetterSurvivalConfig();

    @Config.Name("RLCombat")
    public RLCombatConfig rlcombat = new RLCombatConfig();

    @Config.Name("Spartan Shields")
    public SpartanShieldsConfig spartanShields = new SpartanShieldsConfig();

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

    @Config.Comment("Enable full compatibility with Spartan Shields")
    @Config.Name("Mixin: Spartan Shields Compatibility (Spartan Shields)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.spartanshields.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.SPARTAN_SHIELDS_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean spartanShieldsMixinCompat = true;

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
    public boolean spartanWeaponryMixinCompat = true;

    @Config.Comment({
            "Enable full compatibility with Better Survival",
            "Adds:",
            "    Generic Weapon Trait toggles for Assassinate, Bash, Combo, and Disarm, any weapon can use them",
            "    Assassinate and Dagger Backstab configurable",
            "    Bash Stun and Ground Slam Stun separated and configurable",
            "    Shield Enchantment/traits generic and configurable",
            "    Battle Axe giving a Right-Click like Hammer, performs Disarming Cleave AoE",
            "    Disarm overhauled to affect Armor, inflicts Damage Over Time is vulnerable",
            "    Custom Shields partially effective while sneaking as can never trigger Vanilla Shield debuff block",
            "    Education passive in Offhand like So Many Enchantment's Adept Enchantment",
            "Fixes:",
            "    Hammer Ground Slam Damaging on Clientside",
            "    Hammer Ground Slam Respects Griefing Rules",
            "    Hammer Ground Slam AoE Range checking square instead of square root distance",
            "    Custom Shields considered Vanilla Passive Shields",
            "    Custom Shields block all projectiles instead of only arrows"
    })
    @Config.Name("Mixin: Better Survival Compatibility (Better Survival)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.bettersurvival.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.BETTER_SURVIVAL_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean betterSurvivalMixinTraits = true;

    @Config.Comment({
            "Enables usage of the [" + BetterSurvivalConfig.BS_PENETRATION_NAME + "] config",
            "An alternative to existing patches with an emphasis on retaining original quirks.",
            "Primary Comparison: RLMixins' \"Penetration Damage Fix\" integration with SpartanWeaponry and RLCombat",
            "Fixes:",
            "    Damage total being split early, resulting in different modifier order causing reduced overall damage in some cases",
            "    Piercing damage type not being considered player, inconsistently applying bonuses compared to without",
            "    Sweeping attacks being canceled if the piercing damage was fatal/killed the target",
            "Compared to RLMixins:",
            "    Only requires Better Survival, Spartan Weaponry and RLCombat are optional and compatible",
            "    Retains trait of damaging with an instant preemptive indirect piercing attack",
            "    Retains trait of piercing attack is considered magic",
            "    Retains trait of piercing attack from any close range/direct attacks involving the player",
            "    Damage is Configurable"
    })
    @Config.Name("Mixin: Better Survival Penetration Fix (Better Survival)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.bettersurvival.penetration.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.BETTER_SURVIVAL_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean betterSurvivalMixinPenetration = true;

    @Config.Comment({
            "Enables usage of the [" + BetterSurvivalConfig.BS_TRAIT_SPARTAN_NAME + "] config",
            "Spartan Weaponry Properties can be configured to use Better Survival Weapon Enchantments and Traits"
    })
    @Config.Name("Mixin: Spartan Weaponry Better Survival Traits (Better Survival/Spartan Weaponry)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.bettersurvival.spartanenchant.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.BETTER_SURVIVAL_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.SPARTAN_WEAPONRY_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean betterSurvivalMixinSpartan = true;

    @Config.Comment({
            "Allows Spartan Shield Bashing to recognize modded Knockback such as Advanced Knockback from So Many Enchantments.",
            "RLCombat will be used to check Knockback Enchantment modifier for mainhand and offhand.",
            "Shield Bash attack will be performed with RLCombat attacks instead of a custom immunity frame resetting punch."
    })
    @Config.Name("Mixin: Spartan Shields Bash With RLCombat (RLCombat/Spartan Shields)")
    @MixinConfig.MixinToggle(lateMixin = "mixins.spartancombat.spartanshields.rlcombat.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.RLCOMBAT_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @MixinConfig.CompatHandling(
            modid = ModLoadedUtil.SPARTAN_SHIELDS_MODID,
            desired = true,
            reason = "Mod needed for this Mixin to properly work",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    public boolean spartanShieldMixinRLCombat = true;
}
