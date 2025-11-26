package spartancombat.handlers;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.SpartanCombat;
import spartancombat.handlers.config.SkeletonAIConfig;
import spartancombat.handlers.config.SpartanWeaponryConfig;

@Config(modid = SpartanCombat.MODID)
public class ForgeConfigHandler {

//	@Config.Comment("Client-Side Options")
//	@Config.Name("Client Options")
//	public static final ClientConfig client = new ClientConfig();

	@Config.Comment("Server-Side Options")
	@Config.Name("Server Options")
	public static final SkeletonAIConfig skeletonAI = new SkeletonAIConfig();

	@Config.Comment("")
	@Config.Name("SpartanWeaponry Mixins")
	public static final SpartanWeaponryConfig spartanWeaponry = new SpartanWeaponryConfig();

//	public static class ClientConfig {
//
//		@Config.Comment("Example client side config option")
//		@Config.Name("Example Client Option")
//		public boolean exampleClientOption = true;
//	}

	@Mod.EventBusSubscriber(modid = SpartanCombat.MODID)
	private static class EventHandler{

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if(event.getModID().equals(SpartanCombat.MODID)) {
				ConfigManager.sync(SpartanCombat.MODID, Config.Type.INSTANCE);

				ForgeConfigProvider.init();
			}
		}
	}
}