package spartancombat.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.common.MinecraftForge;
import spartancombat.client.BodyPartRenderer;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.RLCombatUtil;
import spartancombat.compat.bettersurvival.client.BetterSurvivalClientHandler;
import spartancombat.compat.spartanweaponry.client.SpartanWeaponryHandlerClient;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(BodyPartRenderer.class);

        if(ModLoadedUtil.betterSurvival.isLoaded()) MinecraftForge.EVENT_BUS.register(BetterSurvivalClientHandler.class);
        if(ModLoadedUtil.spartanWeaponry.isLoaded()) MinecraftForge.EVENT_BUS.register(SpartanWeaponryHandlerClient.class);
    }

    @Override
    public void playerAttackWithCurrentItem(EntityLivingBase attacker) {
        Minecraft mc = Minecraft.getMinecraft();
        if (attacker == mc.player && !mc.player.isRowingBoat()) {
            if (mc.objectMouseOver.typeOfHit == RayTraceResult.Type.ENTITY) {
                mc.playerController.attackEntity(mc.player, mc.objectMouseOver.entityHit);
                mc.player.swingArm(EnumHand.MAIN_HAND);

                // I would use RLCombat packets, but it requires copying the compat for IaF, ReachFix, and RLCombat
                // If I want it consistent with Better Survival, I don't need IaF yet so...
                // TODO Ice and Fire
                if (ModLoadedUtil.rlCombat.isLoaded()) {
                    RLCombatUtil.playMainhandAnimation(mc.player);
                }
            }
        }
    }
}
