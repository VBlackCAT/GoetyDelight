package net.v_black_cat.goetydelight.api.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;

/**
 * 血量数值修改事件。
 *
 * <p>同一场伤害会按顺序触发两个阶段：</p>
 * <ol>
 *     <li>{@link Stage#BEFORE_SET_HEALTH}：{@code actuallyHurt} 计算完伤害、
 *     即将调用 {@code LivingEntity#setHealth(float)} 之前。{@link #getSource()}
 *     是本次伤害来源。</li>
 *     <li>{@link Stage#SYNCED_DATA}：血量真正写入 {@code SynchedEntityData}
 *     的 {@code DATA_HEALTH_ID} 数据项时。此时的值已经过 {@code setHealth}
 *     的 clamp 以及其它数据同步类的处理；{@link #getSource()} 为 {@code null}。</li>
 * </ol>
 *
 * <p><b>注意：</b>如果同一个监听器不区分 {@link #getStage()} 就同时修改两个阶段，
 * 同一次伤害的修改会叠加两次。通常只应选择其中一个阶段修改。</p>
 *
 * <p>修改数值请使用 {@link #setHealth(float)}；不要在监听器里再次调用
 * {@code entity.setHealth(...)}，否则会重新进入本事件。</p>
 *
 * <p>两个阶段都只在服务端触发；客户端收到的血量是服务端修改并同步后的值。</p>
 */
public class HealthModifyEvent extends Event {

    public enum Stage {
        /**
         * 受伤后、传入 {@code setHealth} 之前。
         */
        BEFORE_SET_HEALTH,
        /**
         * 写入 {@code SynchedEntityData} 的 health 数据项时。
         */
        SYNCED_DATA
    }

    private final LivingEntity entity;

    @Nullable
    private final DamageSource source;

    private final Stage stage;

    private float health;

    public HealthModifyEvent(LivingEntity entity, @Nullable DamageSource source, Stage stage, float health) {
        this.entity = entity;
        this.source = source;
        this.stage = stage;
        this.health = health;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    /**
     * 仅 {@link Stage#BEFORE_SET_HEALTH} 阶段有值。
     */
    @Nullable
    public DamageSource getSource() {
        return this.source;
    }

    public Stage getStage() {
        return this.stage;
    }

    /**
     * 即将写入的血量。修改后会被 clamp 到 {@code [0, maxHealth]}。
     */
    public float getHealth() {
        return this.health;
    }

    public void setHealth(float health) {
        this.health = health;
    }
}
