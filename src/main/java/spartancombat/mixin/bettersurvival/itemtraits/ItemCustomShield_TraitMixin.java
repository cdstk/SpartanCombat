package spartancombat.mixin.bettersurvival.itemtraits;

import com.mujmajnkraft.bettersurvival.Reference;
import com.mujmajnkraft.bettersurvival.init.ModItems;
import com.mujmajnkraft.bettersurvival.items.ItemCustomShield;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import spartancombat.config.ConfigHandler;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(ItemCustomShield.class)
public abstract class ItemCustomShield_TraitMixin extends ItemShield {

    @Shadow(remap = false) public float blockpower;
    @Shadow(remap = false) private int weight;

    @Inject(
            method = "<init>",
            at = @At("TAIL"),
            remap = false
    )
    private void spartanCombat_betterSurvivalItemCustomShield_initConfig(float blockpower, int weight, CallbackInfo ci){
        if(ConfigHandler.compat.betterSurvival.shieldTrait) {
            if(blockpower == 0.5F) this.blockpower = (float) ConfigHandler.compat.betterSurvival.shieldBlockingPower.x;
            else if(blockpower == 0.8F) this.blockpower = (float) ConfigHandler.compat.betterSurvival.shieldBlockingPower.y;

            if(weight == 1) this.weight = (int) ConfigHandler.compat.betterSurvival.shieldWeight.x;
            else if(weight == 3) this.weight = (int) ConfigHandler.compat.betterSurvival.shieldWeight.y;
        }
    }

    @ModifyConstant(
            method = "getDamageBlocked",
            constant = @Constant(floatValue = 3.0F),
            remap = false
    )
    private float spartanCombat_betterSurvivalItemCustomShield_getDamageBlockedSpellShield(float constant){
        if(ConfigHandler.compat.betterSurvival.shieldTrait) {
            return 1.0F / ConfigHandler.compat.betterSurvival.shieldSpellShield;
        }
        return constant;
    }

    @Inject(
            method = "getDamageBlocked",
            at = @At(value = "INVOKE", target = "Lcom/mujmajnkraft/bettersurvival/items/ItemCustomShield;damageShield(FLnet/minecraft/entity/player/EntityPlayer;)V"),
            remap = false
    )
    private void spartanCombat_betterSurvivalItemCustomShield_getDamageBlockedSfx(EntityLivingBase wielder, DamageSource source, float amount, CallbackInfoReturnable<Float> cir){
        wielder.world.setEntityState(wielder, (byte) 29);
    }

    @Unique
    @Override
    public boolean isShield(ItemStack stack, @Nullable EntityLivingBase entity) {
        return super.isShield(stack, entity) || ConfigHandler.compat.betterSurvival.custShieldIsShield;
    }

    @Unique
    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return I18n.translateToLocal(this.getUnlocalizedNameInefficiently(stack) + ".name").trim();
    }

    @Unique
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        if(this == ModItems.smallshield) {
            String s = net.minecraft.client.resources.I18n.format(Reference.MOD_ID + ".smallshield.desc");
            tooltip.add(TextFormatting.AQUA + s);
        }
        else if(this == ModItems.bigshield) {
            String s = net.minecraft.client.resources.I18n.format(Reference.MOD_ID + ".bigshield.desc");
            tooltip.add(TextFormatting.AQUA + s);
        }
    }
}
