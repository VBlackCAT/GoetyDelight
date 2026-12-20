package net.v_black_cat.goetydelight.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * 草莓蛋糕系列物品的 NBT 变种。
 * <p>
 * 物品使用布尔字段 {@code zhumi}/{@code strawberry} 区分模型和行为，和方块实体的
 * {@code zhumi} 字段保持一致：
 * <ul>
 *   <li>草莓蛋糕：无 = 普通，{@code zhumi:1b} = 猪咪蛋糕</li>
 *   <li>草莓蛋糕切片：无 = 普通切片，{@code zhumi:1b} = 猪咪蛋糕切片，{@code strawberry:1b} = 草莓</li>
 * </ul>
 * 旧版的 {@code CustomModelData} 仍然兼容；如果存在语义 NBT 字段，则优先使用语义字段。
 * 这样物品和放置后的方块都不需要为变种单独注册。
 */
public final class StrawberryCakeVariants {
    public static final int NORMAL = 0;
    public static final int ZHUMI = 1;
    public static final int STRAWBERRY = 2;

    private static final String CUSTOM_MODEL_DATA = "CustomModelData";
    private static final String TAG_ZHUMI = "zhumi";
    private static final String TAG_STRAWBERRY = "strawberry";

    private StrawberryCakeVariants() {
    }

    public static int getVariant(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return NORMAL;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return NORMAL;
        }
        if (tag.contains(TAG_ZHUMI) || tag.contains(TAG_STRAWBERRY)) {
            if (readFlag(tag, TAG_ZHUMI)) {
                return ZHUMI;
            }
            if (readFlag(tag, TAG_STRAWBERRY)) {
                return STRAWBERRY;
            }
            return NORMAL;
        }
        return tag.getInt(CUSTOM_MODEL_DATA);
    }

    private static boolean readFlag(CompoundTag tag, String key) {
        return tag.getBoolean(key) || tag.getInt(key) != 0;
    }

    public static boolean isZhumi(ItemStack stack) {
        return getVariant(stack) == ZHUMI;
    }

    public static boolean isStrawberry(ItemStack stack) {
        return getVariant(stack) == STRAWBERRY;
    }

    public static void setVariant(ItemStack stack, int variant) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (variant == NORMAL) {
            if (tag != null) {
                tag.remove(CUSTOM_MODEL_DATA);
                tag.remove(TAG_ZHUMI);
                tag.remove(TAG_STRAWBERRY);
            }
            return;
        }
        CompoundTag target = stack.getOrCreateTag();
        target.remove(CUSTOM_MODEL_DATA);
        target.remove(TAG_ZHUMI);
        target.remove(TAG_STRAWBERRY);
        if (variant == ZHUMI) {
            target.putBoolean(TAG_ZHUMI, true);
        } else if (variant == STRAWBERRY) {
            target.putBoolean(TAG_STRAWBERRY, true);
        }
    }
}
