package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import net.v_black_cat.goetydelight.util.BuffUtil;
import org.joml.Vector3f;

/**
 * 远地点（Apogee）：30 秒的「斯安威斯坦」。
 * <p>
 * 不是改移动/攻速：玩家自己的 tick 速率设为 1.5（客户端每 game tick 真的多跑 tick，
 * 见 {@code ClientLevelTickRateMixin}），周围 32 格内的生物 tick 速率设为 0.5
 * （服务端每 game tick 只跑半次，见 {@code ServerLevelTickRateMixin}）。
 * 附带青蓝色拖尾；结束后转为「赛博精神病」。
 */
public class ApogeeBuffEffect implements BuffEffect {
    private static final double SLOW_RADIUS = 32.0D;
    private static final float PLAYER_RATE = 1.5F;
    private static final float MOB_RATE = 0.5F;
    private static final DustParticleOptions TRAIL =
            new DustParticleOptions(new Vector3f(0.35F, 0.88F, 1.0F), 1.1F);

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
        TickRateManager.setRate(entity, PLAYER_RATE, 0);
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        // 拖尾
        double moved = entity.getDeltaMovement().horizontalDistanceSqr();
        if (moved > 1.0E-4D || level.getRandom().nextInt(4) == 0) {
            level.sendParticles(TRAIL,
                    entity.getX(), entity.getY() + 0.25D + level.getRandom().nextDouble() * 0.9D, entity.getZ(),
                    2, 0.18D, 0.12D, 0.18D, 0.002D);
        }

        // 周围 32 格的生物：tick 速率 0.5，每 tick 续期 2 tick（离开范围/效果结束后自动恢复）
        AABB area = new AABB(entity.blockPosition()).inflate(SLOW_RADIUS);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (other == entity || other instanceof Player) {
                continue;
            }
            if (other.distanceToSqr(entity) <= SLOW_RADIUS * SLOW_RADIUS) {
                TickRateManager.setRate(other, MOB_RATE, 2);
            }
        }
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        TickRateManager.clear(entity);
        // 远地点结束 -> 赛博精神病（30 秒）
        BuffUtil.applyBuff(entity, ModBuffTypes.CYBERPSYCHOSIS, 20 * 30, 0);
    }
}
