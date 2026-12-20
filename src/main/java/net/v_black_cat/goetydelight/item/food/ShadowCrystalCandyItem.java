package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

/**
 * 阴影水晶糖：饱食度为 0，但额外补 3 点饱和度；效果由 FoodProperties 提供。
 */
public class ShadowCrystalCandyItem extends ConsumableItem {
    private static final float EXTRA_SATURATION = 3.0F;

    public ShadowCrystalCandyItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player) {
            player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + EXTRA_SATURATION);
        }
        return result;
    }
}
