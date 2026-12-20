package net.v_black_cat.goetydelight.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** 语义标记优先于旧版 CustomModelData 对应的数据组件。 */
public final class StrawberryCakeVariants {
    public static final int NORMAL = 0;
    public static final int ZHUMI = 1;
    public static final int STRAWBERRY = 2;

    private StrawberryCakeVariants() {}

    public static int getVariant(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains("zhumi") || tag.contains("strawberry")) {
                return tag.getInt("zhumi") != 0 ? ZHUMI
                        : tag.getInt("strawberry") != 0 ? STRAWBERRY : NORMAL;
            }
        }
        var legacy = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return legacy == null ? NORMAL : legacy.value();
    }

    public static boolean isZhumi(ItemStack stack) {
        return getVariant(stack) == ZHUMI;
    }

    public static boolean isStrawberry(ItemStack stack) {
        return getVariant(stack) == STRAWBERRY;
    }

    public static void setVariant(ItemStack stack, int variant) {
        stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        if (variant == NORMAL && !stack.has(DataComponents.CUSTOM_DATA)) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove("zhumi");
            tag.remove("strawberry");
            if (variant == ZHUMI) {
                tag.putBoolean("zhumi", true);
            } else if (variant == STRAWBERRY) {
                tag.putBoolean("strawberry", true);
            }
        });
    }
}
