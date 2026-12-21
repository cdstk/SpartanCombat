package spartancombat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.spartanweaponry.RLCombatSpartanHandler;
import spartancombat.compat.spartanweaponry.SpartanWeaponryHandler;
import spartancombat.handlers.AttackBodyPartHandler;
import spartancombat.handlers.CommonHandler;
import spartancombat.proxy.CommonProxy;

@Mod(
        modid = Tags.MODID,
        version = Tags.VERSION,
        name = Tags.NAME,
        dependencies =
                "required-after:fermiumbooter@[1.5.2,);" +
                "required-after:betterconfig@[1.3.0,);"
)
public class SpartanCombat {
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean completedLoading = false;
	
    @SidedProxy(clientSide = "spartancombat.proxy.ClientProxy", serverSide = "spartancombat.proxy.CommonProxy")
    public static CommonProxy PROXY;
	
	@Instance(Tags.MODID)
	public static SpartanCombat instance;
	
	@Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(AttackBodyPartHandler.class);
        MinecraftForge.EVENT_BUS.register(CommonHandler.class);

        if(ModLoadedUtil.spartanWeaponry.isLoaded()) {
            MinecraftForge.EVENT_BUS.register(SpartanWeaponryHandler.class);
            if(ModLoadedUtil.rlCombat.isLoaded()) {
                MinecraftForge.EVENT_BUS.register(RLCombatSpartanHandler.class);
            }
        }

        SpartanCombat.PROXY.preInit();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        completedLoading = true;
    }
}