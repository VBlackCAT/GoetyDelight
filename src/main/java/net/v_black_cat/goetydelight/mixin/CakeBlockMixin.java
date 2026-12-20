package net.v_black_cat.goetydelight.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.event.SkyCakeEvents;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 给原版蛋糕注入 tick 逻辑：在 y≥255 放置的蛋糕会通过计划 tick 触发天空蛋糕的获取判定。
 * （原版 {@link CakeBlock} 本身没有 tick 逻辑，这里补上对 {@code BlockBehaviour#tick} 的覆盖。）
 */
@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin {
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (pos.getY() >= 255) {
            SkyCakeEvents.onCakeTick(level, pos, random);
        }
    }
}
