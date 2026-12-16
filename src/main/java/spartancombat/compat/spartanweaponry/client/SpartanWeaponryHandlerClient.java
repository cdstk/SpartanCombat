package spartancombat.compat.spartanweaponry.client;

import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;

public class SpartanWeaponryHandlerClient {

    private static final ResourceLocation VANILLA_WIDGETS_TEX_PATH = new ResourceLocation("textures/gui/widgets.png");

    @SubscribeEvent
    public static void onRenderCrosshair(RenderGameOverlayEvent.Post event) {
        if (!ConfigHandler.compat.spartanWeaponry.twoHandedCharge) return;
        switch (ConfigHandler.client.spartanChargeIndicator) {
            case UP: return;
            case DOWN: if(event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR) return; break;
            default: if(event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return; break;
        }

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
            if(ConfigHandler.client.spartanChargeIndicator != EnumFacing.DOWN) {
                renderChargeAttackIndicator(
                        event.getResolution(),
                        chargeStrength,
                        chargePeriod
                );
            }
            else {
                renderHotbarChargeAttackIndicator(
                        event.getResolution(),
                        chargeStrength
                );
            }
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
                // no op, copy of RLCombat
            }
            else {
                GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                GlStateManager.enableAlpha();

                int y = sh / 2 - 7 + 16;
                int x = sw / 2 - 8;
                switch (ConfigHandler.client.spartanChargeIndicator) {
                    case NORTH: y -= 22; break;
                    case EAST: x += 15; break;
                    case SOUTH: y += 15; break;
                    case WEST: x -= 15; break;
                }

                if(chargeStrength >= 1.0F && chargePeriod > 5.0F) {
                    GuiUtils.drawTexturedModalRect(x, y, 68, 94, 16, 16, 0);
                }
                else if(chargeStrength < 1.0F) {
                    int textureProgress = (int)(chargeStrength * 17.0F);
                    GuiUtils.drawTexturedModalRect(x, y, 36, 94, 16, 4, 0);
                    GuiUtils.drawTexturedModalRect(x, y, 52, 94, textureProgress, 4, 0);
                }
            }
        }
    }

    /** Based Hotbar Indicator {@link GuiIngame#renderHotbar(ScaledResolution, float)} **/
    private static void renderHotbarChargeAttackIndicator(ScaledResolution scaledResolution, float chargeStrength) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getRenderViewEntity() instanceof EntityPlayer) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getTextureManager().bindTexture(VANILLA_WIDGETS_TEX_PATH);
            EntityPlayer entityplayer = (EntityPlayer)mc.getRenderViewEntity();
            EnumHandSide enumhandside = entityplayer.getPrimaryHand().opposite();
            int swHalf = scaledResolution.getScaledWidth() / 2;

            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            RenderHelper.enableGUIStandardItemLighting();

            if (chargeStrength <= 1.0F) {
                int y = scaledResolution.getScaledHeight() - 20;
                int x = swHalf + 91 + 6;

                if (enumhandside == EnumHandSide.RIGHT) {
                    x = swHalf - 91 - 22;
                }

                mc.getTextureManager().bindTexture(Gui.ICONS);
                int textureProgress = (int)(chargeStrength * 19.0F);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GuiUtils.drawTexturedModalRect(x, y, 0, 94, 18, 18, 0);
                GuiUtils.drawTexturedModalRect(x, y + 18 - textureProgress, 18, 112 - textureProgress, 18, textureProgress, 0);
            }

            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
        }
    }
}
