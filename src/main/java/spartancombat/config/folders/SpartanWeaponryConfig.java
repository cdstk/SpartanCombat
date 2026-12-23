package spartancombat.config.folders;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraftforge.common.config.Config;
import spartancombat.config.data.SpartanBodyCritEntry;

import java.util.Map;
import java.util.Set;

public class SpartanWeaponryConfig {

    @Config.Comment({
            "Spartan Weapon Properties that can guarantee Critical Hits when attacking a \"Body Part\"",
            "    Body Part - A relative position on the target's hitbox",
            "    RLCombat's \"Jump Crit Max Distance\" will restrict Body Part Crits"
    })
    @Config.Name("Body Part Critical Properties")
    public Set<SpartanBodyCritEntry> bodyPartCriticalProps = Sets.newLinkedHashSet(ImmutableSet.<SpartanBodyCritEntry>builder()
            .add(new SpartanBodyCritEntry("extra_damage_head", EntityEquipmentSlot.HEAD))
            .add(new SpartanBodyCritEntry("extra_damage_chest", EntityEquipmentSlot.CHEST))
            .build());

    @Config.Comment({
            "Spartan Weapon Properties that can receive an exclusive bonus from the Sweeping Edge Enchantment",
            "    Vanilla Spartan Weaponry did not provide an interaction with every Spartan Sweep and Sweeping Edge",
            "    Specify properties and level +/- modifier",
            "    The default values disable Sweep 1 interaction, as it already worked with Sweeping Edge",
            "",
            "    Sweeping Edge is required",
            "    Behavior Level = Property Level + Configured Level Modifier",
            "Behavior Levels:",
            "    1: Standard Damage 50% -> 100%",
            "    2: Can perform weakened grounded Sweeping Attack without full charge",
            "    3: Can always perform weakened and aerial Sweeping Attacks",
            "    +4: AoE range grows for each additional level"
    })
    @Config.Name("Enhanced Sweeping Edge Properties")
    public Map<String, Integer> enhanceSweepingProps = Maps.newLinkedHashMap(ImmutableMap.<String, Integer>builder()
            .put("sweep_damage", -2)
            .put("wide_sweep", 1)
            .build());

    @Config.Comment({
            "Additional AoE range for each Behavior Level beyond 3",
            "Grows exactly like the Wide Sweep config \"wideSweepAdditionalRange\""
    })
    @Config.Name("Enhanced Sweeping Edge AoE Growth")
    public double enhanceSweepingAoE = 0.5;

    @Config.Comment({
            "Two-Handed Weapons will be able to charge a stronger attack with right mouse",
            "Damage bonus is a linear Attack Damage attribute boost, meaning there is no DPS boost",
            "Max charge duration is based on Weapon Attack Speed and Penalty/Magnitude"
    })
    @Config.Name("Two Handed Chargeable Attack")
    public boolean twoHandedCharge = true;

    @Config.Comment({
            "Two-Handed Penalty/Magnitude Modifier used to determine max charge duration and damage potential",
            "Max Damage/Charge Time = flat_modifier + Two-Hand Penalty * mult_modifier"
    })
    @Config.Name("Two Handed Chargeable Magnitude Flat Modifier")
    public float twoHandedMagnitudeFlat = 0.0F;

    @Config.Comment({
            "Two-Handed Penalty/Magnitude Modifier used to determine max charge duration and damage potential",
            "Max Damage/Charge Time = flat_modifier + Two-Hand Penalty * mult_modifier"
    })
    @Config.Name("Two Handed Chargeable Magnitude Multiplier Modifier")
    public float twoHandedMagnitudeMult = 2.0F;

    @Config.Comment("Right Click Action, BOW is also used by throwing weapons")
    @Config.Name("Two Handed Chargeable Action")
    public EnumAction twoHandedAction = EnumAction.BOW;

}
