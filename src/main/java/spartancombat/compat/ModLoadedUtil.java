package spartancombat.compat;

import net.minecraftforge.fml.common.Loader;
import spartancombat.handlers.ForgeConfigHandler;

public abstract class ModLoadedUtil {

    public static final String FISH_UNDEAD_RISING_MODID = "mod_lavacow";
    public static final String SPARTAN_WEAPONRY_MODID = "spartanweaponry";

    private static Boolean fishUndeadRisingLoaded = null;
    private static Boolean spartanWeaponryLoaded = null;

    public static boolean isFishUndeadRisingLoaded() {
        if(fishUndeadRisingLoaded == null) fishUndeadRisingLoaded = Loader.isModLoaded(FISH_UNDEAD_RISING_MODID);

        return fishUndeadRisingLoaded;
    }

    public static boolean isSpartanWeaponryLoaded() {
        if(spartanWeaponryLoaded == null) spartanWeaponryLoaded = Loader.isModLoaded(SPARTAN_WEAPONRY_MODID);

        if(!ForgeConfigHandler.spartanWeaponry.enableSpartanRangedSkeletons) return false;

        return spartanWeaponryLoaded;
    }
}
