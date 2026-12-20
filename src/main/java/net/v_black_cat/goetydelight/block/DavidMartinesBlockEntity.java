package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.init.ModBlockEntities;

/** 大卫·马丁内斯放置形态的渲染用方块实体。 */
public class DavidMartinesBlockEntity extends BlockEntity {
    public DavidMartinesBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DAVID_MARTINES_BE.get(), pos, state);
    }
}
