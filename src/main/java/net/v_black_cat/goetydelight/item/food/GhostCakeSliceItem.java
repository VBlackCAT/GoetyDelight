package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.item.Item;
import net.v_black_cat.goetydelight.api.ISoulFood;

/**
 * 诡怪蛋糕切片：食用后恢复 450 点灵魂能量（其余效果由 FoodProperties 提供）。
 */
public class GhostCakeSliceItem extends Item implements ISoulFood {
    private static final int SOUL_VALUE = 450;

    public GhostCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getSoulValue() {
        return SOUL_VALUE;
    }
}
