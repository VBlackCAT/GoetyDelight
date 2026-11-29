package net.v_black_cat.goetydelight.compat.goetyrevelation;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.v_black_cat.goetydelight.block.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.Polarice3.Goety.common.items.ModItems.*;

/**
 * 大师烹饪仪式
 */
public class MasterDelightRitualType implements IRitualType {

    @Override
    public String getName() {
        return "master_culinary";
    }

    @Override
    public ItemStack getJeiIcon() {
        return new ItemStack(RevelationCompatRegistry.APOCALYPTIUM_POT.get());
    }

    @Override
    public boolean getRequirement(RitualBlockEntity tileEntity, BlockPos pos, Level level) {
        return checkMasterRequirements(pos, level);
    }

    @Override
    public boolean getRequirement(RitualBlockEntity pTileEntity, @Nullable Player pPlayer, BlockPos pPos, Level pLevel) {
        return checkMasterRequirements(pPos, pLevel);
    }

    /**
     * 大师烹饪仪式方块要求。
     *
     * <p>上位方块替代：暗夜炉灶可替代阴影炉灶，神灵金属锅可替代诅咒金属锅。
     * 两种上位方块本身就是仪式必需方块，因此升级后无需再额外摆放一份下位方块。</p>
     */
    private boolean checkMasterRequirements(BlockPos pos, Level level) {
        if (!GoetyRevelationCompat.IS_LOADED
                || RevelationCompatRegistry.APOCALYPTIUM_POT == null
                || RevelationCompatRegistry.APOCALYPTIUM_POT.get() == null
                || ModBlocks.NIGHT_STOVE == null
                || ModBlocks.NIGHT_STOVE.get() == null) {
            return false;
        }

        final int RANGE = 8;

        Block apocalyptiumPot = RevelationCompatRegistry.APOCALYPTIUM_POT.get();
        Block nightStove = ModBlocks.NIGHT_STOVE.get();

        // 可互相替代的方块组：下位方块 + 上位方块
        List<Block> stoveBlocks = List.of(ModBlocks.SHADE_STOVE.get(), nightStove);
        List<Block> potBlocks = List.of(ModBlocks.CURSED_INGOT_POT.get(), apocalyptiumPot);

        Map<Block, Integer> blockCounts = new HashMap<>();
        blockCounts.put(vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get(), 0);
        blockCounts.put(vectorwing.farmersdelight.common.registry.ModBlocks.STOVE.get(), 0);
        blockCounts.put(nightStove, 0);
        blockCounts.put(apocalyptiumPot, 0);
        for (Block block : stoveBlocks) {
            blockCounts.put(block, 0);
        }
        for (Block block : potBlocks) {
            blockCounts.put(block, 0);
        }

        for (int i = -RANGE; i <= RANGE; ++i) {
            for (int j = -RANGE; j <= RANGE; ++j) {
                for (int k = -RANGE; k <= RANGE; ++k) {
                    BlockPos checkPos = pos.offset(i, j, k);
                    BlockState state = level.getBlockState(checkPos);
                    Block block = state.getBlock();
                    if (blockCounts.containsKey(block)) {
                        blockCounts.put(block, blockCounts.get(block) + 1);
                    }
                }
            }
        }

        return blockCounts.get(vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get()) >= 1
                && blockCounts.get(vectorwing.farmersdelight.common.registry.ModBlocks.STOVE.get()) >= 1
                && blockCounts.get(nightStove) >= 1
                && blockCounts.get(apocalyptiumPot) >= 1
                && countBlocks(blockCounts, stoveBlocks) >= 1
                && countBlocks(blockCounts, potBlocks) >= 1;
    }

    /** 统计同一需求下所有可接受方块的总数。 */
    private static int countBlocks(Map<Block, Integer> blockCounts, List<Block> acceptedBlocks) {
        int total = 0;
        for (Block block : acceptedBlocks) {
            total += blockCounts.getOrDefault(block, 0);
        }
        return total;
    }

    @Override
    public void onFinishRitual(Level world, BlockPos darkAltarPos,
                               DarkAltarBlockEntity tileEntity,
                               Player castingPlayer,
                               ItemStack activationItem) {

        RitualRecipe recipe = tileEntity.getCurrentRitualRecipe();
        if (recipe != null) {
            String id = recipe.getId().toString();

            if (id.equals("goetydelight:ritual/apollyon_cake")) {
                returnSpecialItems(world, darkAltarPos, castingPlayer, activationItem.copy());
            } else if (id.equals("goetydelight:ritual/dimensional_jell")) {
                returnSpecialItems(world, darkAltarPos, castingPlayer, activationItem.copy());
            }
        }

        world.playSound(null, darkAltarPos, SoundEvents.BELL_RESONATE,
                SoundSource.BLOCKS, 1.0F, 0.5F);

        for (int i = 0; i < 20; i++) {
            world.addParticle(ParticleTypes.HEART,
                    darkAltarPos.getX() + 0.5 + world.random.nextGaussian() * 0.5,
                    darkAltarPos.getY() + 1.5,
                    darkAltarPos.getZ() + 0.5 + world.random.nextGaussian() * 0.5,
                    0, 0.1, 0);
        }
    }

    private void returnSpecialItems(Level world, BlockPos darkAltarPos, Player player, ItemStack returnItem) {
        if (player != null) {
            if (!player.getInventory().add(returnItem)) {
                player.drop(returnItem, false);
            }
            world.playSound(null, darkAltarPos, SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            Block.popResource(world, darkAltarPos, returnItem);
            world.playSound(null, darkAltarPos, SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}