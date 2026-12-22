package spartancombat.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import spartancombat.util.damagesource.PenetrationDamageSource;

import javax.annotation.Nullable;

public class DamageSources {

    public static DamageSource causePenetrationDamage(String damageType, Entity source, @Nullable Entity indirectEntityIn, float piercingRatio) {
        return new PenetrationDamageSource(damageType, source, indirectEntityIn, piercingRatio).setDamageBypassesArmor().setMagicDamage();
    }
}
