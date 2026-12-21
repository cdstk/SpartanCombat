package spartancombat.compat.spartanweaponry;

// TODO Consider this later, lookup method worked but config is clunky and won't sync in modpacks
public class CustomItemPropertiesHandler {

//    public static ToolMaterialEx DUMMY_MATERIAL = new ToolMaterialEx(Tags.MODID + ":dummy", "ingotDummy", 0, 0, 0, 0, 0, 0, 0);
//    private static Map<SpartanPropertyLookupEntry, WeaponProperty> LOADED_PROPERTIES = null;
//
//    public static void registerConfigured() {
//        if(LOADED_PROPERTIES == null) {
//            LOADED_PROPERTIES = new HashMap<>();
//            ForgeRegistries.ITEMS.forEach(item -> {
//                if(item instanceof IWeaponPropertyContainer<?>) {
//                    ((IWeaponPropertyContainer<?>) item).getAllWeaponProperties().forEach(property -> {
//                        LOADED_PROPERTIES.put(new SpartanPropertyLookupEntry(property.getType(), property.getLevel(), property.getMagnitude()), property);
//                    });
//                }
//            });
//        }
//
//        ConfigHandler.compat.spartanWeaponry.testEnum2.forEach((itemID, config) -> {
//            Item item = ForgeRegistries.ITEMS.getValue(itemID);
//            if(item instanceof IConfigurablePropertyContainer) {
//                IConfigurablePropertyContainer<?> customItem = (IConfigurablePropertyContainer<?>) item;
//                config.forEach(type -> {
//                    if(LOADED_PROPERTIES.containsKey(type)) customItem.addWeaponProperty(LOADED_PROPERTIES.get(type));
//                });
//            }
//        });
//    }
//
//    private static class SpartanPropertyLookupEntry {
//
//        @Config.Name("Spartan Weapon Property Type")
//        @Order(0)
//        public String type = "";
//
//        @Config.Name("Property Level")
//        @Order(1)
//        public int level = 0;
//
//        @Config.Name("Property Magnitude")
//        @Order(2)
//        public float magnitude = 0.0F;
//
//        public SpartanPropertyLookupEntry() {}
//
//        public SpartanPropertyLookupEntry(String type, int level, float magnitude) {
//            this.type = type;
//            this.level = level;
//            this.magnitude = magnitude;
//        }
//
//        @Override
//        public boolean equals(Object obj) {
//            if(this == obj) return true;
//
//            if(obj.getClass().equals(spartancombat.config.data.spartanweaponry.SpartanPropertyLookupEntry.class)) {
//                spartancombat.config.data.spartanweaponry.SpartanPropertyLookupEntry other = (spartancombat.config.data.spartanweaponry.SpartanPropertyLookupEntry) obj;
//                return other.level == this.level && other.magnitude == this.magnitude && other.type.equals(this.type);
//            }
//
//            return false;
//        }
//
//        @Override
//        public int hashCode() {
//            // Must use the exact same fields checked in equals()
//            return Objects.hash(this.level, this.magnitude, this.type);
//        }
//    }
}
