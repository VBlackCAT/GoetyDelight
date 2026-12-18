package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(GoetyDelight.MODID, "sky_cake_lightning"));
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
     * 全身盔甲 + 左右手物品的所有附魔等级 +1，每件物品最多生效一次（记在物品 NBT 上）。
     */
    private static void upgradeEnchantments(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.ARMOR
                    && slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) {
                continue;
            }
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag tag = stack.getTag();
            if (tag != null && tag.getBoolean(TAG_UPGRADED)) {
                continue;
            }
            boolean changed = upgradeList(stack, "Enchantments") | upgradeList(stack, "StoredEnchantments");
            if (changed) {
                stack.getOrCreateTag().putBoolean(TAG_UPGRADED, true);
            }
        }
    }

    private static boolean upgradeList(ItemStack stack, String key) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(key, Tag.TAG_LIST)) {
            return false;
        }
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag enchantment = list.getCompound(i);
            enchantment.putShort("lvl", (short) (enchantment.getShort("lvl") + 1));
        }
        return true;
    }
}
