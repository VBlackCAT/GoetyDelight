package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;

public class StrawberryCakeBlockItem extends BlockItem {
    public StrawberryCakeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return StrawberryCakeVariants.isZhumi(stack)
                ? "block.goetydelight.zhumi_cake" : super.getDescriptionId(stack);
    }
}
