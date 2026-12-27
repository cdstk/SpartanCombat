package spartancombat.config.folders;

import com.google.common.collect.Lists;
import net.minecraftforge.common.config.Config;

import java.util.List;

public class RLCombatConfig {

    @Config.Comment({
            "Changes how \"Jump Crit Max Distance\" calculates distance",
            "    RLCombat use distance between centers, meaning it is impossible to crit large targets",
            "This will make distance be calculated between bounding boxes",
            "    Enables Jump Crits against large targets and also when the player's size is increased"
    })
    @Config.Name("Jump Crit Range Bounding Box Distance")
    public boolean jumpCritBBRange = true;

    // TODO TEST TEST TEST
    @Config.Comment({
            "Changes how Sweep Targets calculates distance",
            "    RLCombat use distance between centers, meaning large targets are unlikely to be valid",
            "This will make distance be calculated between bounding boxes",
            "    Enables Sweep Attacks against large targets and also when the player's size is increased"
    })
    @Config.Name("Sweep AoE Circular Bounding Box Distance")
    public boolean sweepCircleBBRange = true;

    // TODO TEST TEST TEST
    @Config.Comment({
            "Mods that change the AoE AABB radius will also increase the circular distance check.",
            "Without this change, RLCombat does not shift the circular it draws around the player based on their Reach.",
            "Meaning enlarged sweeping attacks AABB increase rapidly diminishes near the edge of Reach.",
            "    Mods usually don't provide an AoE radius and Reach increase on the same weapon.",
            "This change will take the largest box size changed and add it to the circular distance check.",
            "    For example: A +1.0 x and z with +0.5 y box will use a +1 radius larger circle"
    })
    @Config.Name("Sweep AoE Circular Growth Range")
    public boolean sweepGrowCircle = true;

    @Config.Comment("Multiplier for how much Box Side Growth affects Circular Radius")
    @Config.Name("Sweep AoE Circular Growth Factor")
    public double sweepGrowCircleFactor = 1.0D;

    @Config.Comment({
            "Spartan Weapon Properties that by bypass \"Jump Crit Max Distance\"",
            "This allows the weapons to crit like in Vanilla, removing RLCombat's nerf for these weapons"
    })
    @Config.Name("Spartan Properties For Critical Reach")
    public List<String> spartanCritReachProps = Lists.newArrayList(
            "reach"
    );

    @Config.Comment({
            "Spartan Weapon Properties that by can sweep properly \"Random Crit\" enabled",
            "    RLCombat disable sweeping with Random Crits, meaning the ability is disabled randomly",
            "This allows the weapons to Sweep and Random Crit at the same time, removing RLCombat's nerf for these weapons",
            "    \"any_sweep\" can be specified to allow Any Sweep as Vanilla Swords don't have Spartan Properties"
    })
    @Config.Name("Spartan Properties For Random Crit Sweep")
    public List<String> spartanRandCritSweepProps = Lists.newArrayList(
            "any_sweep",
            "sweep_damage",
            "wide_sweep"
    );
}
