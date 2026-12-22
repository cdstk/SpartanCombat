package spartancombat.mixininterface;

import spartancombat.util.damagesource.PenetrationDamageSource;

public interface IDamageSource_PenetrationPairMixin {

    public PenetrationDamageSource spartanCombat$getPenetrationDamageSource();
    public void spartanCombat$setPenetrationDamageSource(PenetrationDamageSource source);
}
