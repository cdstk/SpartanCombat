package spartancombat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fermiumbooter.FermiumRegistryAPI;
import net.minecraftforge.fml.relauncher.CoreModManager;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.MixinEnvironment;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.config.ConfigMigrator;
import spartancombat.wrapper.BetterSurvivalWrapper;

import java.io.File;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

@IFMLLoadingPlugin.MCVersion("1.12.2")
public class SpartanCombatPlugin implements IFMLLoadingPlugin {

	private static File CONFIG = null;

	public SpartanCombatPlugin() {
		FermiumRegistryAPI.enqueueMixin(false, "mixins.spartancombat.vanilla.json");
	}

	@Override
	public String[] getASMTransformerClass()
	{
		return new String[0];
	}
	
	@Override
	public String getModContainerClass()
	{
		return null;
	}
	
	@Override
	public String getSetupClass()
	{
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {
		boolean indev = Boolean.FALSE.equals(data.get("runtimeDeobfuscationEnabled"));
		if (indev) {
			MixinEnvironment.getDefaultEnvironment().setObfuscationContext("searge");
			CoreModManager.getReparseableCoremods().removeIf(s -> StringUtils.containsIgnoreCase(s, "fermiumbooter"));
		}

		File mcLocation = (File) data.get("mcLocation");
		if(mcLocation != null) {
			CONFIG = new File(new File(mcLocation, "config"), Tags.MODID + ".cfg");
			if(indev || checkModInDirectory(new File(mcLocation, "mods"), ModLoadedUtil.BETTER_SURVIVAL_MODID)) {
				BetterSurvivalWrapper.initEnums();
			}
			else if(CONFIG.exists()) {
				ConfigMigrator.resetNonLoadedEnum(CONFIG, BetterSurvivalUtil.WEAPON_TYPE_CONFIG_KEY,
						BetterSurvivalUtil.WeaponTypeWrapper.NULL.name(), BetterSurvivalUtil.WeaponTypeWrapper.class
				);
			}
		}
	}
	
	@Override
	public String getAccessTransformerClass()
	{
		return null;
	}

	// Had FermiumRegistryAPI Early Load issues
	private boolean checkModInDirectory(File folder, String targetModId) {
		if (!folder.exists() || !folder.isDirectory()) return false;

		File[] files = folder.listFiles((dir, name) -> name.endsWith(".jar"));
		if (files == null) return false;

		for (File file : files) {
			try (JarFile jar = new JarFile(file)) {
				JarEntry entry = jar.getJarEntry("mcmod.info");
				if (entry != null) {
					try (InputStreamReader reader = new InputStreamReader(jar.getInputStream(entry))) {
						JsonElement root = new JsonParser().parse(reader);
						Iterable<JsonElement> modList = root.isJsonArray()
								? root.getAsJsonArray()
								: root.getAsJsonObject().getAsJsonArray("modList");

						if (modList != null) {
							for (JsonElement mod : modList) {
								JsonObject obj = mod.getAsJsonObject();
								if (obj.has("modid") && targetModId.equals(obj.get("modid").getAsString())) {
									return true;
								}
							}
						}
					}
				}
			} catch (Exception ignored) {}
		}
		return false;
	}

}