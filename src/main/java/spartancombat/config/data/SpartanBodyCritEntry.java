package spartancombat.config.data;

import com.google.common.collect.Lists;
import meldexun.betterconfig.api.Order;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.common.config.Config;

import java.util.List;

public class SpartanBodyCritEntry {

    @Config.Name("Spartan Weapon Property")
    @Order(0)
    public String type;

    @Config.Comment("Mainhand and Offhand are not supported")
    @Config.Name("Body Parts")
    @Order(1)
    public List<EntityEquipmentSlot> slots;

    public SpartanBodyCritEntry() {
        this.type = "extra_damage_head";
        this.slots = Lists.newArrayList(EntityEquipmentSlot.HEAD);
    }

    public SpartanBodyCritEntry(String type, EntityEquipmentSlot... slots) {
        this.type = type;
        this.slots = Lists.newArrayList(slots);
    }
}
