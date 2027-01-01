package spartancombat.config.folders;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.config.Config;
import spartancombat.config.data.PotionEffectEntry;
import spartancombat.config.data.SoundEffectEntry;
import spartancombat.config.data.bettersurvival.BSSpartanEnchantEntry;

import java.util.Arrays;
import java.util.Set;

public class BetterSurvivalConfig {

    public static final String NAME = "Better Survival";
    public static final String DIR = CompatibilityConfig.DIR + "." + NAME;

    public void onConfigChange() {
        this.bashStun.onConfigChange();
        this.hammerStun.onConfigChange();

        this.disarmBleed.onConfigChange();
        this.battleAxeBleed.onConfigChange();
        this.battleAxeCleaveSfx.onConfigChange();
    }

    @Config.Comment({
            "Mobs will be able to use the Bash and Disarm Generic Traits",
            "Vanilla allowed only Daggers and Assassinate"
    })
    @Config.Name("Generic Traits For Mobs")
    public boolean weaponTraitMobs = true;

    @Config.Comment("Makes the Assassinate Enchantment a generic trait and rehandles any related Dagger trait")
    @Config.Name("Generic Assassinate Trait")
    public boolean assassinateTrait = true;

    @Config.Comment({
            "Generic Assassinate Trait Damage",
            "    1st - Base Bonus",
            "    2nd - Bonus per level of Assassinate",
            "    3rd - Degrees Cone"
    })
    @Config.Name("Assassinate Damage")
    public Vec3d assassinateDamage = new Vec3d(0.0, 1.0D / 3.0D, 60.0D);

    @Config.Comment("Assassinate Damage Bonus")
    @Config.Name("Assassinate Dagger Damage")
    public double assassinateDamageDagger = 1.0D;

    @Config.Comment("Makes the Bash Enchantment a generic trait and rehandles any related Hammer trait")
    @Config.Name("Generic Bash Trait")
    public boolean bashTrait = true;

    @Config.Comment("Potion Effect applied")
    @Config.Name("Bash Stun Potion Effect")
    public PotionEffectEntry bashStun = new PotionEffectEntry(new ResourceLocation("mujmajnkraftsbettersurvival:stun"), 0, 20 * 5);

    @Config.Comment("Makes the Combo Enchantment a generic trait and rehandles any related Nunchaku trait")
    @Config.Name("Generic Combo Trait")
    public boolean comboTrait = false;

    @Config.Comment({
            "Generic Combo Trait Damage",
            "    1st - Bonus Per Hit",
            "    2nd - Bonus per level of Combo",
            "    3rd - Combo Damage Bonus Cap"
    })
    @Config.Name("Combo Damage")
    public Vec3d comboDamage = new Vec3d(0.0D, 0.05D, 1.0D);

    @Config.Comment("Combo Damage Bonus Per Hit")
    @Config.Name("Combo Nunchaku Damage")
    public double comboDamageNunchaku = 0.1D;

    @Config.Comment("Makes the Disarm Enchantment a generic trait and rehandles any related Battle Axe trait")
    @Config.Name("Generic Disarm Trait")
    public boolean disarmTrait = true;

    @Config.Comment("Possible Equipment that can be Disarmed")
    @Config.Name("Disarm Equipment Slots")
    public Set<EntityEquipmentSlot> disarmSlots = Sets.newLinkedHashSet(ImmutableSet.<EntityEquipmentSlot>builder()
            .addAll(Arrays.asList(EntityEquipmentSlot.values()))
            .build());

    @Config.Comment({
            "Disarming Armor pieces will try to use a \"Body Part\" attacked",
            "    Body Part - A relative position on the target's hitbox"
    })
    @Config.Name("Disarm Body Part Hit")
    public boolean disarmBodyPart = true;

    @Config.Comment("Potion Effect applied")
    @Config.Name("Bleed Potion Effect")
    public PotionEffectEntry disarmBleed = new PotionEffectEntry(new ResourceLocation("poison"), 0, 20 * 8);

    @Config.Comment("Potion Effect applied will ignore Potion Immunities")
    @Config.Name("Bleed Potion Effect Ignores Immunity")
    public boolean disarmBleedIgnoreImmunity = true;

