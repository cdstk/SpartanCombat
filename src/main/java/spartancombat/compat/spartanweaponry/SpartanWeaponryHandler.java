package spartancombat.compat.spartanweaponry;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.compat.RLCombatUtil;
import spartancombat.compat.SpartanWeaponryUtil;
import spartancombat.config.ConfigHandler;
import spartancombat.config.data.SpartanBodyCritEntry;
import spartancombat.handlers.AttackBodyPartHandler;

import java.util.UUID;

public class SpartanWeaponryHandler {

    // Attribute Modifier is set after right click attack, it should be cleared after
    public static final UUID TWO_HANDED_CHARGE_DMG = UUID.fromString("a4334616-138a-4e1d-84ac-50ee968f5195");

    // Clear Charge Attack Modifier
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onPlayerAttackEntityLowest(AttackEntityEvent event) {
        if(event.isCanceled()) removeChargeModifier(event.getEntityPlayer());
    }

    // Clear Charge Attack Modifier
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onLivingAttackHighest(LivingAttackEvent event) {
        DamageSource damageSource = event.getSource();

        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;

        if(damageSource.getImmediateSource() == damageSource.getTrueSource()) {
            if(damageSource.getImmediateSource() instanceof EntityPlayer) {
                removeChargeModifier((EntityLivingBase) damageSource.getImmediateSource());
            }
        }
        if(damageSource.getImmediateSource() instanceof EntityPlayer) {
            removeChargeModifier((EntityLivingBase) damageSource.getImmediateSource());
        }
        if(damageSource.getTrueSource() instanceof EntityPlayer) {
            removeChargeModifier((EntityLivingBase) damageSource.getTrueSource());
        }
    }

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        EntityPlayer attacker = event.getEntityPlayer();
        if(attacker.world.isRemote) return;
        if(event.getResult() != Event.Result.DEFAULT) return;

        EntityPlayer player = event.getEntityPlayer();
        if(ModLoadedUtil.rlCombat.isLoaded() && !RLCombatUtil.isWithinJumpCritRange(player, event.getTarget())) return;
        ItemStack itemStack = player.getHeldItemMainhand();

        for(SpartanBodyCritEntry config : ConfigHandler.compat.spartanWeaponry.bodyPartCriticalProps) {
            if(SpartanWeaponryUtil.getFirstWeaponPropertyWithType(itemStack, config.type) != null) {
                EntityEquipmentSlot slotHit = AttackBodyPartHandler.getClickedSlot(player);
                if(slotHit != null) {
                    if(config.slots.contains(slotHit)) {
                        if(event.getDamageModifier() < 1.5F) event.setDamageModifier(1.5F);
                        event.setResult(Event.Result.ALLOW);
                        return;
                    }
                }
            }
        }
    }

    private static void removeChargeModifier(EntityLivingBase entity) {
        IAttributeInstance atkDmg = entity.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if(atkDmg != null) {
            atkDmg.removeModifier(TWO_HANDED_CHARGE_DMG);
        }
    }
}
