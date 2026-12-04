package net.v_black_cat.goetydelight.api.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

/**
 * 血量真正写入 {@code SynchedEntityData} 的 {@code DATA_HEALTH_ID} 数据项时触发。
 *
 * <p>服务端事件。此时的值已经过 {@code setHealth} 的 clamp 以及
 * {@code CustomSynchedEntityData} 等数据同步类的处理，是实际要存储/同步的血量。</p>
 *
 * <p>这里没有 {@code DamageSource}；该事件覆盖所有 health 数据写入，
 * 包括直接 {@code setHealth(0)}、治疗等非伤害路径。</p>
 */
public class SynchedHealthEvent extends Event {

    private final LivingEntity entity;

    private float health;

    public SynchedHealthEvent(LivingEntity entity, float health) {
        this.entity = entity;
        this.health = health;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    /**
     * 即将写入 {@code SynchedEntityData} 的血量。
     */
    public float getHealth() {
        return this.health;
    }

    public void setHealth(float health) {
        this.health = health;
    }
}
