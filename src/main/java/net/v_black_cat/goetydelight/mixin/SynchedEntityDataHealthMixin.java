package net.v_black_cat.goetydelight.mixin;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.v_black_cat.goetydelight.api.event.HealthModifyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在 {@code SynchedEntityData#set} 真正写入 {@code DataItem} 之前，
 * 对 {@code DATA_HEALTH_ID} 触发 {@link HealthModifyEvents#fireSynchedHealth}。
 *
 * <p>这里拦截的是 {@code DataItem#setValue}，因此：
 * <ul>
 *     <li>可以拿到 {@code DataItem} 自己持有的 accessor，准确判断是不是 health；</li>
 *     <li>位于 {@code setHealth} 的 clamp 之后，也位于本模组
 *     {@code CustomSynchedEntityData} 等数据同步类的处理之后，
 *     即“实际要存储/同步的血量”；</li>
 *     <li>客户端同步包走的是 {@code assignValues -> DataItem#setValue}，不经过
 *     {@code SynchedEntityData#set}，所以不会在客户端重复触发。</li>
 * </ul></p>
 */
@Mixin(value = SynchedEntityData.class, priority = 2000)
public abstract class SynchedEntityDataHealthMixin {

    @Redirect(
            method = "set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/syncher/SynchedEntityData$DataItem;setValue(Ljava/lang/Object;)V"
            )
    )
    @SuppressWarnings("unchecked")
    private <T> void goetyDelight$modifyHealthData(SynchedEntityData.DataItem<T> dataItem, T value) {
        // 调试命令手动触发过 SynchedHealthEvent 后写回结果时，避免再次触发。
        if (HealthModifyEvents.isSynchedHealthSuppressed()) {
            dataItem.setValue(value);
            return;
        }
        if (dataItem.getAccessor() == LivingEntity.DATA_HEALTH_ID
                && value instanceof Float health) {
            Entity entity = ((SynchedEntityData) (Object) this).entity;
            if (entity instanceof LivingEntity living
                    && living.level() != null
                    && !living.level().isClientSide
                    && living.tickCount > 0) {
                float modified = HealthModifyEvents.fireSynchedHealth(living, health);
                dataItem.setValue((T) Float.valueOf(modified));
                return;
            }
        }
        dataItem.setValue(value);
    }
}
