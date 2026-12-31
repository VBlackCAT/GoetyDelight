package net.v_black_cat.goetydelight.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.event.SkyCakeEvents;
import net.v_black_cat.goetydelight.event.SkyCakePlacementData;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 给原版蛋糕注入 tick 逻辑：在 y≥255 放置的蛋糕会通过计划 tick 触发天空蛋糕的获取判定。
 * （原版 {@link CakeBlock} 本身没有 tick 逻辑，这里补上对 {@code BlockBehaviour#tick} 的覆盖。）
 */
@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin extends Block {
    protected CakeBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        // 被吃完、破坏或替换后，原版会跳过已安排的蛋糕 tick。
        if (pos.getY() >= 255 && state.is(Blocks.CAKE) && !next.is(Blocks.CAKE)
                && level instanceof ServerLevel server) {
            SkyCakePlacementData.get(server).remove(pos);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (pos.getY() >= 255) {
            SkyCakeEvents.onCakeTick(level, pos, random);
        }
    }
}
