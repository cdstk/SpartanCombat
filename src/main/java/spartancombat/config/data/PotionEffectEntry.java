package spartancombat.config.data;

import meldexun.betterconfig.api.Order;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class PotionEffectEntry {

    @Config.Ignore
    private PotionEffect potionEffect = null;

    @Config.Name("Potion Effect")
    @Order(0)
    public ResourceLocation id = new ResourceLocation("speed");

    @Config.Name("Amplifier")
    @Order(1)
    public int amplifier = 0;

    @Config.Comment("Duration in Ticks")
    @Config.Name("Duration")
    @Config.RangeInt(min = 1)
    @Order(2)
    public int duration = 5 * 20 * 60;

    public PotionEffectEntry() {}

    public PotionEffectEntry(ResourceLocation id, int amplifier, int duration) {
        this.id = id;
        this.amplifier = amplifier;
        this.duration = duration;
    }

    public void onConfigChange() { this.potionEffect = null; }

    public PotionEffect getPotionEffect() {
        if(this.potionEffect == null && this.duration != 0) {
            if(!this.id.getPath().isEmpty()) {
                Potion potion = ForgeRegistries.POTIONS.getValue(this.id);
                if(potion != null) {
                    this.potionEffect = new PotionEffect(potion, this.duration, this.amplifier);
                }
            }
        }
        return this.potionEffect;
    }
}
