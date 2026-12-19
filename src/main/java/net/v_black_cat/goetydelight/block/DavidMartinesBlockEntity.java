package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 大卫·马丁内斯（放置形态）的方块实体，仅用于 BER 渲染。
 */
public class DavidMartinesBlockEntity extends BlockEntity {
    public DavidMartinesBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DAVID_MARTINES_BE.get(), pos, state);
    }
}
