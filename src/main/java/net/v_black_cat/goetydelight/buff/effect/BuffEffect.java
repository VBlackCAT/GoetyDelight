package net.v_black_cat.goetydelight.buff.effect;

import net.minecraft.world.entity.LivingEntity;

/** 每种效果共享一个对象。回调只在逻辑服务端执行，amplifier 为该类型的总等级。 */
@FunctionalInterface
public interface BuffEffect {
    /** 每个实体 tick 执行一次，包含最后一 tick，执行后再扣时。 */
    void apply(LivingEntity entity, int amplifier);

    /** 第一层生效。 */
    default void onApply(LivingEntity entity, int amplifier) {}

    /** 不可叠加类型被刷新。默认重新应用，不触发移除。 */
    default void onRefresh(LivingEntity entity, int previousAmplifier, int amplifier) {
        onApply(entity, amplifier);
    }

    /** 增加叠层或部分层到期。首层与末层分别走 onApply 和 onRemove。 */
    default void onStackChanged(LivingEntity entity, int previousAmplifier, int amplifier) {}

    /** 读档或重生后重建临时状态，不重复发放首次施加的奖励。 */
    default void onRestore(LivingEntity entity, int amplifier) {}

    /** 最后一层消失时清理，包含手动移除和自然到期。 */
    default void onRemove(LivingEntity entity, int amplifier) {}

    /** 仅最后一层自然到期时，在 onRemove 后调用。 */
    default void onExpire(LivingEntity entity, int amplifier) {}
}
