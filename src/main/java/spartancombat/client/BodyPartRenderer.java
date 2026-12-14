package spartancombat.client;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.handlers.ForgeConfigHandler;
import spartancombat.util.EntityPartAttackedHelper;

import java.util.List;
import java.util.Map;

public class BodyPartRenderer {

    private static final Map<EntityEquipmentSlot, float[]> PART_COLORS = Maps.newHashMap(ImmutableMap.<EntityEquipmentSlot, float[]>builder()
            .put(EntityEquipmentSlot.HEAD, new float[] {0F, 1F, 0F})
            .put(EntityEquipmentSlot.CHEST, new float[] {0F, 1F, 1F})
            .put(EntityEquipmentSlot.LEGS, new float[] {0F, 0F, 1F})
            .put(EntityEquipmentSlot.FEET, new float[] {1F, 0F, 1F})
            .build());

    @SubscribeEvent
    public static void onRenderWorldLastEvent(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if(!mc.getRenderManager().isDebugBoundingBox()) return;
        if(!ForgeConfigHandler.debug.entityPartAttacked) return;

        float partialTicks = event.getPartialTicks();
        double camX = mc.getRenderManager().viewerPosX;
        double camY = mc.getRenderManager().viewerPosY;
        double camZ = mc.getRenderManager().viewerPosZ;
        World world = mc.world;
        List<Entity> list = world.getEntities(EntityLivingBase.class, entity -> entity != mc.player || mc.gameSettings.thirdPersonView != 0);

        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();

        for (Entity entity : list) {
            double posX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - camX;
            double posY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - camY;
            double posZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - camZ;
            AxisAlignedBB localBB = entity.getEntityBoundingBox().offset(posX - entity.posX, posY - entity.posY, posZ - entity.posZ);

            Map<EntityEquipmentSlot, double[]> boxes = EntityPartAttackedHelper.getBoxes(entity);
            for (Map.Entry<EntityEquipmentSlot, double[]> entry : boxes.entrySet()) {
                AxisAlignedBB part = EntityPartAttackedHelper.scaleAABB(localBB, entry.getValue());
                float[] color = PART_COLORS.getOrDefault(entry.getKey(), new float[] {1F, 0F, 0F});
                RenderGlobal.drawSelectionBoundingBox(part, color[0], color[1], color[2], 1F);
            }
        }

        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }
}
