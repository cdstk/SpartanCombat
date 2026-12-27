package spartancombat.compat.bettersurvival.client;

import com.mujmajnkraft.bettersurvival.items.ItemCustomShield;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import spartancombat.SpartanCombat;
import spartancombat.config.ConfigHandler;

public class BetterSurvivalClientHandler {

    private static boolean isSneakShielding = false;

    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public static void onMouseEvent(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if(player == null) return;
        if(!isSneakShielding) return;

        KeyBinding attack = mc.gameSettings.keyBindAttack;
        KeyBinding useItem = mc.gameSettings.keyBindUseItem;
        if(attack.getKeyCode() < 0 && event.getButton() == attack.getKeyCode() + 100 && event.isButtonstate()) {
            // RLCombat Client checks for active hand
            SpartanCombat.PROXY.playerAttackWithCurrentItem(player);
        }
        // Notifies Server of actual Right Click
        if(useItem.getKeyCode() < 0 && event.getButton() == useItem.getKeyCode() + 100 && event.isButtonstate()) {
            if (!mc.playerController.getIsHittingBlock()) {
                if (!player.isRowingBoat()) {
                    for (EnumHand enumhand : EnumHand.values()) {
                        ItemStack itemstack = player.getHeldItem(enumhand);

                        if (itemstack.getItem() instanceof ItemCustomShield) {
                            if(mc.playerController.processRightClick(player, mc.world, enumhand) == EnumActionResult.SUCCESS) {
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        isSneakShielding = false;
        if(player == null) return;
        if(!player.isSneaking()) return;
        if(ConfigHandler.compat.betterSurvival.custShieldSneak == 0.0F) return;

        // Fake Right Click, looks real on client
        if (!mc.playerController.getIsHittingBlock()) {
            if (!player.isRowingBoat()) {
                for (EnumHand enumhand : EnumHand.values()) {
                    ItemStack itemstack = player.getHeldItem(enumhand);

                    if (itemstack.getItem() instanceof ItemCustomShield) {
                        if(!player.getCooldownTracker().hasCooldown(itemstack.getItem())) {
                            EnumActionResult cancelResult = ForgeHooks.onItemRightClick(player, enumhand);
                            if (cancelResult == null) {
                                player.setActiveHand(enumhand);
                                isSneakShielding = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
}