    @Config.Comment("Makes Shield Enchantments generic traits, usable by any Shield")
    @Config.Name("Generic Shield Trait")
    public boolean shieldTrait = true;

    @Config.Comment({
            "Blocking Power Stats",
            "Better Survival Shields use this for their base damage reduction amount.",
            "Vanilla Shields use this for incoming damage reduction for mods that remove the full damage blocking.",
            "    1st - Round Shield",
            "    2nd - Big Shield",
            "    3rd - All other shields"
    })
    @Config.Name("Shield Blocking Power")
    public Vec3d shieldBlockingPower = new Vec3d(0.5D, 0.8D, 0.5D);

    // TODO Consider not using Vanilla Thorns static damage method, since weak right above lvl 10
    @Config.Comment({
            "Reflection Enchantment",
            "Scaled like the Thorns Enchantment but independent of it.",
            "    1st - Level Multiplier for Thorns trigger chance",
            "    2nd - Level Multiplier for Thorns damage amount",
            "    3rd - Durability damage per trigger",
            "Vanilla would be 1.0,1.0,1.0"
    })
    @Config.Name("Shield Reflection")
    public Vec3d shieldReflection = new Vec3d(1.0D, 3.0D, 1.0D);

    @Config.Comment("Portion of Blocking Power used per level of Spellproof when reducing magic damage.")
    @Config.Name("Shield Spell Shield")
    public float shieldSpellShield = 1.0F / 3.0F;

    @Config.Comment({
            "Shield Weight Stats",
            "Better Survival Shields use this for their right mouse speed penalty and Weightless bonus.",
            "Vanilla Shields only use this for Weightless Enchantment bonus",
            "    1st - Round Shield",
            "    2nd - Big Shield",
            "    3rd - All other shields"
    })
    @Config.Name("Shield Weight")
    public Vec3d shieldWeight = new Vec3d(1.0D, 3.0D, 3.0D);

    @Config.Comment({
            "Allows Custom Shields to be partially effective when sneaking, similar to Bedrock Edition.",
            "This is the effectiveness compared to fully blocking.",
            "    Reflection Enchantment will still trigger",
            "    Projectiles will not be fully blocked",
            "    Heavy Enchantment Knockback Resistance will not be active",
            "Set to 0.0 to disable."
    })
    @Config.Name("Custom Shield Sneak Absorption")
    public float custShieldSneak = 0.2F;

    @Config.Comment({
            "Allows Custom Shields to fully block any projectile instead of only arrows.",
            "Vanilla does not fully block them and so triggers on hit effects such as debuffs and knockback."
    })
    @Config.Name("Custom Shield Block Any Projectile")
    public boolean custShieldAnyProjectile = true;

    @Config.Comment("Makes Custom Shields be considered Vanilla Shields for passive bonuses such as Enchantments")
    @Config.Name("Custom Shield Is Shield Fix")
    public boolean custShieldIsShield = true;

    @Config.Comment({
            "Battle Axe's Cleave Damage",
            "Designed to be similar to Hammer's Ground Slam",
            "Perform an AoE Sweeping attack with a 100% chance to disarm or bleed",
            "    1st - Op2 Attack Damage Modifier, set to -1.0 to disable the Cleave",
            "    2nd - Additional horizontal range",
            "    3rd - Additional vertical range"
    })
    @Config.Name("Battle Axe Cleave Damage")
    public Vec3d battleAxeCleave = new Vec3d(-0.5D, 2.0D, 0.0D);

    @Config.Comment({
            "Cost to use the Battle Axe's Cleave",
            "    1st - Durability",
            "    2nd - Cooldown Ticks",
            "    3rd - Attack Cooldown Strength"
    })
    @Config.Name("Battle Axe Cleave Cost")
    public Vec3d battleAxeCleaveCost = new Vec3d(10, 200.0D, 0.9D);

    @Config.Name("Battle Axe Cleave Ice and Fire Effects")
    public boolean battleAxeCleaveIaFEffects = true;

    @Config.Comment("Potion Effect applied")
    @Config.Name("Battle Axe Cleave Potion Effect")
    public PotionEffectEntry battleAxeBleed = new PotionEffectEntry(new ResourceLocation("poison"), 0, 20 * 4);

    @Config.Comment("Potion Effect applied will ignore Potion Immunities")
    @Config.Name("Battle Axe Cleave Potion Effect Ignores Immunity")
    public boolean battleAxeBleedIgnoreImmunity = true;

