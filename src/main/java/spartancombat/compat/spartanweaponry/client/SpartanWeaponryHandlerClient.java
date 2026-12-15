package spartancombat.compat.spartanweaponry.client;

import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;

public class SpartanWeaponryHandlerClient {

    @SubscribeEvent
    public static void onRenderCrosshair(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            return;
        }
        if (!ConfigHandler.compat.spartanWeaponry.twoHandedCharge) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if(player == null) return;
        ItemStack itemStack = player.getHeldItemMainhand();
        if(itemStack != player.getActiveItemStack()) return;

        Object property = SpartanWeaponryUtil.getFirstWeaponPropertyWithType(itemStack, "two_handed");
        if(property instanceof WeaponProperty) {
            float magnitude = ((WeaponProperty) property).getMagnitude();
            float chargePeriod = SpartanCombatAPI.getTwoHandedChargePeriod(player, magnitude);
            float chargeStrength = SpartanCombatAPI.getTwoHandedChargeStrength(player, magnitude, player.getItemInUseMaxCount());
            renderChargeAttackIndicator(
                    event.getResolution(),
                    chargeStrength,
                    chargePeriod
            );
        }
    }
    /** Based on RLCombat Offhand Indicator {@link bettercombat.mod.client.gui.GuiCrosshairsBC#renderAttackIndicator(float, ScaledResolution)} **/
    private static void renderChargeAttackIndicator(ScaledResolution scaledResolution, float chargeStrength, float chargePeriod) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(Gui.ICONS);
        GlStateManager.enableBlend();

        GameSettings gamesettings = mc.gameSettings;
        if(gamesettings.thirdPersonView == 0) {
            int sw = scaledResolution.getScaledWidth();
            int sh = scaledResolution.getScaledHeight();
            if(gamesettings.showDebugInfo && !gamesettings.hideGUI && !mc.player.hasReducedDebug() && !gamesettings.reducedDebugInfo) {

            }
            else {
                GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                GlStateManager.enableAlpha();
                GuiUtils.drawTexturedModalRect(sw / 2 - 7, sh / 2 - 7, 0, 0, 16, 16, 0);
                if(mc.gameSettings.attackIndicator == 1) {
                    boolean fullyCooledIcon = false;
                    if(mc.pointedEntity instanceof EntityLivingBase && chargeStrength >= 1.0F) {
                        fullyCooledIcon = chargePeriod > 5.0F;
                        fullyCooledIcon = fullyCooledIcon & mc.pointedEntity.isEntityAlive();
                    }

                    if(fullyCooledIcon) {
                        int i = sh / 2 - 7 + 16;
                        int j = sw / 2 - 8;
                        GuiUtils.drawTexturedModalRect(j, i, 68, 94, 16, 16, 0);
                    }
                    else {
                        int i = sh / 2 - 7 + 16;
                        int j = sw / 2 - 7;

                        if(chargeStrength < 1.0F) {
                            int k = (int)(chargeStrength * 17.0F);
                            GuiUtils.drawTexturedModalRect(j - 15, i, 36, 94, 16, 4, 0);
                            GuiUtils.drawTexturedModalRect(j - 15, i, 52, 94, k, 4, 0);
                        }
                    }
                }
            }
        }
    }
}
