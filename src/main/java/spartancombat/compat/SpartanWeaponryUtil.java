package spartancombat.compat;

import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.util.EntityDamageSourceIndirectArmorPiercing;
import com.oblivioussp.spartanweaponry.util.IDamageSourceArmorPiercing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;

import java.util.ArrayList;
import java.util.List;

public class SpartanWeaponryUtil {

    // Spartan compares with ==
    public static String getWeaponPropertyStringObject(String type) {
        switch (type) {
            case WeaponProperties.PROPERTY_TYPE_THROWABLE: return WeaponProperties.PROPERTY_TYPE_THROWABLE;
            case WeaponProperties.PROPERTY_TYPE_BLOCK_MELEE: return WeaponProperties.PROPERTY_TYPE_BLOCK_MELEE;
            case WeaponProperties.PROPERTY_TYPE_TWO_HANDED: return WeaponProperties.PROPERTY_TYPE_TWO_HANDED;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_CHEST: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_CHEST;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_HEAD: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_HEAD;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_RIDING: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_RIDING;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_THROWN: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_THROWN;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_UNARMOURED: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_UNARMOURED;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_UNDEAD: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_UNDEAD;
            case WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_BACKSTAB: return WeaponProperties.PROPERTY_TYPE_EXTRA_DAMAGE_BACKSTAB;
            case WeaponProperties.PROPERTY_TYPE_DAMAGE_ABSORB: return WeaponProperties.PROPERTY_TYPE_DAMAGE_ABSORB;
            case WeaponProperties.PROPERTY_TYPE_REACH: return WeaponProperties.PROPERTY_TYPE_REACH;
            case WeaponProperties.PROPERTY_TYPE_SWEEP_DAMAGE: return WeaponProperties.PROPERTY_TYPE_SWEEP_DAMAGE;
            case WeaponProperties.PROPERTY_TYPE_WIDE_SWEEP: return WeaponProperties.PROPERTY_TYPE_WIDE_SWEEP;
            case WeaponProperties.PROPERTY_TYPE_KNOCKBACK: return WeaponProperties.PROPERTY_TYPE_KNOCKBACK;
            case WeaponProperties.PROPERTY_TYPE_NAUSEA: return WeaponProperties.PROPERTY_TYPE_NAUSEA;
            case WeaponProperties.PROPERTY_TYPE_ARMOUR_PIERCING: return WeaponProperties.PROPERTY_TYPE_ARMOUR_PIERCING;
            case WeaponProperties.PROPERTY_TYPE_SHIELD_BREACH: return WeaponProperties.PROPERTY_TYPE_SHIELD_BREACH;
            case WeaponProperties.PROPERTY_TYPE_VERSATILE: return WeaponProperties.PROPERTY_TYPE_VERSATILE;
            case WeaponProperties.PROPERTY_TYPE_QUICK_STRIKE: return WeaponProperties.PROPERTY_TYPE_QUICK_STRIKE;
        }
        return "";
    }

    public static boolean hasSpartanProperties(ItemStack stack) {
        return stack.getItem() instanceof IWeaponPropertyContainer;
    }

    public static Object getAnyWeaponPropertyFromList(ItemStack stack, List<String> types) {
        for(String type : types) {
            Object property = getFirstWeaponPropertyWithType(stack, type);
            if(property != null)
                return property;
        }
        return null;
    }

    /** Null or size > 0 **/
    public static List<Object> getWeaponPropertiesFromList(ItemStack stack, List<String> types) {
        List<Object> props = types.isEmpty() ? null : new ArrayList<>();
        for(String type : types) {
            List<Object> propsOfType = getAllWeaponPropertiesWithType(stack, type);
            if(propsOfType != null)
                props.addAll(propsOfType);
        }
        return props;
    }

    public static int getHighestLevel(List<Object> properties) {
        int level = 0;

        if(properties != null) {
            for(Object property : properties) {
                if(property instanceof WeaponProperty)
                    level = Math.max(level, ((WeaponProperty) property).getLevel());
            }
        }

        return level;
    }

    public static float getHighestMagnitude(List<Object> properties) {
        float magnitude = 0F;

        if(properties != null) {
            for(Object property : properties) {
                if(property instanceof WeaponProperty)
                    magnitude = Math.max(magnitude, ((WeaponProperty) property).getMagnitude());
            }
        }

        return magnitude;
    }

    public static Object getFirstWeaponPropertyWithType(ItemStack stack, String type) {
        Item item = stack.getItem();
        if (item instanceof IWeaponPropertyContainer<?>) {
            IWeaponPropertyContainer<?> propertyContainer = (IWeaponPropertyContainer<?>) item;
            return propertyContainer.getFirstWeaponPropertyWithType(getWeaponPropertyStringObject(type));
        }
        return null;
    }

    /** Null or size > 0 **/
    public static List<Object> getAllWeaponPropertiesWithType(ItemStack stack, String type) {
        Item item = stack.getItem();
        if (item instanceof IWeaponPropertyContainer<?>) {
            IWeaponPropertyContainer<?> propertyContainer = (IWeaponPropertyContainer<?>) item;
            List<WeaponProperty> properties = propertyContainer.getAllWeaponPropertiesWithType(getWeaponPropertyStringObject(type));
            if(properties != null) return new ArrayList<>(properties);
        }
        return null;
    }

    /** Use ReachFix when possible **/
    public static double getReachBonus(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        Item item = stack.getItem();
        if (!(item instanceof IWeaponPropertyContainer<?>)) {
            return 0.0D;
        }
        IWeaponPropertyContainer<?> propertyContainer = (IWeaponPropertyContainer<?>) item;
        WeaponProperty reachProperty = propertyContainer.getFirstWeaponPropertyWithType("reach");
        if (reachProperty == null) {
            return 0.0D;
        }
        return reachProperty.getMagnitude() - 5.0D;
    }

    public static float getDamageSourcePiercing(DamageSource source) {
        float percent = 0.0F;
        if(source instanceof IDamageSourceArmorPiercing) {
            percent = ((IDamageSourceArmorPiercing)source).getPercentage();
        }
        return percent;
    }

    public static DamageSource causePenetrationDamage(String damageTypeIn, Entity source, Entity indirectEntityIn, float piercingPercentage) {
        return new EntityDamageSourceIndirectArmorPiercing(damageTypeIn, source, indirectEntityIn, piercingPercentage).setMagicDamage();
    }
}
