package net.v_black_cat.goetydelight.item.food;

import vectorwing.farmersdelight.common.item.DrinkableItem;

/**
 * 玻璃瓶装饮品基类。
 *
 * <p>玻璃瓶的返还由 {@link DrinkableItem}（继承自 {@code ConsumableItem}）通过
 * {@code craftRemainder} 统一处理，因此注册时声明 {@code craftRemainder(Items.GLASS_BOTTLE)} 即可。
 * 使用动画（DRINK）、使用时长（32 tick）、饮用音效均由 {@code DrinkableItem} 提供。
 */
public class GlassBottleFoodItem extends DrinkableItem {
    public GlassBottleFoodItem(Properties pProperties) {
        super(pProperties);
    }
}
