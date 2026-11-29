package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

import com.mojang.serialization.MapCodec;

import javax.annotation.Nullable;

/**
 * 笨蛋耗子玩偶变体：对流体容器交互时提供无限水，其余行为与普通玩偶一致。
 */
public class BakaHaoZiDollBlock extends DollBlock {

    public static final MapCodec<BakaHaoZiDollBlock> CODEC =
            simpleCodec(properties -> new BakaHaoZiDollBlock());

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BakaHaoZiBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
                                              Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof BakaHaoZiBlockEntity bakaHaoZi
                    && FluidUtil.interactWithFluidHandler(player, hand, bakaHaoZi.getWaterTank())) {
                return ItemInteractionResult.SUCCESS;
            }
        }
        // 未持有流体容器：走普通玩偶交互（音符粒子 + 音效）
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
