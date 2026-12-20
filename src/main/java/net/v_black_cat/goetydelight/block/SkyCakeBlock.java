package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.event.SkyCakeEvents;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.List;

/**
 * 天空蛋糕：4 份，右键食用 1 份；满份（4）被破坏时掉落自身，否则不掉落。
 * 每份食用后：天气随机切换（晴/雨），5s 上浮 10 格，随后 1 分钟鞘翅 + 持续三级烟花推进。
 * <p>若蛋糕在晴天被雷劈过（charged=true），下次食用改为雷雨天气，
 * 上浮期间每 0.1s 挨一道雷（共 50 道），结束后全身盔甲 + 左右手物品附魔等级各 +1（每件物品仅一次）。
 */
public class SkyCakeBlock extends Block {
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, 4);
    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
    private static final int MAX_SERVINGS = 4;
    private static final VoxelShape SHAPE = Shapes.box(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
            15.0D / 16.0D, 9.0D / 16.0D, 15.0D / 16.0D);

    public SkyCakeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SERVINGS, CHARGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(SERVINGS, MAX_SERVINGS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /**
     * 1.21.1 空手右键走 useWithoutItem；手持物品右键走 useItemOn。
     * 两条路径都直接吃一份，保持与原版 1.20.1 {@code use(...)} 一致（方块优先于手持物品）。
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        consumeServing(serverLevel, state, pos, player);
        return InteractionResult.CONSUME;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        consumeServing(serverLevel, state, pos, player);
        return ItemInteractionResult.CONSUME;
    }

    private void consumeServing(ServerLevel serverLevel, BlockState state, BlockPos pos, Player player) {
        int servings = state.getValue(SERVINGS);
        boolean charged = state.getValue(CHARGED);

        // 天气：被雷劈过 -> 雷雨；否则 晴天/普通雨天 随机
        if (charged) {
            serverLevel.setWeatherParameters(0, 6000, true, true);
        } else if (serverLevel.random.nextBoolean()) {
            serverLevel.setWeatherParameters(6000, 0, false, false);
        } else {
            serverLevel.setWeatherParameters(0, 6000, true, false);
        }

        // 5s 上浮约 10 格：直接用原版飘浮 II（100 tick），结束后由效果过期事件接鞘翅 buff
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100, 1, false, false, false));
        player.getPersistentData().putBoolean(SkyCakeEvents.LIFT_TAG, true);
        if (charged) {
            // 雷雨版：上浮期间每 2 tick 一道雷，共 50 道
            BuffUtil.applyBuff(player, ModBuffTypes.SKY_CAKE_STORM_LIFT, 100, 0);
        }

        if (servings <= 1) {
            serverLevel.removeBlock(pos, false);
        } else {
            serverLevel.setBlock(pos, state.setValue(SERVINGS, servings - 1).setValue(CHARGED, false), 3);
        }
        serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        if (state.getValue(SERVINGS) >= MAX_SERVINGS) {
            return List.of(new ItemStack(this));
        }
        return List.of();
    }
}
