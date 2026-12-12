package net.v_black_cat.goetydelight.block;

import com.Polarice3.Goety.api.items.magic.ITotem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.item.ModItems;
import net.v_black_cat.goetydelight.util.BuffUtil;

public enum CandyType {
    RED("red", 0xE32636) {
        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(ModItems.RUBY_HARD_CANDY.get());
        }

        @Override
        public void applyEffect(LivingEntity entity) {
            BuffUtil.applyBuff(entity, ModBuffTypes.RUBY_HARD_CANDY_DAMAGE_REDUCTION.getId(), 20 * 60, 0);
        }
    },
    GREEN("green", 0x57C84D) {
        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(ModItems.GREEN_CANDY.get());
        }

        @Override
        public void applyEffect(LivingEntity entity) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 30, 0));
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
        return new ItemStack(this == RED ? ModItems.RUBY_HARD_CANDY.get() : ModItems.GREEN_CANDY.get());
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
