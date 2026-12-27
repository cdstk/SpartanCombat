package spartancombat.compat.bettersurvival;

import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.INunchakuCombo;
import com.mujmajnkraft.bettersurvival.capabilities.nunchakucombo.NunchakuComboProvider;
import com.mujmajnkraft.bettersurvival.items.ItemNunchaku;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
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
import spartancombat.mixininterface.IDamageSource_PenetrationPairMixin;
import spartancombat.mixininterface.IEntityLivingBase_HurtResistantMixin;
import spartancombat.util.DamageSources;
import spartancombat.util.damagesource.PenetrationDamageSource;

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
    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();

        if(entity instanceof EntityPlayer) {
            if(ConfigHandler.compat.betterSurvival.comboTrait) {
                if(!(entity.getHeldItemMainhand().getItem() instanceof ItemNunchaku)) {
                    INunchakuCombo combo = entity.getCapability(NunchakuComboProvider.NUNCHAKUCOMBO_CAP, null);
                    if(combo != null) {
                        if(combo.getComboTime() > 0 || combo.getComboPower() > 0) {
                            combo.countDown();
                        }
                    }
                }
            }

            // I would rather use LivingEntityUseItemEvent.Start but have to consider the RLMixins overwrite
            ItemStack activeStack = entity.getActiveItemStack();
            if(activeStack.getItem() instanceof ItemShield || activeStack.getItem().isShield(activeStack, entity)) {
                BetterSurvivalUtil.applyActiveShieldAttributes(entity);
            }
        }

        // TODO PR RLMixins, the original and overwrite isn't removing the right attributes
    }

    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if(entity.world.isRemote) return;
        ItemStack itemStack = event.getFrom();
        Item item = itemStack.getItem();

        if(item instanceof ItemShield || item.isShield(itemStack, entity)) {
            BetterSurvivalUtil.removeActiveShieldModifiers(entity);
        }
    }

//    @SubscribeEvent
//    public static void onLivingEntityUseItemStart(LivingEntityUseItemEvent.Start event) {
//        EntityLivingBase entity = event.getEntityLiving();
//        if(entity.world.isRemote) return;
//        ItemStack itemStack = event.getItem();
//        Item item = itemStack.getItem();
//
//        if(item instanceof ItemShield || item.isShield(itemStack, entity)) {
//            BetterSurvivalUtil.applyActiveShieldAttributes(entity);
//        }
//    }

    @SubscribeEvent
    public static void onLivingEntityUseItemStop(LivingEntityUseItemEvent.Stop event) {
        EntityLivingBase entity = event.getEntityLiving();
        if(entity.world.isRemote) return;
        ItemStack itemStack = event.getItem();
        Item item = itemStack.getItem();

        if(item instanceof ItemShield || item.isShield(itemStack, entity)) {
            BetterSurvivalUtil.removeActiveShieldModifiers(entity);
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

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingAttackHigh(LivingAttackEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;
        DamageSource source = event.getSource();

        // Penetration: More injects compared to spartan/sme piercing but intended to keep original quirks
        if(ConfigHandler.compat.betterSurvivalMixinPenetration && !(source instanceof PenetrationDamageSource)) {
            if(source.getImmediateSource() instanceof EntityLivingBase) {
                EntityLivingBase attacker = (EntityLivingBase) source.getImmediateSource();
                float penetration = BetterSurvivalUtil.getPenetrationAmount(attacker);

                if(penetration > 0.0F && victim instanceof IEntityLivingBase_HurtResistantMixin) {
                    if(source instanceof IDamageSource_PenetrationPairMixin) {
                        IEntityLivingBase_HurtResistantMixin iFrames = (IEntityLivingBase_HurtResistantMixin) victim;
                        IDamageSource_PenetrationPairMixin pairedSource = (IDamageSource_PenetrationPairMixin) source;
                        // Ignores Armor, is Magic, and Indirect like Vanilla
                        DamageSource penetrationSource = DamageSources.causePenetrationDamage(source.getDamageType(), attacker, attacker, penetration);

                        // Pair for After Armor Comparison
                        pairedSource.spartanCombat$setPenetrationDamageSource((PenetrationDamageSource) penetrationSource);
                        int hurtResistantBefore = victim.hurtResistantTime;
                        float lastDamageBefore = iFrames.spartanCombat$getLastDamage();
                        victim.hurtResistantTime = 0;
                        // Preemptive attack that will be canceled but saves final damage
                        victim.attackEntityFrom(penetrationSource, event.getAmount());

                        victim.hurtResistantTime = hurtResistantBefore;
                        iFrames.spartanCombat$setLastDamage(lastDamageBefore);
                    }
                }
            }
        }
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

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if(event.getAmount() <= 0.0F) return;
        EntityLivingBase victim = event.getEntityLiving();
        if(victim.world.isRemote) return;
        DamageSource source = event.getSource();

        // Penetration
        if(source instanceof PenetrationDamageSource) {
            PenetrationDamageSource penetration = (PenetrationDamageSource) source;
            penetration.setFinalDamage(event.getAmount());
            // Send damage total to pair member, nullify this preemptive attack
            event.setAmount(0F);
            event.setCanceled(true);
        }
        // Total paired member's portions
        else if(source instanceof IDamageSource_PenetrationPairMixin) {
            if(((IDamageSource_PenetrationPairMixin) source).spartanCombat$getPenetrationDamageSource() != null) {
                PenetrationDamageSource penetration = ((IDamageSource_PenetrationPairMixin) source).spartanCombat$getPenetrationDamageSource();

                event.setAmount(event.getAmount() * (1.0F - penetration.getPiercingRatio()));
                event.setAmount(event.getAmount() + (penetration.getPiercingRatio() * penetration.getFinalDamage()));
            }
        }
    }
}
