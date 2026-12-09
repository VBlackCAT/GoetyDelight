package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

/**
 * 碗装食物基类。
 *
 * <p>碗的返还由 {@code ConsumableItem} 统一处理：它会在食用后调用
 * {@code stack.getCraftingRemainingItem()}，也就是读取物品的 {@code craftRemainder} 属性。
 * 因此碗装食物只需在注册时声明 {@code craftRemainder(Items.BOWL)}，本类不再需要任何代码。
 *
 * <p>保留此类是为了让注册处语义清晰（以及给后续可能的碗装食物共性逻辑留位置）。
 */
public class BowlFoodItem extends ConsumableItem {
    public BowlFoodItem(Properties pProperties) {
        super(pProperties);
    }
}
