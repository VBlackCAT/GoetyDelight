package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.entity.Entity;
import net.v_black_cat.goetydelight.tick.ITickRate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 给所有实体挂上独立的 tick 速率字段（默认 1 倍）。
 */
@Mixin(Entity.class)
public abstract class EntityTickRateMixin implements ITickRate {
    @Unique
    private float goetydelight$tickRate = 1.0F;

    @Unique
    private float goetydelight$tickBudget = 0.0F;

    @Override
    public float goetydelight$getTickRate() {
        return this.goetydelight$tickRate;
    }

    @Override
    public void goetydelight$setTickRate(float rate) {
        this.goetydelight$tickRate = rate;
    }

    @Override
    public float goetydelight$getTickBudget() {
        return this.goetydelight$tickBudget;
    }

    @Override
    public void goetydelight$setTickBudget(float budget) {
        this.goetydelight$tickBudget = budget;
    }
}
