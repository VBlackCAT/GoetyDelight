package net.v_black_cat.goetydelight.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端：同样按实体自己的 tick 速率执行 {@code tick()}。
 * 本地玩家的 1.5 倍速（远地点）就是靠这里真的多跑 tick 实现的，
 * 所以移动/操作是"加速"的，而不是改移动速度属性。
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelTickRateMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void goetydelight$tickAtEntityRate(Entity entity, CallbackInfo ci) {
        if (TickRateManager.isRunningExtra()) {
            return;
        }
        int ticks = TickRateManager.accumulate(entity);
        if (ticks == 1) {
            return;
        }
        if (ticks <= 0) {
            ci.cancel();
            return;
        }
        TickRateManager.runExtraTicks(entity, ticks - 1);
    }
}
