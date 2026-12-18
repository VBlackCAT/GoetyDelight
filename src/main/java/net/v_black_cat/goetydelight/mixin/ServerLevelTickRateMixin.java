package net.v_black_cat.goetydelight.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 服务端：按实体自己的 tick 速率决定本次 game tick 是否/额外执行 {@code tick()}。
 * 玩家在服务端保持 1 倍（移动由客户端权威，见 {@code ClientLevelTickRateMixin}）。
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelTickRateMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void goetydelight$tickAtEntityRate(Entity entity, CallbackInfo ci) {
        if (TickRateManager.isRunningExtra() || entity instanceof Player) {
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
