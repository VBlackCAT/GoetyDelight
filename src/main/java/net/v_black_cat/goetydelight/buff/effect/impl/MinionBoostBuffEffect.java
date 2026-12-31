package net.v_black_cat.goetydelight.buff.effect.impl;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

public class MinionBoostBuffEffect implements BuffEffect {

    private static final double RANGE = 64.0D;
    private static final double PER_LEVEL = 0.1D;
    private static final ResourceLocation ATTACK_DAMAGE_BOOST_ID =
            ResourceLocation.parse("goetydelight:minion_boost_attack_damage");
    private static final ResourceLocation MAX_HEALTH_BOOST_ID =
            ResourceLocation.parse("goetydelight:minion_boost_max_health");
    private static final ResourceLocation ARMOR_BOOST_ID =
            ResourceLocation.parse("goetydelight:minion_boost_armor");
    private static final ResourceLocation MOVEMENT_SPEED_BOOST_ID =
            ResourceLocation.parse("goetydelight:minion_boost_movement_speed");
    private static final ResourceLocation ARMOR_TOUGHNESS_BOOST_ID =
            ResourceLocation.parse("goetydelight:minion_boost_armor_toughness");

    @Override
    public void apply(LivingEntity entity, int amplifier) {
        // 附近的仆从只在等级发生变化、读档或移除时统一刷新。
    }

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) refreshMinionBoosts(player, amplifier);
    }

    @Override
    public void onRestore(LivingEntity entity, int amplifier) {
        onApply(entity, amplifier);
    }

    @Override
    public void onStackChanged(LivingEntity entity, int previousAmplifier, int amplifier) {
        if (entity instanceof Player player) refreshMinionBoosts(player, amplifier);
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) refreshMinionBoosts(player, 0);
    }

    private void refreshMinionBoosts(Player player, int totalAmplifier) {
        // 遍历附近仆从，重新应用属性
        for (LivingEntity minion : player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(RANGE),
                minion -> minion instanceof IOwned owned && owned.getTrueOwner() == player
        )) {
            applySingleMinionBoost(minion, totalAmplifier);
        }
    }

    /** 离开扫描范围、重新加载或更换主人后，校正残留的旧等级。 */
    public static void reconcile(LivingEntity minion, IOwned owned) {
        LivingEntity owner = owned.getTrueOwner();
        int amplifier = owner instanceof Player player && player.level() == minion.level()
                ? BuffUtil.getTotalAmplifier(player, ModBuffTypes.MINION_BOOST) : 0;
        if (amplifier > 0 && !owner.getBoundingBox().inflate(RANGE).intersects(minion.getBoundingBox())) {
            amplifier = 0;
        }
        AttributeInstance health = minion.getAttribute(Attributes.MAX_HEALTH);
        AttributeModifier current = health == null ? null : health.getModifier(MAX_HEALTH_BOOST_ID);
        if (current == null ? amplifier <= 0 : current.amount() == amplifier * PER_LEVEL) return;
        applySingleMinionBoost(minion, amplifier);
    }

    private static void applySingleMinionBoost(LivingEntity minion, int totalAmplifier) {
        // 先移除所有旧修饰符
        removeModifiers(minion);

        if (totalAmplifier <= 0) {
            if (minion.getHealth() > minion.getMaxHealth()) minion.setHealth(minion.getMaxHealth());
            return;
        }

        // 每层 10% 加成（纯乘算，使用 ADD_MULTIPLIED_BASE）
        double boostMultiplier = totalAmplifier * PER_LEVEL;

        addModifier(minion, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_BOOST_ID, boostMultiplier);
        addModifier(minion, Attributes.MAX_HEALTH, MAX_HEALTH_BOOST_ID, boostMultiplier);
        addModifier(minion, Attributes.ARMOR, ARMOR_BOOST_ID, boostMultiplier);
        addModifier(minion, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS_BOOST_ID, boostMultiplier);

        if (minion.getHealth() > minion.getMaxHealth()) minion.setHealth(minion.getMaxHealth());

        // 移动速度仅非红石巨兽
        if (!(minion instanceof com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity)) {
            addModifier(minion, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_BOOST_ID, boostMultiplier);
        }
    }

    /**
     * 使用 ADD_MULTIPLIED_BASE 操作实现百分比乘算。
     * amount 即为乘数（例如 0.1 表示 +10%），不再手动计算 base * multiplier。
     */
    private static void addModifier(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id, double multiplier) {
        AttributeInstance instance = entity.getAttribute(attr);
        if (instance != null) {
            instance.addTransientModifier(
                    new AttributeModifier(id, multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
            );
        }
    }

    private static void removeModifiers(LivingEntity entity) {
        removeModifier(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_BOOST_ID);
        removeModifier(entity, Attributes.MAX_HEALTH, MAX_HEALTH_BOOST_ID);
        removeModifier(entity, Attributes.ARMOR, ARMOR_BOOST_ID);
        removeModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS_BOOST_ID);
        removeModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_BOOST_ID);
    }

    private static void removeModifier(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance instance = entity.getAttribute(attr);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
