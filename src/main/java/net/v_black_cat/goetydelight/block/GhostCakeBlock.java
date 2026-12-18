package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v_black_cat.goetydelight.item.ModItems;

import java.util.ArrayList;
import java.util.List;

/**
 * 诡怪蛋糕：初始 4 份，用小刀每切一次少 1 份（最多切 3 片，剩 1 份）；
 * 对它使用幽匿块可恢复 1 份。
 */
public class GhostCakeBlock extends Block {
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, 4);
    private static final int MAX_SERVINGS = 4;
    private static final VoxelShape SHAPE = Shapes.box(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
            15.0D / 16.0D, 9.0D / 16.0D, 15.0D / 16.0D);
    private static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("farmersdelight", "tools/knives"));

    public GhostCakeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SERVINGS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(SERVINGS, MAX_SERVINGS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        int servings = state.getValue(SERVINGS);

        if (held.is(KNIVES)) {
            if (servings <= 1) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            ItemStack slice = new ItemStack(ModItems.GHOST_CAKE_SLICE.get());
            if (!player.getInventory().add(slice)) {
                player.drop(slice, false);
            }
            level.setBlock(pos, state.setValue(SERVINGS, servings - 1), 3);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.6F, 1.0F);
            if (!player.getAbilities().instabuild) {
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.SUCCESS;
        }

        // 幽匿块恢复 1 份
        if (held.is(Items.SCULK) && servings < MAX_SERVINGS) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            level.setBlock(pos, state.setValue(SERVINGS, servings + 1), 3);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL,
                        pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                        12, 0.3D, 0.25D, 0.3D, 0.02D);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        int servings = state.getValue(SERVINGS);
        if (servings >= MAX_SERVINGS) {
            drops.add(new ItemStack(this));
        } else {
            for (int i = 0; i < servings; i++) {
                drops.add(new ItemStack(ModItems.GHOST_CAKE_SLICE.get()));
            }
        }
        return drops;
    }
}
