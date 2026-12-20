package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.init.ModBlockEntities;

/**
 * 三色冰淇淋方块实体（只用于 BER 渲染，没有额外数据）。
 */
public class TripleIceCreamBlockEntity extends BlockEntity {
    public TripleIceCreamBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRIPLE_ICE_CREAM_BE.get(), pos, state);
    }
}
