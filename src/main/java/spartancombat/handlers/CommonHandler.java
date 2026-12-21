package spartancombat.handlers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.compat.ModLoadedUtil;

public class CommonHandler {

    public static void removeAttackModifier(EntityLivingBase entity) {
        IAttributeInstance atkDmg = entity.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if(atkDmg != null) {
            atkDmg.removeModifier(SpartanCombatAPI.getBSHammerSlamUUID());
        }
        if(!ModLoadedUtil.rlCombat.isLoaded()) {
            removeSweepingModifier(entity);
        }
    }

    public static void removeSweepingModifier(EntityLivingBase entity) {
        IAttributeInstance atkDmg = entity.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if(atkDmg != null) {
            atkDmg.removeModifier(SpartanCombatAPI.getBSAxeCleaveUUID());
            atkDmg.removeModifier(SpartanCombatAPI.getSWTwoHandedChargeUUID());
        }
    }

    // Clear Attack Modifier
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onPlayerAttackEntityLowest(AttackEntityEvent event) {
        if(event.isCanceled()) removeAttackModifier(event.getEntityPlayer());
    }

    // Clear Attack Modifier
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onLivingAttackHighest(LivingAttackEvent event) {
        DamageSource damageSource = event.getSource();

        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;

        if(damageSource.getImmediateSource() == damageSource.getTrueSource()) {
            if(damageSource.getImmediateSource() instanceof EntityPlayer) {
                removeAttackModifier((EntityLivingBase) damageSource.getImmediateSource());
            }
        }
        if(damageSource.getImmediateSource() instanceof EntityPlayer) {
            removeAttackModifier((EntityLivingBase) damageSource.getImmediateSource());
        }
        if(damageSource.getTrueSource() instanceof EntityPlayer) {
            removeAttackModifier((EntityLivingBase) damageSource.getTrueSource());
        }
    }
}
