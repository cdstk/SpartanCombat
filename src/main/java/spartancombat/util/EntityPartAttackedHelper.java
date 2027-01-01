package spartancombat.util;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import spartancombat.SpartanCombat;
import spartancombat.config.ConfigHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;

// Based on https://github.com/ichttt/FirstAid/blob/master/src/main/java/ichttt/mods/firstaid/common/util/PlayerSizeHelper.java
public class EntityPartAttackedHelper {

    private static final Map<EntityEquipmentSlot, double[]> NORMAL_BOXES = Maps.newLinkedHashMap(ImmutableMap.<EntityEquipmentSlot, double[]>builder()
            .put(EntityEquipmentSlot.FEET, new double[]{0D, 0D, 0D, 1D, 0.15D, 1D})
            .put(EntityEquipmentSlot.LEGS, new double[]{0D, 0.15D, 0D, 1D, 0.45D, 1D})
            .put(EntityEquipmentSlot.CHEST, new double[]{0D, 0.45D, 0D, 1D, 0.8D, 1D})
            .put(EntityEquipmentSlot.HEAD, new double[]{0D, 0.8D, 0D, 1D, 1D, 1D})
            .build());
    private static final Map<EntityEquipmentSlot, double[]> SNEAKING_BOXES = Maps.newLinkedHashMap(ImmutableMap.<EntityEquipmentSlot, double[]>builder()
            .put(EntityEquipmentSlot.FEET, new double[]{0D, 0D, 0D, 1D, 0.15D, 1D})
            .put(EntityEquipmentSlot.LEGS, new double[]{0D, 0.15D, 0D, 1D, 0.4D, 1D})
            .put(EntityEquipmentSlot.CHEST, new double[]{0D, 0.4D, 0D, 1D, 0.75D, 1D})
            .put(EntityEquipmentSlot.HEAD, new double[]{0D, 0.75D, 0D, 1D, 1D, 1D})
            .build());

    public static AxisAlignedBB scaleAABB(AxisAlignedBB original, double[] scaling) {
        double sizeX = original.maxX - original.minX;
        double sizeY = original.maxY - original.minY;
        double sizeZ = original.maxZ - original.minZ;
        double newMinX = original.minX + (sizeX * scaling[0]);
        double newMinY = original.minY + (sizeY * scaling[1]);
        double newMinZ = original.minZ + (sizeZ * scaling[2]);
        double newMaxX = original.minX + (sizeX * scaling[3]);
        double newMaxY = original.minY + (sizeY * scaling[4]);
        double newMaxZ = original.minZ + (sizeZ * scaling[5]);
        return new AxisAlignedBB(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ);
    }

    @Nonnull
    public static Map<EntityEquipmentSlot, double[]> getBoxes(Entity entity) {
        return entity.isSneaking() ? SNEAKING_BOXES : NORMAL_BOXES;
    }

    public static double getBoundingBoxDistance(AxisAlignedBB a, AxisAlignedBB b) {
        return Math.sqrt(getBoundingBoxDistanceSq(a, b));
    }

