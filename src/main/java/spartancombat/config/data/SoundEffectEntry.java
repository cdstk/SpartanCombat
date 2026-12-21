package spartancombat.config.data;

import meldexun.betterconfig.api.Order;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class SoundEffectEntry {

    @Config.Ignore
    private SoundEvent soundEvent = null;

    @Config.Name("Sound Event")
    @Order(0)
    public ResourceLocation id;

    @Config.Name("Amplifier")
    @Order(1)
    public SoundCategory category = SoundCategory.MASTER;

    @Config.Name("Volume")
    @Order(2)
    public float volume = 1.0F;

    @Config.Name("Pitch")
    @Order(3)
    public float pitch = 1.0F;

    public SoundEffectEntry() {}

    public SoundEffectEntry(ResourceLocation id, SoundCategory category) {
        this.id = id;
        this.category = category;
    }

    public SoundEffectEntry(ResourceLocation id, SoundCategory category, float volume, float pitch) {
        this(id, category);
        this.volume = volume;
        this.pitch = pitch;
    }

    public void onConfigChange() { this.soundEvent = null; }

    public SoundEvent getSoundEvent() {
        if(this.soundEvent == null) {
            if(!this.id.getPath().isEmpty()) {
                this.soundEvent = ForgeRegistries.SOUND_EVENTS.getValue(this.id);
            }
        }
        return this.soundEvent;
    }
}
