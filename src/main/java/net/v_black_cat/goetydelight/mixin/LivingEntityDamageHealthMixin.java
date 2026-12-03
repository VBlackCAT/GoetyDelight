package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.v_black_cat.goetydelight.api.event.HealthModifyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@code LivingEntity#actuallyHurt} 里、伤害结算后的血量传入
 * {@code setHealth} 之前触发 {@link HealthModifyEvents#fireBeforeSetHealth}。
 *
 * <p>{@code Player} 覆写了 {@code actuallyHurt}，所以玩家由
 * {@link PlayerDamageHealthMixin} 处理；这里负责其余 LivingEntity。</p>
 */
@Mixin(value = LivingEntity.class, priority = 2000)
public abstract class LivingEntityDamageHealthMixin {

    @Unique
    private DamageSource goetyDelight$damageSource;

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void goetyDelight$captureDamageSource(DamageSource source, float amount, CallbackInfo ci) {
        this.goetyDelight$damageSource = source;
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void goetyDelight$clearDamageSource(DamageSource source, float amount, CallbackInfo ci) {
        this.goetyDelight$damageSource = null;
    }

    @ModifyArg(
            method = "actuallyHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"
            ),
            index = 0
    )
    private float goetyDelight$modifyHealthBeforeSet(float health) {
        LivingEntity self = (LivingEntity) (Object) this;
        return HealthModifyEvents.fireBeforeSetHealth(self, this.goetyDelight$damageSource, health);
    }
}
