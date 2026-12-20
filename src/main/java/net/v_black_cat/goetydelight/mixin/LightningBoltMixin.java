package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.entity.LightningBolt;
import net.v_black_cat.goetydelight.event.SkyCakeEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在闪电开始生效（life == 2）时回调天空蛋糕的判定，替代监听实体加入世界的事件。
 */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {
    @Shadow
    private int life;

    @Inject(method = "tick", at = @At("HEAD"))
    private void goetydelight$onTick(CallbackInfo ci) {
        if (this.life == 2) {
            SkyCakeEvents.onLightningStrike((LightningBolt) (Object) this);
        }
    }
}
