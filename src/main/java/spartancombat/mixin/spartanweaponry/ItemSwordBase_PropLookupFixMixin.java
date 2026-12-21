package spartancombat.mixin.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import net.minecraft.item.ItemSword;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemSwordBase.class)
public abstract class ItemSwordBase_PropLookupFixMixin extends ItemSword {

    @Shadow(remap = false) protected List<WeaponProperty> properties;
    @Shadow(remap = false) protected ToolMaterialEx materialEx;

    public ItemSwordBase_PropLookupFixMixin(ToolMaterial material) {
        super(material);
    }

    @ModifyReturnValue(
            method = "getFirstWeaponPropertyWithType",
            at = @At("RETURN"),
            remap = false
    )
    private WeaponProperty spartanCombat_spartanWeaponryItemSwordBase_getFirstWeaponPropertyWithTypeEquals(WeaponProperty original, String type){
        if(original == null) {
            for(WeaponProperty property : this.properties) {
                if(property.getType().equals(type))
                    return property;
            }
            for(WeaponProperty property : this.materialEx.getAllWeaponProperties()) {
                if(property.getType().equals(type))
                    return property;
            }
        }
        return original;
    }

    @ModifyReturnValue(
            method = "getAllWeaponPropertiesWithType",
            at = @At("RETURN"),
            remap = false
    )
    private List<WeaponProperty> spartanCombat_spartanWeaponryItemSwordBase_getAllWeaponPropertiesWithTypeEquals(List<WeaponProperty> original, String type){
        if(original == null) {
            List<WeaponProperty> result = new ArrayList<>();

            for(WeaponProperty property : properties) {
                if(property.getType().equals(type))
                    result.add(property);
            }
            for(WeaponProperty property : materialEx.getAllWeaponProperties()) {
                if(property.getType().equals(type))
                    result.add(property);
            }

            if(result.isEmpty())
                return null;
        }
        return original;
    }
}
