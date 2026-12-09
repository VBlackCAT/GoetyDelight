package net.v_black_cat.goetydelight.item.food;

import vectorwing.farmersdelight.common.item.DrinkableItem;

/**
 * 通用饮品（带 Buff 数据组件）。
 *
 * <p>使用动画、时长、音效与玻璃瓶返还全部由 {@link DrinkableItem} 提供。
 * Buff 的施加逻辑已迁移到 {@code item.CustomDrinkItem}，本类仅保留为兼容壳。
 *
 * @deprecated 与 {@code net.v_black_cat.goetydelight.item.CustomDrinkItem} 重名且功能重复，
 *             待确认无引用后删除。
 */
@Deprecated
public class CustomDrinkItem extends DrinkableItem {
    public CustomDrinkItem(Properties properties) {
        super(properties);
    }
}
