package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.init.ModBlockEntities;
import net.v_black_cat.goetydelight.util.HiddenPlayerChecker;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;

import java.util.ArrayList;
import java.util.List;

/** 草莓蛋糕：7 份，可空手食用，也可用农夫乐事小刀切片。 */
public class StrawberryCakeBlock extends Block implements EntityBlock {
    public static final int MAX_BITES = 6;
    public static final int FULL_SERVINGS = MAX_BITES + 1;
    public static final IntegerProperty BITES = BlockStateProperties.BITES;
    public static final BooleanProperty ZHUMI = BooleanProperty.create("zhumi");
    public static final BooleanProperty STRAWBERRY = BooleanProperty.create("strawberry");
    protected static final TagKey<Item> KNIVES = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives"));
    protected static final float SATURATION_MODIFIER = 0.75F;

    protected static final VoxelShape[] SHAPE_BY_BITE = new VoxelShape[]{
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(3.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(5.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(7.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(9.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(11.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(13.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D)
    };

    public StrawberryCakeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0)
                .setValue(ZHUMI, false).setValue(STRAWBERRY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES, ZHUMI, STRAWBERRY);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StrawberryCakeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.STRAWBERRY_CAKE_BE.get()) {
            return null;
        }
        return (world, pos, current, entity) ->
                StrawberryCakeBlockEntity.tick(world, pos, current, (StrawberryCakeBlockEntity) entity);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        boolean zhumi = StrawberryCakeVariants.isZhumi(context.getItemInHand())
                || (HiddenPlayerChecker.isHiddenPlayer(player) && context.isSecondaryUseActive());
        return this.defaultBlockState().setValue(ZHUMI, zhumi).setValue(STRAWBERRY, zhumi);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int bites = state.getValue(BITES);
        return state.getValue(ZHUMI)
                ? Block.box(1, 0, 1, 15, 9, 15 - 2 * bites)
                : SHAPE_BY_BITE[bites];
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (hasTopping(state)) {
            takeTopping(level, pos, state, player);
            return level.isClientSide ? ItemInteractionResult.SUCCESS : ItemInteractionResult.CONSUME;
        }
        if (held.is(KNIVES)) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            takeSlice(level, pos, state, player);
            return ItemInteractionResult.CONSUME;
        }
        if (!player.canEat(false)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return eatWithoutItem(state, level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (hasTopping(state)) {
            takeTopping(level, pos, state, player);
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        eatBite(level, pos, state, player);
        return InteractionResult.CONSUME;
    }

    private ItemInteractionResult eatWithoutItem(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        eatBite(level, pos, state, player);
        return ItemInteractionResult.CONSUME;
    }

    protected void eatBite(Level level, BlockPos pos, BlockState state, Player player) {
        player.awardStat(Stats.EAT_CAKE_SLICE);
        player.getFoodData().eat(2, SATURATION_MODIFIER);
        applyEatEffects(state, player);
        int bites = state.getValue(BITES);
        level.gameEvent(player, GameEvent.EAT, pos);
        if (bites < MAX_BITES) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    protected void takeSlice(Level level, BlockPos pos, BlockState state, Player player) {
        Block.popResource(level, pos, sliceStack(sliceVariant(state), 1));
        int bites = state.getValue(BITES);
        if (bites < MAX_BITES) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
        }
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
        player.awardStat(Stats.ITEM_USED.get(player.getMainHandItem().getItem()));
    }

    private static void applyEatEffects(BlockState state, LivingEntity entity) {
        if (state.getValue(ZHUMI)) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60 * 20, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 30 * 20, 2));
        } else {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 15 * 20, 1));
        }
    }

    private static boolean hasTopping(BlockState state) {
        return state.getValue(ZHUMI) && state.getValue(STRAWBERRY);
    }

    private static void takeTopping(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            Block.popResource(level, pos, sliceStack(StrawberryCakeVariants.STRAWBERRY, 1));
            level.setBlock(pos, state.setValue(STRAWBERRY, false), 3);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
    }

    private static int sliceVariant(BlockState state) {
        return state.getValue(ZHUMI) ? StrawberryCakeVariants.ZHUMI : StrawberryCakeVariants.NORMAL;
    }

    private static ItemStack sliceStack(int variant, int count) {
        ItemStack stack = new ItemStack(ModItems.STRAWBERRY_CAKE_SLICE.get(), count);
        StrawberryCakeVariants.setVariant(stack, variant);
        return stack;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && tool.is(KNIVES)) {
            List<ItemStack> drops = new ArrayList<>();
            drops.add(sliceStack(sliceVariant(state), FULL_SERVINGS - state.getValue(BITES)));
            if (hasTopping(state)) {
                drops.add(sliceStack(StrawberryCakeVariants.STRAWBERRY, 1));
            }
            return drops;
        }
        return List.of();
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level,
                                       BlockPos pos, Player player) {
        ItemStack stack = new ItemStack(this);
        StrawberryCakeVariants.setVariant(stack, sliceVariant(state));
        return stack;
    }
}
