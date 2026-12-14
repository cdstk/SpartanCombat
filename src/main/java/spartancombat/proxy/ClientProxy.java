package spartancombat.proxy;

import net.minecraftforge.common.MinecraftForge;
import spartancombat.client.BodyPartRenderer;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(BodyPartRenderer.class);
    }
}
