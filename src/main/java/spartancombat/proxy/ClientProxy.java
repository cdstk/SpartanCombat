package spartancombat.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.common.MinecraftForge;
import spartancombat.client.BodyPartRenderer;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.RLCombatUtil;
import spartancombat.compat.spartanweaponry.client.SpartanWeaponryHandlerClient;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(BodyPartRenderer.class);

        if(ModLoadedUtil.spartanWeaponry.isLoaded()) MinecraftForge.EVENT_BUS.register(SpartanWeaponryHandlerClient.class);
    }

    @Override
    public void playerAttackWithCurrentItem(EntityLivingBase attacker) {
        Minecraft mc = Minecraft.getMinecraft();
        if (attacker == mc.player && !mc.player.isRowingBoat()) {
            if (mc.objectMouseOver.typeOfHit == RayTraceResult.Type.ENTITY) {
                mc.playerController.attackEntity(mc.player, mc.objectMouseOver.entityHit);
                mc.player.swingArm(EnumHand.MAIN_HAND);
                if (ModLoadedUtil.rlCombat.isLoaded()) {
                    RLCombatUtil.playMainhandAnimation(mc.player);
                }
            }
        }
    }
}
