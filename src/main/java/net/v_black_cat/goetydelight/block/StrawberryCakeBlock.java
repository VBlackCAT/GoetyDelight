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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.item.ModItems;
import net.v_black_cat.goetydelight.util.HiddenPlayerChecker;

import java.util.List;

import static net.v_black_cat.goetydelight.util.TimeConverter.sToTick;

/**
 * 草莓蛋糕：和装了农夫乐事后的原版蛋糕一致 —— 7 份（bites 0..6）。
 * <ul>
 *   <li>空手/普通右键：吃一份（原版蛋糕行为），效果：2 饱食度、3 饱和度、再生 II 15s；</li>
 *   <li>用小刀右键：切下一片「草莓蛋糕切片」，份数 -1（同农夫乐事切蛋糕）；</li>
 *   <li>满 7 份被破坏（工具为小刀）时掉落剩余份数的切片。</li>
 * </ul>
 * 当放置者是 TachibanaHikari 时，放置出来的会是隐藏的「猪咪蛋糕」。
 */
public class StrawberryCakeBlock extends Block {
    public static final int MAX_BITES = 6;
    public static final int FULL_SERVINGS = MAX_BITES + 1;
    public static final IntegerProperty BITES = BlockStateProperties.BITES;
    protected static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("farmersdelight", "tools/knives"));
    /** 2 点饱食度 * 0.75 * 2 = 3 点饱和度 */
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
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        if (player != null && HiddenPlayerChecker.isHiddenPlayer(player) && ModBlocks.ZHUMI_CAKE != null) {
            return ModBlocks.ZHUMI_CAKE.get().defaultBlockState();
        }
        return this.defaultBlockState();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_BITE[state.getValue(BITES)];
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(KNIVES)) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            this.takeSlice(level, pos, state, player);
            return InteractionResult.CONSUME;
        }
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        this.eatBite(level, pos, state, player);
        return InteractionResult.CONSUME;
    }

    /** 空手吃一口（原版蛋糕行为） */
    protected void eatBite(Level level, BlockPos pos, BlockState state, Player player) {
        player.awardStat(Stats.EAT_CAKE_SLICE);
        player.getFoodData().eat(2, SATURATION_MODIFIER);
        this.applyEatEffects(player);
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

    /** 用小刀切下一片 */
    protected void takeSlice(Level level, BlockPos pos, BlockState state, Player player) {
        Block.popResource(level, pos, new ItemStack(this.sliceItem()));
        int bites = state.getValue(BITES);
        if (bites < MAX_BITES) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
        }
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
        player.awardStat(Stats.ITEM_USED.get(player.getMainHandItem().getItem()));
    }

    protected void applyEatEffects(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, sToTick(15), 1));
    }

    protected Item sliceItem() {
        return ModItems.STRAWBERRY_CAKE_SLICE.get();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && tool.is(KNIVES)) {
            int remaining = FULL_SERVINGS - state.getValue(BITES);
            return List.of(new ItemStack(this.sliceItem(), remaining));
        }
        return List.of();
    }
}
