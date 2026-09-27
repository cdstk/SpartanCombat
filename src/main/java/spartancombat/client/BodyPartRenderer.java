package spartancombat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.handlers.AttackBodyPartHandler;

import java.util.List;

public class BodyPartRenderer {

    @SubscribeEvent
    public static void onRenderWorldLastEvent(RenderWorldLastEvent event) {
        if(!Minecraft.getMinecraft().getRenderManager().isDebugBoundingBox()) return;
//        if(Minecraft.getMinecraft().isReducedDebug()) return;

        float partialTicks = event.getPartialTicks();
        Minecraft mc = Minecraft.getMinecraft();
        double camX = mc.getRenderManager().viewerPosX;
        double camY = mc.getRenderManager().viewerPosY;
        double camZ = mc.getRenderManager().viewerPosZ;
        EntityPlayer player = mc.player;
        World world = mc.world;
//        List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().grow(6.0D));
        List<Entity> list = world.getEntities(EntityLivingBase.class, entity -> entity != player);

        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();

        for (Entity entity : list) {
            double posX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - camX;
            double posY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - camY;
            double posZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - camZ;
            AxisAlignedBB bb = entity.getEntityBoundingBox();
            AxisAlignedBB head =
                    new AxisAlignedBB(
                            bb.minX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartStart(entity, AttackBodyPartHandler.HitRegion.HEAD),
                            bb.minZ - entity.posZ + posZ,
                            bb.maxX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartEnd(entity, AttackBodyPartHandler.HitRegion.HEAD),
                            bb.maxZ - entity.posZ + posZ
                    );
            {
//                Vec3d forward = entity.getLookVec();
                Vec3d forward = entity.getLook(partialTicks);
                forward = new Vec3d(forward.x, 0, forward.z).normalize();

                double depth = entity.width * 0.5;

                // Build a smaller AABB centered toward the front
                head = new AxisAlignedBB(
                                bb.minX - entity.posX + posX,
                                bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartStart(entity, AttackBodyPartHandler.HitRegion.HEAD),
                                bb.minZ - entity.posZ + posZ,
                                bb.maxX - entity.posX + posX,
                                bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartEnd(entity, AttackBodyPartHandler.HitRegion.HEAD),
                                bb.maxZ - entity.posZ + posZ
                );
                head = head.offset(
                        forward.x * depth * 0.5,
                        0,
                        forward.z * depth * 0.5
                );
            }
            AxisAlignedBB body =
                    new AxisAlignedBB(
                            bb.minX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartStart(entity, AttackBodyPartHandler.HitRegion.BODY),
                            bb.minZ - entity.posZ + posZ,
                            bb.maxX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartEnd(entity, AttackBodyPartHandler.HitRegion.BODY),
                            bb.maxZ - entity.posZ + posZ
                    );
            AxisAlignedBB legs =
                    new AxisAlignedBB(
                            bb.minX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartStart(entity, AttackBodyPartHandler.HitRegion.LEGS),
                            bb.minZ - entity.posZ + posZ,
                            bb.maxX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartEnd(entity, AttackBodyPartHandler.HitRegion.LEGS),
                            bb.maxZ - entity.posZ + posZ
                    );
            AxisAlignedBB feet =
                    new AxisAlignedBB(
                            bb.minX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartStart(entity, AttackBodyPartHandler.HitRegion.FEET),
                            bb.minZ - entity.posZ + posZ,
                            bb.maxX - entity.posX + posX,
                            bb.minY - entity.posY + posY + AttackBodyPartHandler.getPartEnd(entity, AttackBodyPartHandler.HitRegion.FEET),
                            bb.maxZ - entity.posZ + posZ
                    );
            RenderGlobal.drawSelectionBoundingBox(
                    head,
                    0F,
                    1F,
                    0F,
                    1F
            );
            RenderGlobal.drawSelectionBoundingBox(
                    body,
                    0F,
                    1F,
                    1F,
                    1F
            );
            RenderGlobal.drawSelectionBoundingBox(
                    legs,
                    0F,
                    0F,
                    1F,
                    1F
            );
            RenderGlobal.drawSelectionBoundingBox(
                    feet,
                    1F,
                    0F,
                    1F,
                    1F
            );
        }

        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }
}
