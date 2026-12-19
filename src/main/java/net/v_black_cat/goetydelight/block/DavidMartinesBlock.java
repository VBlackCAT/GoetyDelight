package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.item.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 大卫·马丁内斯（放置形态）：一杯饮料。
 * 模型由 BER 用基岩版模型系统绘制（支持三轴任意角度旋转）。
 */
public class DavidMartinesBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.box(
            4.0D / 16.0D, 0.0D, 5.0D / 16.0D,
            10.0D / 16.0D, 13.5D / 16.0D, 11.0D / 16.0D);

    public DavidMartinesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DavidMartinesBlockEntity(pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(ModItems.DAVID_MARTINES.get()));
    }
}
