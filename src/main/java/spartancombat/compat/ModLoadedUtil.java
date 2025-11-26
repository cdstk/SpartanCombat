package spartancombat.compat;

import net.minecraftforge.fml.common.Loader;
import spartancombat.handlers.ForgeConfigHandler;

public abstract class ModLoadedUtil {

    public static final String SPARTAN_WEAPONRY_MODID = "spartanweaponry";

    private static Boolean spartanWeaponryLoaded = null;

    public static boolean isSpartanWeaponryLoaded() {
        if(spartanWeaponryLoaded == null) spartanWeaponryLoaded = Loader.isModLoaded(SPARTAN_WEAPONRY_MODID);

        if(!ForgeConfigHandler.spartanWeaponry.enableSpartanRangedSkeletons) return false;

        return spartanWeaponryLoaded;
    }
}
