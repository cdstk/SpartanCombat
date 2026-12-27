package spartancombat.wrapper;

import com.mujmajnkraft.bettersurvival.config.ForgeConfigHandler;
import com.mujmajnkraft.bettersurvival.items.ItemCustomShield;
import net.minecraft.item.Item;

public class BetterSurvivalWrapper {

    public static int getPotionDivisor() { return ForgeConfigHandler.potions.potionDivisor; }

    public static boolean isCustomShield(Item item) {
        return item instanceof ItemCustomShield;
    }
}
