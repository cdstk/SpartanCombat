package spartancombat.config.folders;

import net.minecraftforge.common.config.Config;

public class BodyPartAttackConfig {

    @Config.Comment({
            "Generic Body Part Attacked Mechanic inspired by First Aid mod's player only system.",
            "Involved any time \"attacking a Body Part\" is mentioned.",
            "Body Part Attacked is based on:",
            "    Line of Sight Hitscan check for melee/ranged (ex Player/Guardian)",
            "    Entity collision (projectile) check ranged (ex Mob)",
            "    Entity proximity, position and size, check for melee (ex Mob)"
    })
    @Config.Name("Enable Body Part Attacked Handling")
    public boolean enableHandling = true;

    @Config.Comment("The mechanic will only be active when Players are involved as attackers or victims")
    @Config.Name("Players Only")
    public boolean playersOnly = true;
}
