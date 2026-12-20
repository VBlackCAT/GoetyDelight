package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;
import net.minecraft.world.level.block.Block;

/**
 * 草莓蛋糕的方块物品。
 * <p>
 * 普通物品仍是“草莓蛋糕”；带 {@code zhumi:1b}（或旧版 {@code CustomModelData:1}）的
 * NBT 变种显示为“猪咪蛋糕”。
 */
public class StrawberryCakeBlockItem extends BlockItem {
    public StrawberryCakeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        if (StrawberryCakeVariants.isZhumi(stack)) {
            return "block.goetydelight.zhumi_cake";
        }
        return super.getDescriptionId(stack);
    }
}
