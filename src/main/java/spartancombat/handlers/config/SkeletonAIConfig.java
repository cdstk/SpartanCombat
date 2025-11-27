package spartancombat.handlers.config;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import spartancombat.SpartanCombat;

@MixinConfig(name = SpartanCombat.MODID)
public class SkeletonAIConfig {

    @Config.Comment("Example Early Mixin Toggle Config")
    @Config.Name("0. Master Skeleton Additional Weaponry Ranged Toggle")
    @MixinConfig.MixinToggle(earlyMixin = "mixins.spartancombat.vanilla.rangedai.json", defaultValue = true)
    public boolean masterAddSkeletonWeapons = true;

    @Config.Comment("Allows Strays and Wither Skeletons to use offhand vanilla tipped arrows and allows any skeleton to use offhand arrow items.")
    @Config.Name("Enable Modded Offhand Arrows For All Bows")
    public boolean enabledModdedArrowsForAll = true;

    @Config.Comment("Allows Strays and Wither Skeletons to use offhand vanilla tipped arrows and allows any skeleton to use offhand arrow items.")
    @Config.Name("Toggle")
    public boolean flag = false;

    @Config.Comment("Item classes blacklisted from handling")
    @Config.Name("Item Class Blacklist")
    public String[] itemClassBlacklist = new String[]{
            "com.dhanantry.scapeandrunparasites.item.tool.WeaponToolRangeBase,1.5,1.47,0.47,0,40"
    };

    @Config.Comment("Item ids in the format \"domain:itemname\" blacklisted from handling")
    @Config.Name("Item ID Blacklist")
    public String[] itemIDBlacklist = new String[]{
            "srparasites:weapon_bow,1.5,1.47,0.47,0,40",
            "srparasites:weapon_bow_sentient,1.5,1.47,0.47,0,40"
    };
}
