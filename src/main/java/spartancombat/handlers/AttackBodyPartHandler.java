package spartancombat.handlers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.Level;
import spartancombat.SpartanCombat;

public abstract class AttackBodyPartHandler {

    private static EntityPlayer lastAttackingPlayer = null;
    private static HitRegion lastHitRegion = HitRegion.MISS;

    @SubscribeEvent
    public static void onAttackEntityEvent(AttackEntityEvent event) {
        if(event.getEntityPlayer().world.isRemote) return;

        lastAttackingPlayer = null;
        lastHitRegion = HitRegion.MISS;
        lastAttackingPlayer = event.getEntityPlayer();

        Entity target = event.getTarget();

        Vec3d eyes = lastAttackingPlayer.getPositionEyes(1.0F);
        Vec3d look = lastAttackingPlayer.getLook(1.0F);
        IAttributeInstance playerReach = lastAttackingPlayer.getEntityAttribute(EntityPlayer.REACH_DISTANCE);

        Vec3d end = eyes.add(look.scale(playerReach == null ? 0 : playerReach.getAttributeValue()));
        RayTraceResult hit = target.getEntityBoundingBox().calculateIntercept(eyes, end);

        if(hit != null) {
            AxisAlignedBB aabb = target.getEntityBoundingBox();

            double hitY = hit.hitVec.y - aabb.minY;
            boolean biped = true;
            if(target.width != 0 && target.height / target.width < 2.0) {
                biped = false;
            }

            if(hitY > getPartStart(target, HitRegion.HEAD)) {
                if(biped)
                    lastHitRegion = HitRegion.HEAD;
                else {
                    if(isHeadSideHit(target, hit.hitVec))
                        lastHitRegion = HitRegion.HEAD;
                    else
                        lastHitRegion = HitRegion.BODY;
//                    double attackerYaw = Math.toRadians(lastAttackingPlayer.rotationYaw);
//                    double targetYaw = Math.toRadians(target.rotationYaw);
//                    if(Math.abs(Math.sin(attackerYaw) - Math.sin(targetYaw)) > 0.7D && Math.abs(Math.cos(attackerYaw) - Math.cos(targetYaw)) > 0.7D) {
//                        lastHitRegion = HitRegion.HEAD;
//                    }
//                    else
//                        lastHitRegion = HitRegion.BODY;
                }
            }
            else if(hitY > getPartStart(target, HitRegion.BODY)) {
                lastHitRegion = HitRegion.BODY;
            }
            else if(hitY > getPartStart(target, HitRegion.LEGS)) {
                lastHitRegion = HitRegion.LEGS;
            }
            else if (hitY > getPartStart(target, HitRegion.FEET)) {
                lastHitRegion = HitRegion.FEET;
            }
            else {
                lastHitRegion = HitRegion.UNKNOWN;
            }

//            double relativeY = (hit.hitVec.y - aabb.minY) / (aabb.maxY - aabb.minY);
//            if(relativeY > getPartStart(target, HitRegion.HEAD)) {
//                lastHitRegion = HitRegion.HEAD;
//            }
//            else if(relativeY > getPartStart(target, HitRegion.BODY)) {
//                lastHitRegion = HitRegion.BODY;
//            }
//            else if(relativeY >= 0D) {
//                lastHitRegion = HitRegion.LEGS;
//            }
//            else {
//                lastHitRegion = HitRegion.UNKNOWN;
//            }
            SpartanCombat.LOGGER.log(Level.INFO, "{} hit {}'s {}", lastAttackingPlayer.getName(), target.getName(), lastHitRegion);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onCriticalHitEvent(CriticalHitEvent event) {
//        if(CompatUtil.isRLCombatLoaded() && !RLCombatCompat.isCriticalHitEventStrong(event)) return;
        EntityLivingBase attacker = event.getEntityLiving();
        if(attacker == null) return;
        if(attacker.world.isRemote) return;
        if(attacker != lastAttackingPlayer) return;
//        ItemStack stack = attacker.getHeldItemMainhand();
//        if(CompatUtil.isRLCombatLoaded()) stack = RLCombatCompat.getCriticalHitEventStack(event, attacker);
//        if(stack.isEmpty()) return;
        if(event.getResult() == Event.Result.DENY) return;
        if(event.getResult() == Event.Result.ALLOW || (event.isVanillaCritical() && event.getResult() == Event.Result.DEFAULT)) {
            float crit = event.getDamageModifier();
            switch (lastHitRegion) {
                case BODY: crit *= 3.0F;
            }
            event.setDamageModifier(Math.max(1.5F, crit));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurtEvent(LivingHurtEvent event) {
        if(event.getAmount() <= 0.0F) return;
        EntityLivingBase attacker = (EntityLivingBase)event.getSource().getTrueSource();
        if(attacker == null) return;
        if(attacker.world.isRemote) return;
        if(attacker != lastAttackingPlayer) {
            return;
        }

        EntityLivingBase victim = event.getEntityLiving();
        if(victim == null) return;
//        ItemStack stack = attacker.getHeldItemMainhand();
//        if(stack.isEmpty()) return;

//        if(CompatUtil.isRLCombatLoaded() && attacker.getRNG().nextFloat() > RLCombatCompat.getAttackEntityFromStrength()) return;

        float damage = event.getAmount();
        switch (lastHitRegion) {
            case HEAD: damage *= 3.0F;
        }
        event.setAmount(damage);

        lastAttackingPlayer = null;
        lastHitRegion = HitRegion.MISS;
    }

    public static double getPartStart(Entity target, HitRegion desired) {
        switch (desired) {
            // Based on First Aid mod Player Portions
            case HEAD:
                // 75% - 100% (25%)
                return target.height * (3D / 4D);
            case BODY:
                // 40% - 75% (35%)
                return target.height * (2D / 5D);
            case LEGS:
                // 20% - 40% (20%)
                return target.height / 5D;
            case FEET:
                // 0% - 20% (20%)
                return 0D;
        }
//        if(target.width == 0 || target.height / target.width >= 2.0) {
//            switch (desired) {
//                case HEAD:
//                    return target.height - (1.5D * (target.height - target.getEyeHeight()));
//                case BODY:
//                    return (target.height / 2D) - (0.0D * (target.height - target.getEyeHeight()));
//                case LEGS:
//                    return 0D + (1.5D * (target.height - target.getEyeHeight()));
//                case FEET:
//                    return 0D;
//            }
//        }
//        else {
//            switch (desired) {
//                case HEAD:
//                    return target.height * (3D / 4D);
//                case BODY:
//                    return target.height / 2D;
//                case LEGS:
//                    return target.height / 4D;
//                case FEET:
//                    return 0D;
//            }
//        }
        return -1D;
    }

    public static double getPartEnd(Entity target, HitRegion desired) {
        switch (desired) {
            case HEAD: return target.height;
            case BODY: return getPartStart(target, HitRegion.HEAD);
            case LEGS: return getPartStart(target, HitRegion.BODY);
            case FEET: return getPartStart(target, HitRegion.LEGS);
        }
        return -1D;
    }

    public enum HitRegion {
        HEAD,
        BODY,
        LEGS,
        FEET,
        MISS,
        UNKNOWN
    }

    public static boolean isHeadSideHit(Entity target, Vec3d hitPos)
    {
        AxisAlignedBB bb = target.getEntityBoundingBox();

        Vec3d center = new Vec3d(
                (bb.minX + bb.maxX) * 0.5,
                (bb.minY + bb.maxY) * 0.5,
                (bb.minZ + bb.maxZ) * 0.5
        );

        Vec3d forward = target.getLookVec();
//        Vec3d forward = target.getLook(1F);
        forward = new Vec3d(forward.x, 0, forward.z).normalize();

        Vec3d toHit = hitPos.subtract(center);

        double forwardDistance = toHit.dotProduct(forward);

        double headThreshold = target.width * 0.15;

        return forwardDistance > headThreshold;
    }
}
