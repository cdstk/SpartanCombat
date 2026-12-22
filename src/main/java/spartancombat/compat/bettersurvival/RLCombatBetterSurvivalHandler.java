package spartancombat.compat.bettersurvival;

import bettercombat.mod.event.RLCombatModifyDamageEvent;
import bettercombat.mod.event.RLCombatSweepEvent;
import com.mujmajnkraft.bettersurvival.BetterSurvival;
import com.mujmajnkraft.bettersurvival.integration.InFCompat;
import com.mujmajnkraft.bettersurvival.items.ItemCustomWeapon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.api.SpartanCombatAPI;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.config.ConfigHandler;

public class RLCombatBetterSurvivalHandler {

    private static boolean doBattleAxeCleave = false;
    private static DamageSource battleAxeCleaveSource = null;

    @SubscribeEvent
    public static void onRLCombatModifyDamagePost(RLCombatModifyDamageEvent.Post event) {
        EntityLivingBase player = event.getEntityPlayer();
        Entity target = event.getTarget();
        ItemStack stack = player.getHeldItem(event.getOffhand() ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);

        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        doBattleAxeCleave = attribute != null && attribute.getModifier(SpartanCombatAPI.getBSAxeCleaveUUID()) != null;

        if(ConfigHandler.compat.betterSurvival.assassinateTrait) {
            float backstab = BetterSurvivalUtil.getBackstabMultiplier(player, target, stack);
            if(backstab > 1F) {
                event.setDamageModifier(event.getDamageModifier() + (event.getBaseDamage() * backstab));
            }
        }

        if(ConfigHandler.compat.betterSurvival.comboTrait) {
            float combo = BetterSurvivalUtil.getComboMultiplier(player);
            if(combo > 0F) {
                event.setDamageModifier(event.getDamageModifier() + (event.getBaseDamage() * combo));
            }
        }

        if(target instanceof EntityLivingBase) {
            EntityLivingBase victim = (EntityLivingBase) target;
            if(event.getCooledStrength() > 0.9) {
                if(ConfigHandler.compat.betterSurvival.bashTrait) {
                    BetterSurvivalUtil.onBashHit(player, victim, stack);
                }
                if(ConfigHandler.compat.betterSurvival.disarmTrait) {
                    if(!doBattleAxeCleave) {
                        if(BetterSurvivalUtil.onDisarmHit(player, victim, stack)) {
                            BetterSurvivalUtil.applyDisarmBleed(victim);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRLCombatSweep(RLCombatSweepEvent event) {
        EntityPlayer player = event.getEntityPlayer();

        battleAxeCleaveSource = null;
        if(doBattleAxeCleave) {
            if(event.getTargetEntity() instanceof EntityLivingBase) {
                EntityLivingBase victim = (EntityLivingBase) event.getTargetEntity();
                if(BetterSurvivalUtil.applyDisarmEquipment(player, victim, false) == null)
                    BetterSurvivalUtil.applyCleaveBleed(victim);
            }

            battleAxeCleaveSource = event.getSweepingDamageSource();
            event.setDoSweep(true);
            if(event.getSweepModifier() < 1.0F) {
                // 1.0 Point of Damage
                event.setSweepModifier((event.getBaseDamage() - 1.0F) / event.getBaseDamage());
            }

            Vec3d config = ConfigHandler.compat.betterSurvival.battleAxeCleave;
            event.setSweepingAABB(event.getSweepingAABB().grow(config.y, config.z, config.y));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurtHighest(LivingHurtEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if(event.getAmount() <= 0.0F) return;
        if(victim.world.isRemote) return;
        if(battleAxeCleaveSource == null) return;

        if(event.getSource() == battleAxeCleaveSource && event.getSource().getImmediateSource() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.getSource().getImmediateSource();
            ItemStack weapon = attacker.getHeldItemMainhand();
            if(weapon.getItem() instanceof ItemCustomWeapon) {
                if(ConfigHandler.compat.betterSurvival.battleAxeCleaveIaFEffects && BetterSurvival.isIafLoaded) {
                    // Apply effects, damage already added
                    InFCompat.getMaterialModifier(weapon, victim, attacker);
                }
            }
            if(BetterSurvivalUtil.applyDisarmEquipment(attacker, victim, true) == null)
                BetterSurvivalUtil.applyCleaveBleed(victim);
        }
    }
}
