package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.UUID;

/**
 * 赛博精神病（Cyberpsychosis）：60 秒。
 * <ul>
 *   <li>画面故障 / 粉紫色反胃感：施加原版 CONFUSION，并在客户端叠加故障色块；</li>
 *   <li>看谁都是敌对生物：客户端把附近的生物临时描边；</li>
 *   <li>攻击力 +25%、攻速 +50%（ADDITION_MULTIPLIED 乘区）；</li>
 *   <li>受到敌人的伤害 +25%（doHurt 事件）。</li>
 * </ul>
 */
@Mod.EventBusSubscriber
public class CyberpsychosisBuffEffect implements BuffEffect {
    private static final UUID DAMAGE_ID = UUID.fromString("8f3c2a10-6f4b-4f1e-9a3e-2b7c1d5e6f03");
    private static final UUID ATTACK_SPEED_ID = UUID.fromString("8f3c2a10-6f4b-4f1e-9a3e-2b7c1d5e6f04");
    private static final String DAMAGE_NAME = "goetydelight:cyberpsychosis_damage";
    private static final String ATTACK_SPEED_NAME = "goetydelight:cyberpsychosis_attack_speed";

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            setModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, DAMAGE_NAME, 0.25D);
            setModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, ATTACK_SPEED_NAME, 0.5D);
        }
        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 30, 0, false, false, false));
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            removeModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID);
            removeModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID);
            player.removeEffect(MobEffects.CONFUSION);
        }
    }

    /**
     * 敌人对自己造成的伤害 +25%。
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof Player)) {
            return;
        }
        if (!BuffUtil.hasBuff(entity, ModBuffTypes.CYBERPSYCHOSIS.getId())) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker != null && attacker != entity) {
            event.setAmount(event.getAmount() * 1.25F);
        }
    }

    private static void setModifier(Player player, Attribute attribute, UUID id, String name, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        instance.addPermanentModifier(new AttributeModifier(id, name, amount,
                AttributeModifier.Operation.MULTIPLY_BASE));
    }

    private static void removeModifier(Player player, Attribute attribute, UUID id) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
