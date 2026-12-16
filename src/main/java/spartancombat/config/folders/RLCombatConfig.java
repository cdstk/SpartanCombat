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
