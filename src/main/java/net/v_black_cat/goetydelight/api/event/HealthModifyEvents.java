package net.v_black_cat.goetydelight.api.event;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;

/**
 * {@link HealthModifyEvent} 的触发入口。供 Mixin 与其它模组调用。
 */
public final class HealthModifyEvents {

    /**
     * 调试命令等场景：在写回 SYNCED_DATA 阶段的结果时，避免 setHealth 再次触发同一事件。
     */
    private static final ThreadLocal<Boolean> SUPPRESS_SYNCED_DATA = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private HealthModifyEvents() {
    }

    /**
     * 当前线程是否处于“抑制 SYNCED_DATA 事件”的状态。
     */
    public static boolean isSyncedDataSuppressed() {
        return SUPPRESS_SYNCED_DATA.get();
    }

    /**
     * 在 action 执行期间抑制 SYNCED_DATA 事件。
     *
     * <p>用于手动调用 {@link #fireSyncedData} 后把结果写回血量：
     * 写回时 setHealth 会再次经过 {@code SynchedEntityData#set}，
     * 如果不抑制，同一次写入会触发两次事件。</p>
     */
    public static void runWithSyncedDataSuppressed(Runnable action) {
        boolean previous = SUPPRESS_SYNCED_DATA.get();
        SUPPRESS_SYNCED_DATA.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            SUPPRESS_SYNCED_DATA.set(previous);
        }
    }

    /**
     * 在 {@code setHealth} 之前触发，允许修改即将写入的血量。
     */
    public static float fireBeforeSetHealth(LivingEntity entity, @Nullable DamageSource source, float health) {
        HealthModifyEvent event = new HealthModifyEvent(
                entity,
                source,
                HealthModifyEvent.Stage.BEFORE_SET_HEALTH,
                health
        );
        MinecraftForge.EVENT_BUS.post(event);
        return clamp(entity, event.getHealth());
    }

    /**
     * 在 health 数据项真正写入 {@code SynchedEntityData} 时触发，允许修改实际存储/同步的值。
     */
    public static float fireSyncedData(LivingEntity entity, float health) {
        HealthModifyEvent event = new HealthModifyEvent(
                entity,
                null,
                HealthModifyEvent.Stage.SYNCED_DATA,
                health
        );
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
