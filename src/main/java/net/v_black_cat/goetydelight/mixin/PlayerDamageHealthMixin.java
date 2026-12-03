package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.api.event.HealthModifyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家版本：{@code Player#actuallyHurt} 覆写了 {@code LivingEntity#actuallyHurt}，
 * 因此需要在 Player 上单独注入，才能覆盖玩家的受伤血量。
 */
@Mixin(value = Player.class, priority = 2000)
public abstract class PlayerDamageHealthMixin {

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
                    target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"
            ),
            index = 0
    )
    private float goetyDelight$modifyHealthBeforeSet(float health) {
        Player self = (Player) (Object) this;
        return HealthModifyEvents.fireBeforeSetHealth(self, this.goetyDelight$damageSource, health);
    }
}
