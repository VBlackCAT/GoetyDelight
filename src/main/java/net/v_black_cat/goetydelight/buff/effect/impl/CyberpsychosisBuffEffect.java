package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

/**
 * 赛博精神病（Cyberpsychosis）：30 秒。
 * <ul>
 *   <li>画面故障 / 粉紫色反胃感：施加原版 CONFUSION，并在客户端叠加故障色块；</li>
 *   <li>看谁都是敌对生物：客户端把附近的生物临时描边；</li>
 *   <li>攻击力 +25%、攻速 +50%（ADD_MULTIPLIED_BASE 乘区）；</li>
 *   <li>受到敌人的伤害 +25%（LivingDamageEvent.Pre）。</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public class CyberpsychosisBuffEffect implements BuffEffect {
    private static final ResourceLocation DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "cyberpsychosis_damage");
    private static final ResourceLocation ATTACK_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "cyberpsychosis_attack_speed");

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
        onRestore(entity, amplifier);
    }

    @Override
    public void onRestore(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            setModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, 0.25D);
            setModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, 0.5D);
        }
        int remaining = BuffUtil.getRemainingTicks(entity, ModBuffTypes.CYBERPSYCHOSIS.getId());
        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, remaining, 0, false, false, false));
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            removeModifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID);
            removeModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID);
        }
        entity.removeEffect(MobEffects.CONFUSION);
    }

    /**
     * 敌人对自己造成的伤害 +25%。
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof Player)) {
            return;
        }
        if (!BuffUtil.hasBuff(entity, ModBuffTypes.CYBERPSYCHOSIS.getId())) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker != null && attacker != entity) {
            event.setNewDamage(event.getNewDamage() * 1.25F);
        }
    }

    private static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, amount,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    private static void removeModifier(Player player, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
