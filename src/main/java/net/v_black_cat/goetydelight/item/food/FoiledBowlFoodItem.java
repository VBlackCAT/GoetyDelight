package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.item.ConsumableItem;

/**
 * 附魔光效的碗装食物。
 *
 * <p>碗的返还由 {@link ConsumableItem} 通过 {@code craftRemainder} 处理，本类只负责光效。
 */
public class FoiledBowlFoodItem extends ConsumableItem {
    public FoiledBowlFoodItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
