package spartancombat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import spartancombat.handlers.AttackBodyPartHandler;
import spartancombat.handlers.ModRegistry;
import spartancombat.proxy.CommonProxy;

@Mod(
        modid = SpartanCombat.MODID,
        version = SpartanCombat.VERSION,
        name = SpartanCombat.NAME,
        dependencies = "required-after:fermiumbooter@[1.5.2,);"
)
public class SpartanCombat {
    public static final String MODID = "spartancombat";
    public static final String VERSION = "0.0.0";
    public static final String NAME = "SpartanCombat";
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean completedLoading = false;
	
    @SidedProxy(clientSide = "spartancombat.proxy.ClientProxy", serverSide = "spartancombat.proxy.CommonProxy")
    public static CommonProxy PROXY;
	
	@Instance(MODID)
	public static SpartanCombat instance;
	
	@Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModRegistry.init();

        MinecraftForge.EVENT_BUS.register(AttackBodyPartHandler.class);

        SpartanCombat.PROXY.preInit();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        completedLoading = true;
    }
}