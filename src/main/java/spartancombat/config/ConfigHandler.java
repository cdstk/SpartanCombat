package spartancombat.config;

import meldexun.betterconfig.api.BetterConfig;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.Tags;
import spartancombat.config.folders.CompatibilityConfig;

@BetterConfig(modid = Tags.MODID, version = Tags.CFG_VERSION)
public class ConfigHandler {
	
	@Config.Name("Mod Compatibility")
	public static final CompatibilityConfig compat = new CompatibilityConfig();

	@Config.Name("Debug")
	public static final DebugConfig debug = new DebugConfig();

	public static class DebugConfig {

		@Config.Comment("Renders the relative Body Part positions with F3 + B")
		@Config.Name("Entity Body Part Attacked Render")
		public boolean bodyPartRender = false;

		@Config.Comment("Debug Logger for the mechanic, based on First Aid's Player Body Parts")
		@Config.Name("Entity Body Part Attacked Logger")
		public boolean bodyPartLog = false;
	}

	@Mod.EventBusSubscriber(modid = Tags.MODID)
	private static class EventHandler{

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if(event.getModID().equals(Tags.MODID)) {
				BetterConfigManager.sync(Tags.MODID);
			}
		}
	}
}