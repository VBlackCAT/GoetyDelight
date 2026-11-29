package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.item.food.CakeItem;

public class RoyalCakeBlock extends Block {
    public static final DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    // 扩展到 0-9，共 10 个 servings 状态
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 9);
    protected static final VoxelShape[] BASE_SHAPES = new VoxelShape[]{
            rotateVoxelShape90Clockwise(makeShape0()),
            rotateVoxelShape90Clockwise(makeShape1()),
            rotateVoxelShape90Clockwise(makeShape2()),
            rotateVoxelShape90Clockwise(makeShape3()),
            rotateVoxelShape90Clockwise(makeShape4()),
            rotateVoxelShape90Clockwise(makeShape5()),
            rotateVoxelShape90Clockwise(makeShape6()),
            rotateVoxelShape90Clockwise(makeShape7()),
            rotateVoxelShape90Clockwise(makeShape8()),
            rotateVoxelShape90Clockwise(makeShape9())
    };

    /** [servings][facing 0..3]，避免每次 getShape 都旋转 VoxelShape。 */
    private static final VoxelShape[][] SHAPES = new VoxelShape[10][4];

    static {
        for (int servings = 0; servings < BASE_SHAPES.length; servings++) {
            VoxelShape shape = BASE_SHAPES[servings];
            for (int facing = 0; facing < 4; facing++) {
                SHAPES[servings][facing] = shape;
                shape = rotateVoxelShape90Clockwise(shape);
            }
        }
    }

    public static VoxelShape rotateVoxelShape90Clockwise(VoxelShape originalShape) {
        return originalShape.toAabbs().stream()
                .map(aabb -> rotateAABB90Clockwise(aabb))
                .reduce(Shapes.empty(), Shapes::or);
    }

    private static VoxelShape rotateAABB90Clockwise(AABB aabb) {
        double newMinX = 1 - aabb.maxZ;
        double newMinZ = aabb.minX;
        double newMaxX = 1 - aabb.minZ;
        double newMaxZ = aabb.maxX;
        double newMinY = aabb.minY;
        double newMaxY = aabb.maxY;
        return Shapes.create(new AABB(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ));
    }

    static VoxelShape makeShape0(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape1(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape2(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape3(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape4(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape5(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.49375, 0.86875, 0.86875, 0.86875), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape6(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.49375, 0.86875, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.49375, 0.50625, 0.86875, 0.86875), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape7(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.49375, 0.86875, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.49375, 0.50625, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.13125, 0.86875, 0.86875, 0.50625), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape8(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.49375, 0.86875, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.13125, 0.50625, 0.86875, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.49375, 0.50625, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.13125, 0.86875, 0.86875, 0.50625), BooleanOp.OR);
        return shape;
    }

    static VoxelShape makeShape9(){
        VoxelShape shape = Shapes.empty();
        // 底层四块
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.00625, 0.50625, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.00625, 0.05625, 0.49375, 0.50625, 0.49375, 0.99375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.00625, 0.99375, 0.49375, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.05625, 0.49375, 0.99375, 0.49375, 0.99375), BooleanOp.OR);
        // 底板
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.0625, 1), BooleanOp.OR);
        // 上层四块
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.49375, 0.86875, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.13125, 0.50625, 0.86875, 0.50625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.13125, 0.49375, 0.49375, 0.50625, 0.86875, 0.86875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.49375, 0.49375, 0.13125, 0.86875, 0.86875, 0.50625), BooleanOp.OR);
        // 顶部装饰（grand_turban 对应的顶块）
        shape = Shapes.join(shape, Shapes.box(0.1875, 0.915625, 0.1875, 0.8125, 1.290625, 0.8125), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.1875, 0.8375, 0.1875, 0.8125, 0.9625, 0.8125), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.375, 0.946875, 0.15625, 0.625, 1.259375, 0.21875), BooleanOp.OR);
        return shape;
    }

    public RoyalCakeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SERVINGS, 9));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int servings = state.getValue(SERVINGS);
        int facing = Math.floorMod(state.getValue(FACING).get2DDataValue(), 4);
        return SHAPES[servings][facing];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack heldStack = player.getItemInHand(hand);
        if (heldStack.isEmpty()) {
            // 空手交给 useWithoutItem 处理
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!isKnife(heldStack)) {
            // 手持其他物品时不触发徒手取餐，交还给物品自身的逻辑（如放置方块）
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        return takeServing(level, pos, state, player, hand);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return takeServingByHand(level, pos, state, player, InteractionHand.MAIN_HAND);
    }

    private boolean isKnife(ItemStack stack) {
        return stack.is(TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives")));
    }

    private static ItemStack getGrandTurban() {
        return new ItemStack(com.Polarice3.Goety.common.items.ModItems.GRAND_TURBAN.get());
    }

    protected ItemInteractionResult takeServing(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
        int servings = state.getValue(SERVINGS);

        if (servings == 0) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.8F, 0.8F);
            return ItemInteractionResult.SUCCESS;
        }

        // servings == 9 时返还 grand_turban，其它情况返还蛋糕片
        ItemStack result = (servings == 9) ? getGrandTurban() : new ItemStack(ModItems.CAKE.get());
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }

        int newServings = servings - 1;
        BlockState newState = state.setValue(SERVINGS, newServings);

        if (newServings <= 0) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, newState, 3);
        }

        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

        ItemStack tool = player.getItemInHand(hand);
        if (!player.getAbilities().instabuild) {
            tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }

        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SERVINGS);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(SERVINGS);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    protected InteractionResult takeServingByHand(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
        int servings = state.getValue(SERVINGS);

        if (servings == 0) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.8F, 0.8F);
            return InteractionResult.SUCCESS;
        }

        if (servings == 9) {
            // 最顶层（grand_turban）直接拾取进背包
            ItemStack turban = getGrandTurban();
            if (!player.getInventory().add(turban)) {
                player.drop(turban, false);
            }
        } else {
            // 其它情况正常吃掉蛋糕片
            ItemStack cakeSlice = new ItemStack(ModItems.CAKE.get());
            ItemStack resultStack = cakeSlice.copy();
            ((CakeItem) ModItems.CAKE.get()).finishUsingItem(resultStack, level, player);
        }

        int newServings = servings - 1;
        if (newServings <= 0) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(SERVINGS, newServings), 3);
        }

        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }
}
