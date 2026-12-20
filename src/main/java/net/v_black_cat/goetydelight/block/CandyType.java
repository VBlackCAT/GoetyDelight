package net.v_black_cat.goetydelight.block;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.init.ModEffects;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.util.BuffUtil;

import static net.v_black_cat.goetydelight.util.TickConverterUtil.minToTick;
import static net.v_black_cat.goetydelight.util.TickConverterUtil.sToTick;

public enum CandyType {
    RED("red", 0xE32636) {
        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(ModItems.RUBY_HARD_CANDY.get());
        }

        @Override
        public void applyEffect(LivingEntity entity) {
            // 与食用红宝石硬糖一致：法术精通、法术时长、再生、滋养、减伤
            BuffUtil.applyBuff(entity, ModBuffTypes.RUBY_HARD_CANDY_DAMAGE_REDUCTION.getId(), 20 * 60 * 10, 0);
            entity.addEffect(new MobEffectInstance(ModEffects.SPELL_MASTERY, minToTick(10), 1));
            entity.addEffect(new MobEffectInstance(ModEffects.SPELL_DURATION, minToTick(10), 1));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, minToTick(3), 1));
            entity.addEffect(new MobEffectInstance(
                    vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT, minToTick(10), 0));
        }
    },
    GREEN("green", 0x57C84D) {
        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(ModItems.GREEN_CANDY.get());
        }

        @Override
        public void applyEffect(LivingEntity entity) {
            // 与食用翡翠硬糖一致：90s 滋养、120s 迅捷 II、60s 法术精通 I
            entity.addEffect(new MobEffectInstance(
                    vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT, sToTick(90), 0));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, sToTick(120), 1));
            entity.addEffect(new MobEffectInstance(ModEffects.SPELL_MASTERY, sToTick(60), 0));
        }
    },
    SHADOW("shadow", 0x3D4FD8) {
        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(ModItems.SHADOW_CRYSTAL_CANDY.get());
        }

        @Override
        public void applyEffect(LivingEntity entity) {
            // 与食用阴影水晶糖一致：120s 寒庇 II、1s 诅咒、5s 再生 IV
            entity.addEffect(new MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.CHILL_HIDE, sToTick(120), 1));
            entity.addEffect(new MobEffectInstance(
                    com.Polarice3.Goety.common.effects.GoetyEffects.CURSED, sToTick(1), 0));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, sToTick(5), 3));
        }
    };

    public final String id;
    public final int color;

    CandyType(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public abstract boolean matches(ItemStack stack);

    public abstract void applyEffect(LivingEntity entity);

    public ItemStack createStack() {
        return switch (this) {
            case RED -> new ItemStack(ModItems.RUBY_HARD_CANDY.get());
            case GREEN -> new ItemStack(ModItems.GREEN_CANDY.get());
            case SHADOW -> new ItemStack(ModItems.SHADOW_CRYSTAL_CANDY.get());
        };
    }

    public static CandyType byId(String id) {
        for (CandyType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }

    public static CandyType fromStack(ItemStack stack) {
        for (CandyType type : values()) {
            if (type.matches(stack)) {
                return type;
            }
        }
        return null;
    }
}
