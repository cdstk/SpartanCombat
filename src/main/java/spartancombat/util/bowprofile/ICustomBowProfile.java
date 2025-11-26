package spartancombat.util.bowprofile;

import net.minecraft.item.Item;

public interface ICustomBowProfile {

    boolean matches(Item item);

    float getArrowDamageBonus();
    float getVelocity();
    float getFollowRangeBonus();
    float getInaccuracy();
    int getDrawTime();
}
