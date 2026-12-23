package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import net.v_black_cat.goetydelight.util.BuffUtil;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 远地点（Apogee）：30 秒的「斯安威斯坦」。
 * <p>
 * 不是改移动/攻速：玩家自己的 tick 速率设为 1.5（客户端每 game tick 真的多跑 tick，
 * 见 {@code ClientLevelTickRateMixin}），周围 32 格内的生物 tick 速率设为 0.5
 * （服务端每 game tick 只跑半次，见 {@code ServerLevelTickRateMixin}）。
 * 附带青蓝色拖尾；结束后转为「赛博精神病」。
 * <p>
 * 为了控制开销，附近生物的扫描每 {@value #SCAN_INTERVAL} tick 才做一次，
 * 单次最多处理 {@value #MAX_SLOWED_ENTITIES} 个目标；持续时长略大于扫描间隔，
 * 保证离开范围或效果结束后会自然恢复。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public class ApogeeBuffEffect implements BuffEffect {
    private static final double SLOW_RADIUS = 32.0D;
    private static final float PLAYER_RATE = 1.5F;
    private static final float MOB_RATE = 0.5F;
    private static final int SCAN_INTERVAL = 5;
    private static final int SLOW_DURATION = SCAN_INTERVAL + 2;
    private static final int MAX_SLOWED_ENTITIES = 64;
    private static final DustParticleOptions TRAIL =
            new DustParticleOptions(new Vector3f(0.35F, 0.88F, 1.0F), 1.1F);
    /**
     * 在 Buff 过期回调里不能直接改 ActiveBuffs 的 map（此时 BuffEventHandler 还在遍历它），
     * 所以把「远地点结束 -> 赛博精神病」延迟到本 tick 的实体 tick 全部结束后统一施加。
     */
    private static final List<LivingEntity> PENDING_CYBERPSYCHOSIS = new ArrayList<>();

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

        // 分帧扫描：不同实体错开，避免同一 game tick 所有远地点玩家一起扫描。
        if ((level.getGameTime() + entity.getId()) % SCAN_INTERVAL != 0) {
            return;
        }
        // 周围 32 格的生物：tick 速率 0.5，持续 SLOW_DURATION tick（离开范围/效果结束后自动恢复）
        AABB area = new AABB(entity.blockPosition()).inflate(SLOW_RADIUS);
        int slowed = 0;
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (slowed >= MAX_SLOWED_ENTITIES) {
                break;
            }
            if (other == entity || other instanceof Player || other.isRemoved()) {
                continue;
            }
            if (other.distanceToSqr(entity) <= SLOW_RADIUS * SLOW_RADIUS) {
                TickRateManager.setRate(other, MOB_RATE, SLOW_DURATION);
                slowed++;
            }
        }
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        TickRateManager.clear(entity);
        if (!entity.level().isClientSide) {
            synchronized (PENDING_CYBERPSYCHOSIS) {
                PENDING_CYBERPSYCHOSIS.add(entity);
            }
        }
    }

    @Override
    public void onReplace(LivingEntity entity, int amplifier) {
        TickRateManager.clear(entity);
    }

    /**
     * 远地点结束 -> 赛博精神病（30 秒）。延迟到 tick 末尾，避免在 Buff 遍历期间修改 map。
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        List<LivingEntity> pending;
        synchronized (PENDING_CYBERPSYCHOSIS) {
            if (PENDING_CYBERPSYCHOSIS.isEmpty()) {
                return;
            }
            pending = new ArrayList<>(PENDING_CYBERPSYCHOSIS);
            PENDING_CYBERPSYCHOSIS.clear();
        }
        for (LivingEntity entity : pending) {
            if (entity != null && !entity.isRemoved() && !entity.level().isClientSide) {
                BuffUtil.applyBuff(entity, ModBuffTypes.CYBERPSYCHOSIS, 20 * 30, 0);
            }
        }
    }
}
