package net.v_black_cat.goetydelight.item.food;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public class FlattenedHaoZiItem extends ConsumableItem {
    public FlattenedHaoZiItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.goetydelight.flattened_hao_zi"));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
