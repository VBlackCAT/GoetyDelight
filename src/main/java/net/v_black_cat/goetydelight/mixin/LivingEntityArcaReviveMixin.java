package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.config.Config;
import net.v_black_cat.goetydelight.util.ArcaReviveHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntity.class, priority = 20000000)
public abstract class LivingEntityArcaReviveMixin {

    @Inject(method = "setHealth", at = @At("TAIL"))
    private void goetyDelight$arcaReviveOnZeroHealth(float health, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() == null || self.level().isClientSide) {
            return;
        }
        if (self.getHealth() > 0.0F) {
            return;
        }

        if (self.deathTime > 0 || self.isRemoved()) {
            return;
        }
        if (!Config.isArcaReviveLogicModificationEnabled()) {
            return;
        }
        if (self instanceof Player player) {
            ArcaReviveHelper.tryRevive(player);
        }
    }
}
