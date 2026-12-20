package net.v_black_cat.goetydelight.block;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static net.v_black_cat.goetydelight.util.TickConverterUtil.sToTick;

/**
 * 三色冰淇淋（放置形态）：共 3 份，右键吃掉 1 份，吃完返还玻璃瓶。
 * 第一次食用：210s 夜视、9s 寒庇 III；第二次：110s 迅捷 II、13s 寒庇 II；第三次：50s 急迫 II、20s 寒庇 I。
 */
public class TripleIceCreamBlock extends BaseEntityBlock {
    public static final MapCodec<TripleIceCreamBlock> CODEC = simpleCodec(TripleIceCreamBlock::new);
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, 3);
    private static final VoxelShape SHAPE = Shapes.box(3.0D / 16.0D, 0.0D, 4.0D / 16.0D,
            13.0D / 16.0D, 11.0D / 16.0D, 12.0D / 16.0D);

    public TripleIceCreamBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SERVINGS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(SERVINGS, 3);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        // 模型由 TripleIceCreamRenderer 绘制（需要任意角度旋转）
        return RenderShape.INVISIBLE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TripleIceCreamBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        eatServing(state, level, pos, player);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        eatServing(state, level, pos, player);
        return InteractionResult.CONSUME;
    }

    /** 吃掉一份（仅服务端调用）。 */
    private void eatServing(BlockState state, Level level, BlockPos pos, Player player) {
        int servings = state.getValue(SERVINGS);
        // 3 份 -> 第 1 次食用，2 份 -> 第 2 次，1 份 -> 第 3 次
        applyServingEffects(player, 4 - servings);
        if (servings <= 1) {
            level.removeBlock(pos, false);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(bottle)) {
                player.drop(bottle, false);
            }
        } else {
            level.setBlock(pos, state.setValue(SERVINGS, servings - 1), 3);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        int servings = state.getValue(SERVINGS);
        ItemStack stack = new ItemStack(this);
        if (servings < 3) {
            // 剩余份数对应剩余可食用次数
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("Bites", 3 - servings));
        }
        return List.of(stack);
    }

    /** 第 {@code stage}（1..3）次食用的效果。 */
    public static void applyServingEffects(LivingEntity entity, int stage) {
        switch (stage) {
            case 1 -> {
                entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, sToTick(210), 0));
                entity.addEffect(new MobEffectInstance(GoetyEffects.CHILL_HIDE, sToTick(9), 2));
            }
            case 2 -> {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, sToTick(110), 1));
                entity.addEffect(new MobEffectInstance(GoetyEffects.CHILL_HIDE, sToTick(13), 1));
            }
            case 3 -> {
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, sToTick(50), 1));
                entity.addEffect(new MobEffectInstance(GoetyEffects.CHILL_HIDE, sToTick(20), 0));
            }
            default -> {
            }
        }
    }
}
