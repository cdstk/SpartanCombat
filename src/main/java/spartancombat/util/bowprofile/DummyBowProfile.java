package spartancombat.util.bowprofile;

import net.minecraft.item.Item;

public class DummyBowProfile implements ICustomBowProfile {

    public DummyBowProfile(){}

    @Override
    public boolean matches(Item item) {
        return false;
    }

    @Override
    public float getArrowDamageBonus() {
        return 0F;
    }

    @Override
    public float getVelocity() {
        return 3F;
    }

    @Override
    public float getFollowRangeBonus() {
        return 0F;
    }

    @Override
    public float getInaccuracy() {
        return 1F;
    }

    @Override
    public int getDrawTime() {
        return 20;
    }
}
