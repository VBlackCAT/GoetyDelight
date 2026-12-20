package net.v_black_cat.goetydelight.item.food;

import vectorwing.farmersdelight.common.item.ConsumableItem;

/**
 * 翡翠硬糖（原绿糖果）。
 * <p>
 * 食用效果（3 饱食度 / 4.5 饱和度 / 90s 滋养 / 120s 迅捷 II / 60s 法术精通 I）
 * 由 {@code ModItems} 里的 FoodProperties 统一提供，这里不再额外加效果。
 */
public class GreenCandyItem extends ConsumableItem {
    public GreenCandyItem(Properties properties) {
        super(properties);
    }
}
