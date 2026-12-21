package spartancombat.compat.bettersurvival;

import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.INunchakuCombo;
import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.NunchakuComboProvider;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import spartancombat.compat.BetterSurvivalUtil;
import spartancombat.compat.ModLoadedUtil;
import spartancombat.config.ConfigHandler;

public class BetterSurvivalHandler {

    private static boolean bleedIgnoreImmunity = false;
    public static void setBleedIgnoreImmunity(boolean ignore) { bleedIgnoreImmunity = ignore; }
    public static boolean getBleedIgnoreImmunity() { return bleedIgnoreImmunity; }

    @SubscribeEvent
    public static void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if(entity.world.isRemote) return;
        if(event.getResult() != Event.Result.DEFAULT) return;
        if(!getBleedIgnoreImmunity()) return;

        if(ConfigHandler.compat.betterSurvival.disarmBleed.id.equals(event.getPotionEffect().getPotion().getRegistryName())) {
            setBleedIgnoreImmunity(false);
            event.setResult(Event.Result.ALLOW);
        }
    }

    // RLMixins overwrites but I only need this piece
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if(entity.getHeldItemMainhand().getItem() instanceof ItemNunchaku) return;

        INunchakuCombo combo = entity.getCapability(NunchakuComboProvider.NUNCHAKUCOMBO_CAP, null);
        if(combo != null) {
            if(combo.getComboTime() > 0 || combo.getComboPower() > 0) {
                combo.countDown();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if(player.world.isRemote) return;
        if(!ConfigHandler.compat.betterSurvival.comboTrait) return;
        boolean isStrong = player.getCooledAttackStrength(0.5F) > 0.9F;

        if(isStrong)
            BetterSurvivalUtil.onComboAttack(player, player.getHeldItemMainhand());
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if(event.getAmount() <= 0.0F) return;

        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;

        if(event.getSource().getImmediateSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) event.getSource().getImmediateSource();
            ItemStack itemStack = attacker.getHeldItemMainhand();
            boolean isStrong;
            if(attacker instanceof EntityPlayer) {
                if(ModLoadedUtil.rlCombat.isLoaded()) return;
                isStrong = ((EntityPlayer) attacker).getCooledAttackStrength(0.5F) > 0.9F;
            }
            else if(ConfigHandler.compat.betterSurvival.weaponTraitMobs) {
                isStrong = true;
            }
            else {
                return;
            }

            if(ConfigHandler.compat.betterSurvival.assassinateTrait) {
                float backstab = BetterSurvivalUtil.getBackstabMultiplier(attacker, victim, itemStack);
                if(backstab > 1F) {
                    event.setAmount(event.getAmount() * backstab);
                }
            }

            if(ConfigHandler.compat.betterSurvival.comboTrait) {
                float combo = BetterSurvivalUtil.getComboMultiplier(attacker);
                if(combo > 0F) {
                    event.setAmount(event.getAmount() * (1.0F + combo));
                }
            }

            if(isStrong) {
                if(ConfigHandler.compat.betterSurvival.bashTrait) {
                    BetterSurvivalUtil.onBashHit(attacker, victim, itemStack);
                }
                if(ConfigHandler.compat.betterSurvival.disarmTrait) {
                    if(BetterSurvivalUtil.onDisarmHit(attacker, victim, itemStack)) {
                        BetterSurvivalUtil.applyDisarmBleed(victim);
                    }
                }
            }
        }
    }
}
