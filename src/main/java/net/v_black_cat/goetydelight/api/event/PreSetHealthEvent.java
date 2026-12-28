package net.v_black_cat.goetydelight.api.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;

/**
 * 在 {@code actuallyHurt} 计算完伤害、即将把新血量传给
 * {@code LivingEntity#setHealth(float)} 之前触发。
 *
 * <p>服务端事件。{@link #getSource()} 是本次伤害来源；
 * {@link #getHealth()} 是即将写入的血量，{@link #getAmount()} 是本次伤害量。</p>
 *
 * <p>修改血量请使用 {@link #setHealth(float)}，修改伤害量请使用
 * {@link #setAmount(float)}；不要在监听器里再次调用 {@code entity.setHealth(...)}，
 * 否则会重新进入本事件。</p>
 *
 * <p>溢出伤害可使传给 {@code setHealth} 的值为负。原版在写入时将血量限制在 {@code [0, maxHealth]}。</p>
 */
public class PreSetHealthEvent extends Event {

    private final LivingEntity entity;

    @Nullable
    private final DamageSource source;

    private float health;

    public PreSetHealthEvent(LivingEntity entity, @Nullable DamageSource source, float health) {
        this.entity = entity;
        this.source = source;
        this.health = health;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    @Nullable
    public DamageSource getSource() {
        return this.source;
    }

    /**
     * 即将写入的血量。
     */
    public float getHealth() {
        return this.health;
    }

    public void setHealth(float health) {
        this.health = health;
    }

    /**
     * 本次伤害量 = 实体当前血量 - 即将写入的血量。
     *
     * <p>在事件触发时 {@code setHealth} 还没执行，所以实体当前血量仍是旧值。</p>
     */
    public float getAmount() {
        return this.entity.getHealth() - this.health;
    }

    /**
     * 修改本次伤害量，内部换算成 {@code setHealth} 的目标值。
     */
    public void setAmount(float amount) {
        this.health = this.entity.getHealth() - amount;
    }
}
