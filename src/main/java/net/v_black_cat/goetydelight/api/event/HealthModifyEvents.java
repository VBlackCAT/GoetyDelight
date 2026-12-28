package net.v_black_cat.goetydelight.api.event;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;

/**
 * 血量事件的触发入口。供 Mixin 与其它模组调用。
 */
public final class HealthModifyEvents {

    /**
     * 调试命令等场景：在写回 SynchedHealthEvent 的结果时，避免 setHealth 再次触发同一事件。
     */
    private static final ThreadLocal<Boolean> SUPPRESS_SYNCHED_HEALTH = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private HealthModifyEvents() {
    }

    /**
     * 当前线程是否处于“抑制 SynchedHealthEvent”的状态。
     */
    public static boolean isSynchedHealthSuppressed() {
        return SUPPRESS_SYNCHED_HEALTH.get();
    }

    /**
     * 在 action 执行期间抑制 SynchedHealthEvent。
     *
     * <p>用于手动调用 {@link #fireSynchedHealth} 后把结果写回血量：
     * 写回时 setHealth 会再次经过 {@code SynchedEntityData#set}，
     * 如果不抑制，同一次写入会触发两次事件。</p>
     */
    public static void runWithSynchedHealthSuppressed(Runnable action) {
        boolean previous = SUPPRESS_SYNCHED_HEALTH.get();
        SUPPRESS_SYNCHED_HEALTH.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            SUPPRESS_SYNCHED_HEALTH.set(previous);
        }
    }

    /**
     * 在 {@code setHealth} 之前触发，允许修改即将写入的血量或本次伤害量。
     */
    public static float firePreSetHealth(LivingEntity entity, @Nullable DamageSource source, float health) {
        PreSetHealthEvent event = new PreSetHealthEvent(entity, source, health);
        MinecraftForge.EVENT_BUS.post(event);
        // 试验假人等实体用当前血量减去 setHealth 参数来统计伤害，需保留溢出部分。
        // 原版 setHealth 在实际写入血量时会将负值归零。
        float result = event.getHealth();
        return Float.isFinite(result) ? Math.min(result, entity.getMaxHealth()) : 0.0F;
    }

    /**
     * 在 health 数据项真正写入 {@code SynchedEntityData} 时触发。
     */
    public static float fireSynchedHealth(LivingEntity entity, float health) {
        SynchedHealthEvent event = new SynchedHealthEvent(entity, health);
        MinecraftForge.EVENT_BUS.post(event);
        return clamp(entity, event.getHealth());
    }

    private static float clamp(LivingEntity entity, float health) {
        if (!Float.isFinite(health)) {
            return 0.0F;
        }
        return Mth.clamp(health, 0.0F, entity.getMaxHealth());
    }
}
