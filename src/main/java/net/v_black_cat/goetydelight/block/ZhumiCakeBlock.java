package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.item.ModItems;

import java.util.ArrayList;
import java.util.List;

import static net.v_black_cat.goetydelight.util.TimeConverter.sToTick;

/**
 * 猪咪蛋糕：草莓蛋糕的隐藏变种（仅当放置者是 TachibanaHikari 时出现）。
 * 共 8 次装取：先拿走顶上的草莓，再按普通蛋糕逻辑切/吃 7 份。
 */
public class ZhumiCakeBlock extends StrawberryCakeBlock {
    public static final BooleanProperty STRAWBERRY = BooleanProperty.create("strawberry");

    public ZhumiCakeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0).setValue(STRAWBERRY, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STRAWBERRY);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int bites = state.getValue(BITES);
        return Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D - 2.0D * bites);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(STRAWBERRY)) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            // 装取的第一步：拿走蛋顶的草莓
            Block.popResource(level, pos, new ItemStack(ModItems.STRAWBERRY.get()));
            level.setBlock(pos, state.setValue(STRAWBERRY, false), 3);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return InteractionResult.CONSUME;
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    protected void applyEatEffects(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(60), 1));
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, sToTick(30), 2));
    }

    @Override
    protected Item sliceItem() {
        return ModItems.ZHUMI_CAKE_SLICE.get();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && tool.is(KNIVES)) {
            List<ItemStack> drops = new ArrayList<>();
            int remaining = FULL_SERVINGS - state.getValue(BITES);
            if (remaining > 0) {
                drops.add(new ItemStack(this.sliceItem(), remaining));
            }
            if (state.getValue(STRAWBERRY)) {
                drops.add(new ItemStack(ModItems.STRAWBERRY.get()));
            }
            return drops;
        }
        return List.of();
    }
}
