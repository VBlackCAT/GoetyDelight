package net.v_black_cat.goetydelight.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.v_black_cat.goetydelight.config.Config;
import net.v_black_cat.goetydelight.util.ArcaReviveHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerPlayer.class, priority = 20000000)
public abstract class ServerPlayerArcaDieGuardMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void goetyDelight$cancelDieAfterArcaRevive(DamageSource source, CallbackInfo ci) {
        if (!Config.isArcaReviveLogicModificationEnabled()) {
            return;
        }
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.level().isClientSide) {
            return;
        }
        if (self.getHealth() > 0.0F && ArcaReviveHelper.consumeImmediateDieGuard(self)) {
            ci.cancel();
        }
    }
}
