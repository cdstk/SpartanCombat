package spartancombat.handlers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.config.ConfigHandler;
import spartancombat.util.EntityPartAttackedHelper;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

// Mixinless passing of data across cancellable events with some protection to nested attacks, Mixins would simplify this.
/** Currently internal use only, I don't see a need for API yet **/
public abstract class AttackBodyPartHandler {

    private static final Map<EntityPlayer, EntityEquipmentSlot> playerLastHitSlot = new HashMap<>();
    private static final Map<DamageSource, HitStage> lastHitStage = new HashMap<>();

    private static class HitStage {
        public final EntityEquipmentSlot hitSlot;
        int stage = 0;
        HitStage(EntityEquipmentSlot slot) {
            this.hitSlot = slot;
        }
        void nextStage() { this.stage++; }

        Stage getStage() {
            if(this.stage < Stage.values().length)
                return Stage.values()[this.stage];
            return null;
        }
    }

    private enum Stage {
        LivingAttackEvent,
        LivingHurtEvent,
        LivingDamageEvent
    }

    @Nullable
    public static EntityEquipmentSlot getClickedSlot(EntityPlayer player) {
        return playerLastHitSlot.get(player);
    }

    @Nullable
    public static EntityEquipmentSlot getDamagedSlot(DamageSource source, LivingEvent event) {
        HitStage hitStage = lastHitStage.get(source);
        if(hitStage != null) {
            Stage stage = hitStage.getStage();
            if(stage != null) {
                if(stage == Stage.LivingAttackEvent && event instanceof LivingAttackEvent) return hitStage.hitSlot;
                if(stage == Stage.LivingHurtEvent && event instanceof LivingHurtEvent) return hitStage.hitSlot;
                if(stage == Stage.LivingDamageEvent && event instanceof LivingDamageEvent) return hitStage.hitSlot;
            }
        }
        return null;
    }

    /**
     * START Player Raytrace Clicks
     */

    /** Assumes Left Click, raytrace body part hit **/
    @SubscribeEvent
    public static void onPlayerAttackEntity(AttackEntityEvent event) {
        EntityPlayer attacker = event.getEntityPlayer();
        if(attacker.world.isRemote) return;

        Entity target = event.getTarget();
        playerLastHitSlot.put(attacker, EntityPartAttackedHelper.getSlotTypeForHitScan(attacker, target));
    }
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onPlayerAttackEntityLowest(AttackEntityEvent event) {
        if(event.isCanceled()) playerLastHitSlot.remove(event.getEntityPlayer());
    }

    /** Pass Left Click to General or Clear **/
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onCriticalHitLowest(CriticalHitEvent event) {
        if(event.isCanceled()) playerLastHitSlot.remove(event.getEntityPlayer());
    }
    /**
     * END Player Raytrace Clicks
     */

    /**
     * START General Damage
     */

    /** Passes Left Click results to General results **/
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttackHighest(LivingAttackEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;

        EntityEquipmentSlot slot;
        DamageSource damageSource = event.getSource();
        if(damageSource.getImmediateSource() instanceof EntityPlayer) {
            slot = playerLastHitSlot.get((EntityPlayer) damageSource.getImmediateSource());
            if(slot != null) {
                lastHitStage.put(damageSource, new HitStage(slot));
            }
        }

        if(damageSource.getTrueSource() instanceof EntityPlayer) {
            slot = playerLastHitSlot.get((EntityPlayer) damageSource.getTrueSource());
            if(slot != null) {
                lastHitStage.put(damageSource, new HitStage(slot));
            }
        }

        playerLastHitSlot.clear();
    }

    /** Create General Result and init stage flag, clear if canceled **/
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onLivingAttackLowest(LivingAttackEvent event) {
        DamageSource damageSource = event.getSource();
        if(event.isCanceled()) {
            lastHitStage.remove(damageSource);
            return;
        }

        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;

        if(ConfigHandler.bodyPart.playersOnly) {
            boolean playerInvolved = victim instanceof EntityPlayer
                    || damageSource.getImmediateSource() instanceof EntityPlayer
                    || damageSource.getTrueSource() instanceof EntityPlayer;
            if(!playerInvolved) return;
        }

        if(!lastHitStage.containsKey(damageSource)) {
            lastHitStage.put(damageSource, new HitStage(EntityPartAttackedHelper.getSlotTypeForAnyHit(damageSource, victim)));
        }

        if(lastHitStage.containsKey(damageSource)) {
            lastHitStage.get(damageSource).nextStage();
        }
    }

    /** Update General Result, clear if canceled **/
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onLivingHurtLowest(LivingHurtEvent event) {
        DamageSource damageSource = event.getSource();
        if(event.isCanceled() || event.getAmount() <= 0.0F) {
            lastHitStage.remove(damageSource);
            return;
        }

        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;
        if(!lastHitStage.containsKey(damageSource)) return;

        HitStage hitStage = lastHitStage.get(damageSource);
        if(hitStage.getStage() != Stage.LivingHurtEvent) return;

        hitStage.nextStage();
    }

    /** Clear General Result, done processing **/
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onLivingDamageLowest(LivingDamageEvent event) {
        lastHitStage.remove(event.getSource());
    }
    /**
     * END General Damage, Death is separate cause is not always a part of the chain
     */
}
