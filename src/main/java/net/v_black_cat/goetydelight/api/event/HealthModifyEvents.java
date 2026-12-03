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

    private HealthModifyEvents() {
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
