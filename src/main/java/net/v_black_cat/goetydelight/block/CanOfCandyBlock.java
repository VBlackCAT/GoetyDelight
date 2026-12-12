package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemHandlerHelper;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;
import org.jetbrains.annotations.Nullable;

public class CanOfCandyBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.box(4.0D / 16.0D, 0.0D, 4.0D / 16.0D,
            12.0D / 16.0D, 11.0D / 16.0D, 12.0D / 16.0D);

    public CanOfCandyBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CanOfCandyBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CanOfCandyBlockEntity be)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        CandyType type = CandyType.fromStack(stack);
        if (type == null) {
            return InteractionResult.PASS;
        }
        if (be.isFull()) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            be.addCandy(type);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public java.util.List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        java.util.List<ItemStack> drops = new java.util.ArrayList<>();
        net.minecraft.server.level.ServerLevel level = params.getLevel();
        if (level != null) {
            net.minecraft.world.phys.Vec3 origin = params.getParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
            if (origin != null && level.getBlockEntity(BlockPos.containing(origin)) instanceof CanOfCandyBlockEntity candy) {
                drops.add(CanOfCandyBlockItem.createWithCandies(candy.getCandies()));
                return drops;
            }
        }
        drops.add(new ItemStack(this));
        return drops;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    }
}
