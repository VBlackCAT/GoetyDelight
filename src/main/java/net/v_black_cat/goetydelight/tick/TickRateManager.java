package net.v_black_cat.goetydelight.tick;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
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
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID)
public final class TickRateManager {
    private static final Map<Entity, Long> EXPIRY = new IdentityHashMap<>();
    private static final ThreadLocal<Boolean> RUNNING_EXTRA = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private TickRateManager() {
    }

    public static void setRate(Entity entity, float rate, int durationTicks) {
        if (!(entity instanceof ITickRate tickRate)) {
            return;
        }
        tickRate.goetydelight$setTickRate(Math.max(0.0F, Math.min(4.0F, rate)));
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
        float rate = tickRate.goetydelight$getTickRate();
        if (Math.abs(rate - 1.0F) < 1.0E-4F) {
            tickRate.goetydelight$setTickBudget(0.0F);
            return 1;
        }
        float budget = tickRate.goetydelight$getTickBudget() + rate;
        int ticks = (int) Math.floor(budget);
        tickRate.goetydelight$setTickBudget(budget - ticks);
        return ticks;
    }

    /**
     * 额外执行 (extra) 次真正的 tick（第 1 次仍由原版流程执行）。
     */
    public static void runExtraTicks(Entity entity, int extra) {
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
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        synchronized (EXPIRY) {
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