    public static double getBoundingBoxDistanceSq(AxisAlignedBB a, AxisAlignedBB b) {
        double dx = axisGap(a.minX, a.maxX, b.minX, b.maxX);
        double dy = axisGap(a.minY, a.maxY, b.minY, b.maxY);
        double dz = axisGap(a.minZ, a.maxZ, b.minZ, b.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }

    private static double axisGap(double minA, double maxA, double minB, double maxB) {
        if (maxA < minB) {
            return minB - maxA;
        }
        if (maxB < minA) {
            return minA - maxB;
        }
        return 0.0;
    }

    @Nullable
    public static EntityEquipmentSlot getSlotTypeForAnyHit(DamageSource damageSource, @Nonnull Entity target) {
        if(damageSource.isExplosion()) return null; // Can't calc from DamageSource

        // TODO Look into if this is useful, currently only looks to save 1 vector
//        if(damageSource.getDamageLocation() != null) {
//
//        }

        // Definitely Projectile
        if(damageSource.getImmediateSource() instanceof IProjectile
                || damageSource.getTrueSource() instanceof IProjectile
                || damageSource.isProjectile())
        {
            Entity projectile = damageSource.getImmediateSource();
            if(projectile == null)
                projectile = damageSource.getTrueSource();

            if(projectile != null)
                return getSlotTypeForProjectileHit(projectile, target);
            else if (ConfigHandler.debug.bodyPartLog) {
                SpartanCombat.LOGGER.debug("Incoming Damage is projectile without an entity: {} -> {}", damageSource, target);
            }
        }

        // Definitely Indirect
        if(damageSource instanceof EntityDamageSourceIndirect) {
            Entity indirect = damageSource.getImmediateSource();

            // Evoker Fang
            if(indirect != null && indirect != damageSource.getTrueSource())
                return getSlotTypeForProjectileHit(indirect, target);
            // Guardian
            if(!(damageSource.getTrueSource() instanceof EntityLivingBase))
                return getSlotTypeForHitScan(damageSource.getTrueSource(), target);
            // Probably Projectile
            else if(damageSource.getTrueSource() != null)
                return getSlotTypeForProjectileHit(damageSource.getTrueSource(), target);
            else if (ConfigHandler.debug.bodyPartLog) {
                SpartanCombat.LOGGER.debug("Incoming Damage is indirect without an entity: {} -> {}", damageSource, target);
            }
        }

        // Likely Player
        if("player".equals(damageSource.getDamageType()) && damageSource.getClass().equals(EntityDamageSource.class)) {
            Entity player = damageSource.getImmediateSource();
            if(player == null) player = damageSource.getTrueSource();

            // Probably Melee
            if(player instanceof EntityPlayer) {
                if(player != target) {
                    // Check for left click, then assume Sweeping
                    EntityEquipmentSlot hitScanSlot = getSlotTypeForHitScan(player, target);
                    return hitScanSlot != null ? hitScanSlot : getSlotTypeForMeleeHit(player, target);
                }
                else
                    return getSlotTypeForProjectileHit(player, target);
            }
            if(player != null)
                return getSlotTypeForMeleeHit(player, target);
        }

        // Likely melee
        // Quick check that catches Iron Golem (not mob), Slime (no AI task), and Lycanites (Fails both conditions) unlike First Aid
        if("mob".equals(damageSource.getDamageType()) && damageSource.getClass().equals(EntityDamageSource.class)) {
            Entity attacker = damageSource.getImmediateSource();
            if(!(attacker instanceof EntityLivingBase)) attacker = damageSource.getTrueSource();

            if(attacker instanceof EntityLiving) {
                if(((EntityLiving) attacker).getAttackTarget() == target)
                    return getSlotTypeForMeleeHit(attacker, target);
                else
                    return getSlotTypeForProjectileHit(attacker, target);
            }
            else if(attacker != null)
                return getSlotTypeForMeleeHit(attacker, target);
        }

        return null;
    }

    @Nullable
    public static EntityEquipmentSlot getSlotTypeForProjectileHit(Entity projectile, Entity target) {
        Map<EntityEquipmentSlot, double[]> toUse = getBoxes(target);
        Vec3d oldPosition = new Vec3d(projectile.posX, projectile.posY, projectile.posZ);
        Vec3d newPosition = new Vec3d(projectile.posX + projectile.motionX, projectile.posY + projectile.motionY, projectile.posZ + projectile.motionZ);

        // See ProjectileHelper.getEntityHitResult
        float[] inflationSteps = new float[] {0.01F, 0.1F, 0.2F, 0.3F};
        for (float inflation : inflationSteps) {
            EntityEquipmentSlot bestSlot = null;
            double bestValue = Double.MAX_VALUE;
            for (Map.Entry<EntityEquipmentSlot, double[]> entry : toUse.entrySet()) {
                AxisAlignedBB axisalignedbb = EntityPartAttackedHelper.scaleAABB(target.getEntityBoundingBox(), entry.getValue()).grow(inflation);
                RayTraceResult rtr = axisalignedbb.calculateIntercept(oldPosition, newPosition);
                if (rtr != null) {
                    double d1 = oldPosition.squareDistanceTo(rtr.hitVec);
                    double d2 = 0D;//newPosition.distanceToSqr(optional.get());
                    if ((d1 + d2) < bestValue) {
                        bestSlot = entry.getKey();
                        bestValue = d1 + d2;
                    }
                }
            }
            if (bestSlot != null) {
                if (ConfigHandler.debug.bodyPartLog) {
                    SpartanCombat.LOGGER.debug("getSlotTypeForProjectileHit: Inflation: {} best slot: {}", inflation, bestSlot);
                }
                return bestSlot;
            }
        }
        if (ConfigHandler.debug.bodyPartLog) {
            SpartanCombat.LOGGER.debug("getSlotTypeForProjectileHit: Not found!");
        }
        return null;
    }

    @Nullable
    public static EntityEquipmentSlot getSlotTypeForHitScan(Entity attacker, Entity target) {
        Map<EntityEquipmentSlot, double[]> toUse = getBoxes(target);

        Vec3d startVec;
        Vec3d endVec;

        // Check a HitScan interaction based on Attacker's Line of Sight
        if (attacker instanceof EntityLivingBase) {
            startVec = attacker.getPositionEyes(1.0F);

            // Calculate distance to target + buffer to ensure the ray passes completely through the hitbox
            double distance = startVec.distanceTo(target.getPositionEyes(1.0F)) + MathHelper.sqrt(target.width * target.width + target.height * target.height);

            Vec3d lookVec = attacker.getLook(1.0F);
            endVec = startVec.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);
        } else {
            // Standard projectile behavior (Arrows, Fireballs, etc.)
            startVec = new Vec3d(attacker.posX, attacker.posY, attacker.posZ);
            endVec = new Vec3d(attacker.posX + attacker.motionX, attacker.posY + attacker.motionY, attacker.posZ + attacker.motionZ);
        }

        // See ProjectileHelper.getEntityHitResult
        float[] inflationSteps = new float[] {0.01F, 0.1F, 0.2F, 0.3F};
        for (float inflation : inflationSteps) {
            EntityEquipmentSlot bestSlot = null;
            double bestValue = Double.MAX_VALUE;
            for (Map.Entry<EntityEquipmentSlot, double[]> entry : toUse.entrySet()) {
                AxisAlignedBB axisalignedbb = EntityPartAttackedHelper.scaleAABB(target.getEntityBoundingBox(), entry.getValue()).grow(inflation);
                RayTraceResult rtr = axisalignedbb.calculateIntercept(startVec, endVec);
                if (rtr != null) {
                    double d1 = startVec.squareDistanceTo(rtr.hitVec);
                    if (d1 < bestValue) {
                        bestSlot = entry.getKey();
                        bestValue = d1;
                    }
                }
            }
            if (bestSlot != null) {
                if (ConfigHandler.debug.bodyPartLog) {
                    SpartanCombat.LOGGER.debug("getSlotTypeForHitScan: Inflation: {} best slot: {}", inflation, bestSlot);
                }
                return bestSlot;
            }
        }
        if (ConfigHandler.debug.bodyPartLog) {
            SpartanCombat.LOGGER.debug("getSlotTypeForHitScan: Not found!");
        }
        return null;
    }

