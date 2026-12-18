package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;

/**
 * 天空蛋糕的鞘翅阶段（1 分钟）。
 * <p>「鞘翅效果」由 {@code ItemSkyCakeElytraMixin} 实现：buff 存在期间，胸槽物品的
 * {@code canElytraFly / elytraFlightTick} 视为可用，玩家可以像穿鞘翅一样按空格起飞滑翔。
 * 滑翔中按空格的一次性烟花推进由客户端按键检测 + {@code SkyCakeBoostPacket} 完成，
 * 所以这里不需要每 tick 执行代码。
 */
public class SkyCakeElytraBuffEffect implements BuffEffect {
    @Override
    public void onApply(LivingEntity entity, int amplifier) {
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && player.isFallFlying()) {
            player.stopFallFlying();
        }
    }
}
