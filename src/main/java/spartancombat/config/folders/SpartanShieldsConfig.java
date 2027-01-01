package spartancombat.config.folders;

import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.config.Config;

public class SpartanShieldsConfig {

    @Config.Comment("Makes Shield Bash a generic trait, but only available if Enchanted with Knockback")
    @Config.Name("Generic Shield Bash")
    public boolean shieldBashTrait = true;

    @Config.Comment({
            "Makes Spartan Shield Enchantments generic",
            "The only base Spartan Shields Enchantment is Spikes",
    })
    @Config.Name("Generic Shield Enchantments")
    public boolean shieldEnchantmentsTrait = true;

    @Config.Comment({
            "Spikes Enchantment",
            "Scaled like the Thorns Enchantment but independent of it.",
            "    1st - Level Multiplier for Thorns trigger chance",
            "    2nd - Level Multiplier for Thorns damage amount",
            "    3rd - Multiplier for Thorns Durability cost per trigger",
            "Vanilla would be 1.334,1.0,3.0"
    })
    @Config.Name("Shield Spikes")
    public Vec3d shieldSpikes = new Vec3d(3.0D, 1.0D, 1.0D);
}
