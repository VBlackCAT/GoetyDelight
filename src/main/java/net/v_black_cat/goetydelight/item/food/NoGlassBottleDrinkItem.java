package net.v_black_cat.goetydelight.item.food;

import vectorwing.farmersdelight.common.item.DrinkableItem;

/**
 * 无容器返还的饮品基类（喝完不留瓶子）。
 *
 * <p>不使用 {@code craftRemainder} 即可：{@link DrinkableItem} 在食用后调用
 * {@code getCraftingRemainingItem()} 得到 {@link net.minecraft.world.item.ItemStack#EMPTY}，
 * 随后 {@code Inventory.add(EMPTY)} 返回 false 且 {@code Player.drop(EMPTY)} 直接返回 null，
 * 因此不会产生任何返还物，也不会掉落空物品。
 */
public class NoGlassBottleDrinkItem extends DrinkableItem {
    public NoGlassBottleDrinkItem(Properties pProperties) {
        super(pProperties);
    }
}
