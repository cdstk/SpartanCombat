package spartancombat.util.bowprofile;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public class IDBowProfile implements ICustomBowProfile {

    private final ResourceLocation customBowID;
    private final float bonusArrowDamage;
    private final float velocity;
    private final float followRangeBonus;
    private final float inaccuracy;
    private final int drawTime;

    public IDBowProfile(ResourceLocation customBowID, float bonusArrowDamage, float velocity, float followRangeBonus, float inaccuracy, int drawTime){
        this.customBowID = customBowID;
        this.bonusArrowDamage = bonusArrowDamage;
        this.velocity = velocity;
        this.followRangeBonus = followRangeBonus;
        this.inaccuracy = inaccuracy;
        this.drawTime = drawTime;
    }

    public IDBowProfile(ResourceLocation customBowID){
        this.customBowID = customBowID;
        this.bonusArrowDamage = 0F;
        this.velocity = 3F;
        this.followRangeBonus = 0;
        this.inaccuracy = 1.0F;
        this.drawTime = 20;
    }

    @Override
    public boolean matches(Item item) {
        return item.getRegistryName() != null && item.getRegistryName().equals(customBowID);
    }

    @Override
    public float getArrowDamageBonus() {
        return bonusArrowDamage;
    }

    @Override
    public float getVelocity() {
        return velocity;
    }

    @Override
    public float getFollowRangeBonus() {
        return followRangeBonus;
    }

    @Override
    public float getInaccuracy() {
        return inaccuracy;
    }

    @Override
    public int getDrawTime() {
        return drawTime;
    }
}
