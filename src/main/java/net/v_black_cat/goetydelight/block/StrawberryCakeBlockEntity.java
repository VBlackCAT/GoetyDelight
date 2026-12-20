package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.init.ModBlockEntities;

/** 方块实体 NBT 的 zhumi 字段允许编辑已放置蛋糕的变种。 */
public class StrawberryCakeBlockEntity extends BlockEntity implements Nameable {
    private boolean zhumi;

    public StrawberryCakeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRAWBERRY_CAKE_BE.get(), pos, state);
        zhumi = state.getValue(StrawberryCakeBlock.ZHUMI);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, StrawberryCakeBlockEntity entity) {
        if (state.getValue(StrawberryCakeBlock.ZHUMI) != entity.zhumi) {
            level.setBlock(pos, state.setValue(StrawberryCakeBlock.ZHUMI, entity.zhumi)
                    .setValue(StrawberryCakeBlock.STRAWBERRY, entity.zhumi), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("zhumi", zhumi);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("zhumi")) {
            zhumi = tag.getBoolean("zhumi");
        }
    }

    @Override
    public Component getName() {
        return Component.translatable(getBlockState().getValue(StrawberryCakeBlock.ZHUMI)
                ? "block.goetydelight.zhumi_cake" : "block.goetydelight.strawberry_cake");
    }

    @Override
    public Component getCustomName() {
        return getBlockState().getValue(StrawberryCakeBlock.ZHUMI) ? getName() : null;
    }
}