    @Config.Name("Battle Axe Cleave Sound Effect")
    public SoundEffectEntry battleAxeCleaveSfx = new SoundEffectEntry(new ResourceLocation("entity.witch.throw"), SoundCategory.NEUTRAL);

    @Config.Comment("Ground Slam will check EntityMobGriefingEvent when block crushing.")
    @Config.Name("Hammer Ground Slam Grief Fix")
    public boolean hammerGroundSlamGriefFix = true;

    @Config.Comment({
            "Hammer's Ground Slam Damage",
            "Damage = (Player Attack Damage + flat_damage) * (1 - [(Distance / Max Range)])",
            "    1st - Op2 Attack Damage Modifier, set to -1.0 to ignore this config",
            "    2nd - flat_damage",
            "    3rd - Effective Max AoE Range Multiplier",
            "Vanilla Damage = ([Weapon Base Damage / 2] + 1.5) * (1 - [Distance Squared / 20])",
            "Vanilla makes it unclear what it intended with the use of Distance Squared vs Square Root Max Range",
            "    It always selected targets in a 9x9 box",
            "    It checked a circle using [Distance Squared < 2 * Max Range]",
            "    It scaled damage fall off with distance / 20",
            "Max AoE Range Modifier = 0.5 is about Vanilla"
    })
    @Config.Name("Hammer Ground Slam Damage")
    public Vec3d hammerGroundSlam = new Vec3d(-0.5D, 1.5D, 0.5D);

    @Config.Comment({
            "Cost to use the Hammer's Ground Slam",
            "    1st - Durability",
            "    2nd - Cooldown Ticks",
            "    3rd - Attack Cooldown Strength"
    })
    @Config.Name("Hammer Ground Slam Cost")
    public Vec3d hammerGroundSlamCost = new Vec3d(10, 200.0D, 0.0D);

    @Config.Comment("Ground Slam will trigger Ice and Fire mod bonuses")
    @Config.Name("Hammer Ground Slam Ice and Fire Effects")
    public boolean hammerGroundSlamIaFEffects = true;

    @Config.Comment("Potion Effect applied by the Ground Slam")
    @Config.Name("Hammer Ground Slam Potion Effect")
    public PotionEffectEntry hammerStun = new PotionEffectEntry(new ResourceLocation("mujmajnkraftsbettersurvival:stun"), 0, 10 * 5);

    @Config.Comment("Education passively works in the Offhand. Fixes RLCombat Offhand Education never doing anything.")
    @Config.Name("Education Offhand")
    @Config.RequiresMcRestart
    public boolean educationOffhand = true;

    @Config.Comment({
            "Penetration's Piercing Damage Portion (Percent)",
            "Damage Portion = (flat_bonus + ((Penetration Level + level_modifier) * per_level)",
            "    1st - Flat bonus ignoring Level",
            "    2nd - Enchantment Level Modifier",
            "    3rd - Per Level Amount",
    })
    public static final String BS_PENETRATION_NAME = "Penetration Damage";
    @Config.Name(BS_PENETRATION_NAME)
    public Vec3d penetrationDamage = new Vec3d(0.0D, 2.0D, 0.1D);

    @Config.Comment({
            "Spartan Weaponry Properties can be configured to use Better Survival Weapon Enchantments and Traits",
            "    Enchantments are automatically allowed on affected Weapons",
            "    Base chance/bonus applies to affected Weapons",
            "Other mods may assign the Enchantments, but base chance/bonus is changed by this Config"
    })
    public static final String BS_TRAIT_SPARTAN_NAME = "Weapon Trait For Spartan Property";
    @Config.Name(BS_TRAIT_SPARTAN_NAME)
    public Set<BSSpartanEnchantEntry> enchantmentSpartanProps = Sets.newLinkedHashSet(ImmutableSet.<BSSpartanEnchantEntry>builder()
            .add(new BSSpartanEnchantEntry("extra_damage_backstab").setEnchantment("DAGGER"))
            .add(new BSSpartanEnchantEntry("knockback").setEnchantment("HAMMER"))
            .add(new BSSpartanEnchantEntry("versatile").setEnchantment("BATTLEAXE"))
            .build());
}
