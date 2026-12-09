package net.v_black_cat.goetydelight.item.food;

import vectorwing.farmersdelight.common.item.ConsumableItem;

/**
 * 锅装食物基类（吃完返还烹饪锅）。
 *
 * <p>锅的返还由 {@link ConsumableItem} 通过 {@code craftRemainder} 处理：
 * 注册时声明 {@code craftRemainder(COOKING_POT.get())} 即可，无需任何代码。
 *
 * <p><b>注意：本类当前无任何注册项使用</b>（原有唯一引用已移除），
 * 保留仅为后续可能的锅装食物预留。若无计划使用请删除。
 */
public class PotFoodItem extends ConsumableItem {
    public PotFoodItem(Properties pProperties) {
        super(pProperties);
    }
}
