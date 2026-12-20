package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 草莓蛋糕的方块实体，保存 NBT 变种标记（猪咪蛋糕）。
 * <p>
 * 外观和交互由 {@link StrawberryCakeBlock} 的 blockstate 驱动；这里保存 NBT 变种数据，
 * 并在被 NBT 编辑器修改后通过 tick 同步回 blockstate。
 */
public class StrawberryCakeBlockEntity extends BlockEntity implements Nameable {
    private boolean zhumi;

    public StrawberryCakeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRAWBERRY_CAKE_BE.get(), pos, state);
        this.zhumi = state.hasProperty(StrawberryCakeBlock.ZHUMI)
                && state.getValue(StrawberryCakeBlock.ZHUMI);
    }

    public boolean isZhumi() {
        return zhumi;
    }

    /**
     * 把方块实体里被 NBT 编辑器改过的 {@code zhumi} 字段同步回 blockstate，
     * 否则模型仍然会使用普通草莓蛋糕的 blockstate。
     */
    public static void tick(Level level, BlockPos pos, BlockState state, StrawberryCakeBlockEntity entity) {
        if (level.isClientSide || !state.hasProperty(StrawberryCakeBlock.ZHUMI)) {
            return;
        }
        if (state.getValue(StrawberryCakeBlock.ZHUMI) == entity.zhumi) {
            return;
        }

        BlockState newState = state.setValue(StrawberryCakeBlock.ZHUMI, entity.zhumi);
        if (entity.zhumi) {
            // NBT 改成猪咪蛋糕时默认补上顶部草莓，和 Shift 放置的猪咪蛋糕一致。
            newState = newState.setValue(StrawberryCakeBlock.STRAWBERRY, true);
        } else {
            newState = newState.setValue(StrawberryCakeBlock.STRAWBERRY, false);
        }
        level.setBlock(pos, newState, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("zhumi", zhumi);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("zhumi")) {
            this.zhumi = tag.getBoolean("zhumi");
        }
    }

    @Override
    public Component getName() {
        return Component.translatable(zhumi
                ? "block.goetydelight.zhumi_cake"
                : "block.goetydelight.strawberry_cake");
    }

    @Override
    public boolean hasCustomName() {
        return zhumi;
    }

    @Override
    public @org.jetbrains.annotations.Nullable Component getCustomName() {
        return zhumi ? getName() : null;
    }
}
