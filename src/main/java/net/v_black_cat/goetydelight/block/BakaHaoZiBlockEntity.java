package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.init.ModBlockEntities;

/**
 * 笨蛋耗子玩偶方块实体：额外提供无限水。
 */
public class BakaHaoZiBlockEntity extends CustomDollBlockEntity {

    private final InfiniteWaterTank waterTank = new InfiniteWaterTank();

    public BakaHaoZiBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.BAKAHAOZI_BE.get(), pos, state);
    }

    public BakaHaoZiBlockEntity(BlockEntityType<?> entityType, BlockPos pos, BlockState state) {
        super(entityType, pos, state);
    }

    public InfiniteWaterTank getWaterTank() {
        return waterTank;
    }
}
