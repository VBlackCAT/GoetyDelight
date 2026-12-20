package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 天空蛋糕的雷雨上浮阶段（5 秒 = 100 tick）：每 2 tick 一道雷，共 50 道。
 * <p>每道雷 10 点 + 2.5% 最大生命值；伤害类型 {@code goetydelight:sky_cake_lightning}
 * 带有 {@code minecraft:bypasses_cooldown} 标签（无视无敌帧）与 {@code is_lightning} 标签。
 * 上浮结束（buff 到期）后，全身盔甲与左右手物品的附魔等级 +1，每件物品仅一次。
 */
public class SkyCakeStormBuffEffect implements BuffEffect {
    private static final int STRIKE_INTERVAL = 2;
    private static final int MAX_STRIKES = 50;
    private static final String TAG_UPGRADED = "SkyCakeEnchantUpgraded";
    private static final ResourceKey<DamageType> DAMAGE_TYPE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "sky_cake_lightning"));
    private static final Map<UUID, Integer> TICKS = new HashMap<>();

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
        TICKS.put(entity.getUUID(), 0);
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        int tick = TICKS.merge(entity.getUUID(), 1, Integer::sum);
        if (tick % STRIKE_INTERVAL == 0 && tick / STRIKE_INTERVAL <= MAX_STRIKES) {
            strike(level, entity);
        }
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        TICKS.remove(entity.getUUID());
        if (entity.isAlive()) {
            upgradeEnchantments(entity);
        }
    }

    private static void strike(ServerLevel level, LivingEntity entity) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(entity.getX(), entity.getY(), entity.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(),
                8, 0.4D, 0.4D, 0.4D, 0.05D);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.0F, 1.0F);
        Holder<DamageType> holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DAMAGE_TYPE);
        DamageSource source = new DamageSource(holder);
        entity.hurt(source, 10.0F + entity.getMaxHealth() * 0.025F);
    }

    /**
     * 全身盔甲 + 左右手物品的所有附魔等级 +1，每件物品最多生效一次（记在物品的 CUSTOM_DATA 上）。
     * <p>1.21.1 中附魔存放在 {@code DataComponents.ENCHANTMENTS / STORED_ENCHANTMENTS} 组件里，
     * 不再有 {@code Enchantments / StoredEnchantments} NBT 列表；用 {@link ItemEnchantments.Mutable}
     * 逐条把等级 +1 后写回组件，保留原有的 tooltip 显示设置。
     */
    private static void upgradeEnchantments(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            // 1.21.1 的 EquipmentSlot.Type 拆分为 HUMANOID_ARMOR / ANIMAL_ARMOR，isArmor() 覆盖两者
            if (!slot.isArmor() && slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) {
                continue;
            }
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null && customData.copyTag().getBoolean(TAG_UPGRADED)) {
                continue;
            }
            boolean changed = upgradeComponent(stack, DataComponents.ENCHANTMENTS)
                    | upgradeComponent(stack, DataComponents.STORED_ENCHANTMENTS);
            if (changed) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack,
                        tag -> tag.putBoolean(TAG_UPGRADED, true));
            }
        }
    }

    private static boolean upgradeComponent(ItemStack stack, DataComponentType<ItemEnchantments> type) {
        ItemEnchantments enchantments = stack.get(type);
        if (enchantments == null || enchantments.isEmpty()) {
            return false;
        }
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(enchantments);
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            mutable.set(enchantment, enchantments.getLevel(enchantment) + 1);
        }
        stack.set(type, mutable.toImmutable());
        return true;
    }
}
