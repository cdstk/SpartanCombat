package spartancombat.util.damagesource;

import net.minecraft.entity.Entity;
import net.minecraft.util.EntityDamageSourceIndirect;

import javax.annotation.Nullable;

public class PenetrationDamageSource extends EntityDamageSourceIndirect {

    private float damageTotal = 0F;
    private float piercing = 0F;

    public PenetrationDamageSource(String damageTypeIn, Entity source, @Nullable Entity indirectEntityIn, float piercing) {
        super(damageTypeIn, source, indirectEntityIn);
        this.piercing = piercing;
    }

    public float getPiercingRatio() {
        return this.piercing;
    }

    public void setPiercingRatio(float piercing) {
        this.piercing = piercing;
    }

    public float getFinalDamage() {
        return this.damageTotal;
    }

    public void setFinalDamage(float damage) {
        this.damageTotal = damage;
    }
}