    @Nullable
    public static EntityEquipmentSlot getSlotTypeForMeleeHit(Entity attacker, Entity target) {
        Map<EntityEquipmentSlot, double[]> boxes = EntityPartAttackedHelper.getBoxes(target);
        if (!boxes.isEmpty()) {
            AxisAlignedBB modAABB = attacker.getEntityBoundingBox().grow(attacker.width * 2F + target.width, 0, attacker.width * 2F + target.width);

            Vec3d mobEyes = attacker.getPositionEyes(1.0F);
            EntityEquipmentSlot bestSlot = null;
            double bestValue = Double.MAX_VALUE;

            for (Map.Entry<EntityEquipmentSlot, double[]> entry : boxes.entrySet()) {
                AxisAlignedBB partAABB = EntityPartAttackedHelper.scaleAABB(target.getEntityBoundingBox(), entry.getValue());
                if (modAABB.intersects(partAABB)) {
                    EntityEquipmentSlot slot = entry.getKey();

                    // Measure squared distance from the mob's eye level to the center of the intersecting body part
                    double d1 = mobEyes.squareDistanceTo(partAABB.getCenter());
                    if (d1 < bestValue) {
                        bestSlot = slot;
                        bestValue = d1;
                    }
                }
            }

            if (ConfigHandler.debug.bodyPartLog) {
                SpartanCombat.LOGGER.debug("getSlotTypeForMeleeHit: Has distribution with {}", bestSlot);
            }

            if(bestSlot != null)
                return bestSlot;
            else if(target.posY > attacker.posY && (target.posY - attacker.posY) < attacker.width * 2F) {
                // HACK: y is at the bottom of the aabb of mobs, so the range of mobs to your feet is larger than the range of them to your head
                if (ConfigHandler.debug.bodyPartLog) {
                    SpartanCombat.LOGGER.debug("Hack adding feet");
                }
                return EntityEquipmentSlot.FEET;
            }
        }
        return null;
    }
}
