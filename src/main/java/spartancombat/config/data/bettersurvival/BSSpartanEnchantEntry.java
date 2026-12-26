package spartancombat.config.data.bettersurvival;

import meldexun.betterconfig.api.Order;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.config.Config;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.SpartanWeaponryUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class BSSpartanEnchantEntry {

    // Used to dynamically init but was a mess to check early loading
    public enum WeaponTypeWrapper {
        NULL,
        DAGGER,
        NUNCHAKU,
        BATTLEAXE,
        HAMMER
    }

    @Config.Name(BetterSurvivalUtil.WEAPON_TYPE_CONFIG_KEY)
    @Order(0)
    public WeaponTypeWrapper enchantment = WeaponTypeWrapper.NULL;

    @Config.Name("Spartan Weapon Properties")
    @Order(1)
    public List<String> types = new ArrayList<>();

    public BSSpartanEnchantEntry() {}

    public BSSpartanEnchantEntry(String... types) {
        Collections.addAll(this.types, types);
    }

    public BSSpartanEnchantEntry setEnchantment(String ench) {
        try {
            this.enchantment = WeaponTypeWrapper.valueOf(ench);
        } catch (IllegalArgumentException ignored) {}
        return this;
    }

    public static boolean hasBetterSurvivalTrait(ItemStack itemStack, String enchantType, Collection<BSSpartanEnchantEntry> entries) {
        if(ModLoadedUtil.spartanWeaponry.isLoaded() && SpartanWeaponryUtil.hasSpartanProperties(itemStack)) {
            for(BSSpartanEnchantEntry config : entries) {
                if(config.enchantment.name().equals(enchantType)) {
                    for(String type : config.types) {
                        if(SpartanWeaponryUtil.getFirstWeaponPropertyWithType(itemStack, SpartanWeaponryUtil.getWeaponPropertyStringObject(type)) != null)
                            return true;
                    }
                    break;
                }
            }
        }
        return false;
    }
}
