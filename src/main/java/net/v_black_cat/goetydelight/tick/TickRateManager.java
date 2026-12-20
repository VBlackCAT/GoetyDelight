package net.v_black_cat.goetydelight.tick;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.v_black_cat.goetydelight.GoetyDelight;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 实体独立 tick 速率的公共接口与调度器。
 * <p>
 * 用法：{@code TickRateManager.setRate(entity, 1.5F, 40)}（40 tick 后自动恢复 1x），
 * 或者 {@code setRate(entity, 0.5F, 0)} 永久生效，配合 {@code clear(entity)} 复原。
 * 实际驱动在 {@code ServerLevelTickRateMixin} / {@code ClientLevelTickRateMixin}：
 * 每个 game tick 累加速率，攒够整数次就给实体执行对应次数的 {@code tick()}。
 * <p>
 * 没有设置过速率的实体（绝大多数）走 {@link #accumulate(Entity)} 的 1x 快速路径：
 * 只读两个字段，不查 map、不加锁。单次 game tick 最多执行
 * {@link #MAX_TICKS_PER_GAME_TICK} 次 tick，避免异常速率放大主线程开销。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class TickRateManager {
    private static final float RATE_EPSILON = 1.0E-4F;
    /** 单个实体在一个 game tick 内最多执行的真实 tick 次数（与 setRate 的上限一致）。 */
    private static final int MAX_TICKS_PER_GAME_TICK = 4;
    private static final Map<Entity, Long> EXPIRY = new IdentityHashMap<>();
    private static final ThreadLocal<Boolean> RUNNING_EXTRA = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private TickRateManager() {
    }

    public static void setRate(Entity entity, float rate, int durationTicks) {
        if (!(entity instanceof ITickRate tickRate)) {
            return;
        }
        tickRate.goetydelight$setTickRate(Math.max(0.0F, Math.min(MAX_TICKS_PER_GAME_TICK, rate)));
        synchronized (EXPIRY) {
            if (durationTicks > 0) {
                EXPIRY.put(entity, entity.level().getGameTime() + durationTicks);
            } else {
                EXPIRY.remove(entity);
            }
        }
    }

    public static float getRate(Entity entity) {
        return entity instanceof ITickRate tickRate ? tickRate.goetydelight$getTickRate() : 1.0F;
    }

    public static void clear(Entity entity) {
        setRate(entity, 1.0F, 0);
        if (entity instanceof ITickRate tickRate) {
            tickRate.goetydelight$setTickBudget(0.0F);
        }
    }

    public static boolean isRunningExtra() {
        return RUNNING_EXTRA.get();
    }

    /**
     * 本次 game tick 该实体应该 tick 几次（0 = 不 tick，1 = 正常，2+ = 快进）。
     */
    public static int accumulate(Entity entity) {
        if (!(entity instanceof ITickRate tickRate)) {
            return 1;
        }
        float rate = tickRate.goetydelight$getTickRate();
        // 快速路径：绝大多数实体从未设置过速率，不需要访问 EXPIRY 或加锁。
        if (Math.abs(rate - 1.0F) < RATE_EPSILON) {
            if (tickRate.goetydelight$getTickBudget() != 0.0F) {
                tickRate.goetydelight$setTickBudget(0.0F);
            }
            return 1;
        }
        long now = entity.level().getGameTime();
        synchronized (EXPIRY) {
            Long expiry = EXPIRY.get(entity);
            if (expiry != null && now > expiry) {
                EXPIRY.remove(entity);
                tickRate.goetydelight$setTickRate(1.0F);
                tickRate.goetydelight$setTickBudget(0.0F);
                return 1;
            }
        }
        float budget = tickRate.goetydelight$getTickBudget() + rate;
        int ticks = (int) Math.floor(budget);
        if (ticks <= 0) {
            ticks = 0;
            tickRate.goetydelight$setTickBudget(Math.max(0.0F, budget));
            return 0;
        }
        if (ticks > MAX_TICKS_PER_GAME_TICK) {
            // 上限保护：速率本身已 clamp 到 4，这里再防一次外部写入的异常 budget。
            ticks = MAX_TICKS_PER_GAME_TICK;
        }
        tickRate.goetydelight$setTickBudget(Math.max(0.0F, budget - ticks));
        return ticks;
    }

    /**
     * 额外执行 (extra) 次真正的 tick（第 1 次仍由原版流程执行）。
     */
    public static void runExtraTicks(Entity entity, int extra) {
        extra = Math.min(extra, MAX_TICKS_PER_GAME_TICK - 1);
        if (extra <= 0) {
            return;
        }
        RUNNING_EXTRA.set(Boolean.TRUE);
        try {
            for (int i = 0; i < extra; i++) {
                entity.setOldPosAndRot();
                entity.tickCount++;
                entity.tick();
            }
        } finally {
            RUNNING_EXTRA.set(Boolean.FALSE);
        }
    }

    /**
     * 清理已经消失/卸载的实体，避免 map 越积越多。
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        synchronized (EXPIRY) {
            if (EXPIRY.isEmpty()) {
                return;
            }
            Iterator<Map.Entry<Entity, Long>> iterator = EXPIRY.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Entity, Long> entry = iterator.next();
                Entity entity = entry.getKey();
                if (entity.isRemoved() || entity.level() == null) {
                    iterator.remove();
                } else if (entity.level().getGameTime() > entry.getValue()) {
                    if (entity instanceof ITickRate tickRate) {
                        tickRate.goetydelight$setTickRate(1.0F);
                        tickRate.goetydelight$setTickBudget(0.0F);
                    }
                    iterator.remove();
                }
            }
        }
    }
}
