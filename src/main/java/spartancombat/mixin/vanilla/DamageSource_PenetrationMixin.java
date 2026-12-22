package spartancombat.mixin.vanilla;

import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import spartancombat.mixininterface.IDamageSource_PenetrationPairMixin;
import spartancombat.util.damagesource.PenetrationDamageSource;

@Mixin(DamageSource.class)
public abstract class DamageSource_PenetrationMixin implements IDamageSource_PenetrationPairMixin {

    @Unique
    private PenetrationDamageSource spartanCombat$penetration = null;

    @Unique
    @Override
    public PenetrationDamageSource spartanCombat$getPenetrationDamageSource() {
        return this.spartanCombat$penetration;
    }

    @Unique
    @Override
    public void spartanCombat$setPenetrationDamageSource(PenetrationDamageSource source) {
        this.spartanCombat$penetration = source;
    }
}
