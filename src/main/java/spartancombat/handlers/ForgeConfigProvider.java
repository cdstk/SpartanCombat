package spartancombat.handlers;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.Level;
import spartancombat.SpartanCombat;
import spartancombat.util.bowprofile.ClassBowProfile;
import spartancombat.util.bowprofile.DummyBowProfile;
import spartancombat.util.bowprofile.ICustomBowProfile;
import spartancombat.util.bowprofile.IDBowProfile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ForgeConfigProvider {

    private static final Map<String,ICustomBowProfile> customBowProfiles = new HashMap<>();

    public static void init(){
        ForgeConfigProvider.initCustomBowProfiles();
    }

    public static ICustomBowProfile getCustomBowProfile(Item item){
        ICustomBowProfile customBowProfile = null;

        if(item.getRegistryName() != null)
            customBowProfile = ForgeConfigProvider.customBowProfiles.getOrDefault(item.getRegistryName().toString(), null);
        if(customBowProfile == null)
            customBowProfile = ForgeConfigProvider.customBowProfiles.getOrDefault(item.getClass().toString(), null);

        return customBowProfile;
    }

    public static void initCustomBowProfiles(){
        ForgeConfigProvider.customBowProfiles.clear();
        ForgeConfigProvider.customBowProfiles.putAll(Arrays
            .stream(ForgeConfigHandler.skeletonAI.itemClassBlacklist)
            .map(s -> s.split(","))
            .filter(split -> {
                try {
                    Class.forName(split[0].trim());
                    return true;
                } catch (ClassNotFoundException e) {
                    SpartanCombat.LOGGER.log(Level.WARN, "Item Class not found for entry: {}, ignoring", (Object) split);
                    return false;
                }
            })
            .collect(Collectors.toMap(
                    split -> split[0].trim(), //Key
                    split -> {                //Value
                        try {
                            Class<?> customBowClass = Class.forName(split[0].trim());
                            if(split.length >= 6) return new ClassBowProfile(
                                    customBowClass,
                                    Float.parseFloat(split[1].trim()),
                                    Float.parseFloat(split[2].trim()),
                                    Float.parseFloat(split[3].trim()),
                                    Float.parseFloat(split[4].trim()),
                                    Integer.parseInt(split[5].trim())
                            );
                            else return new ClassBowProfile(customBowClass);
                        }
                        catch (NumberFormatException e) {
                            SpartanCombat.LOGGER.log(Level.WARN, "NumberFormatException in entry: {}, ignoring", (Object) split);
                        }
                        catch (ClassNotFoundException ignored) {

                        }
                        return new DummyBowProfile();
                    }
            ))
        );
        ForgeConfigProvider.customBowProfiles.putAll(Arrays
                .stream(ForgeConfigHandler.skeletonAI.itemIDBlacklist)
                .map(s -> s.split(","))
                .filter(split -> {
                    if(Item.REGISTRY.getObject(new ResourceLocation(split[0].trim())) == null){
                        SpartanCombat.LOGGER.log(Level.WARN, "Item ID not found for entry: {}, ignoring", (Object) split);
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toMap(
                        split -> split[0].trim(), //Key
                        split -> {                //Value
                            ResourceLocation customBowID = new ResourceLocation(split[0].trim());
                            try {
                                if (split.length >= 6) return new IDBowProfile(
                                        customBowID,
                                        Float.parseFloat(split[1].trim()),
                                        Float.parseFloat(split[2].trim()),
                                        Float.parseFloat(split[3].trim()),
                                        Float.parseFloat(split[4].trim()),
                                        Integer.parseInt(split[5].trim())
                                );
                            }
                            catch (NumberFormatException e) {
                                SpartanCombat.LOGGER.log(Level.WARN, "NumberFormatException in entry: {}, ignoring", (Object) split);
                            }
                            return new IDBowProfile(customBowID);
                        }
                ))
        );
    }
}
