package net.v_black_cat.goetydelight.ritual;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.api.ritual.RitualType;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.ModBlocks;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.Polarice3.Goety.common.items.ModItems.*;

public class DelightRitualType implements IRitualType {

    /** 神灵金属锅的注册名（由 goety_revelation 联动模块注册，未加载时该方块不存在）。 */
    private static final ResourceLocation APOCALYPTIUM_POT_ID =
            new ResourceLocation(GoetyDelight.MODID, "apocalyptium_cooking_pot");

    @Override
    public String getName() {
        // 唯一标识符，用于后续注册
        return "culinary";
    }

    @Override
    public ItemStack getJeiIcon() {
        // JEI显示的图标
        return new ItemStack(ModBlocks.CURSED_INGOT_POT.get());
    }

    @Override
    public boolean getRequirement(RitualBlockEntity tileEntity, BlockPos pos, Level level) {
        // 自定义仪式条件检查逻辑
        return checkDelightRequirements(pos, level);
    }

    @Override
    public boolean getRequirement(RitualBlockEntity pTileEntity, @Nullable Player pPlayer, BlockPos pPos, Level pLevel) {
        return checkDelightRequirements(pPos, pLevel);
    }

    private boolean checkDelightRequirements(BlockPos pos, Level level) {
        // 使用与原版相同的检测范围
        final int RANGE = 8;

        // 上位方块替代：暗夜炉灶可替代阴影炉灶，神灵金属锅可替代诅咒金属锅。
        // 神灵金属锅由 goety_revelation 联动注册，这里按注册名软查找，避免主包直接引用联动类。
        // 注意 ForgeRegistry#getValue 对不存在的键会返回默认值（方块为空气），因此必须先 containsKey。
        Block nightStove = ModBlocks.NIGHT_STOVE.get();
        Block apocalyptiumPot = ForgeRegistries.BLOCKS.containsKey(APOCALYPTIUM_POT_ID)
                ? ForgeRegistries.BLOCKS.getValue(APOCALYPTIUM_POT_ID)
                : null;

        List<Block> stoveBlocks = new ArrayList<>();
        stoveBlocks.add(ModBlocks.SHADE_STOVE.get());
        if (nightStove != null) {
            stoveBlocks.add(nightStove);
        }

        List<Block> potBlocks = new ArrayList<>();
        potBlocks.add(ModBlocks.CURSED_INGOT_POT.get());
        if (apocalyptiumPot != null) {
            potBlocks.add(apocalyptiumPot);
        }

        // 创建计数器映射：只统计需求方块，方块类型 -> 当前计数
        Map<Block, Integer> blockCounts = new HashMap<>();
        blockCounts.put(Blocks.SMOKER, 0);
        for (Block block : stoveBlocks) {
            blockCounts.put(block, 0);
        }
        for (Block block : potBlocks) {
            blockCounts.put(block, 0);
        }

        // 遍历检测范围内的所有方块
        for (int i = -RANGE; i <= RANGE; ++i) {
            for (int j = -RANGE; j <= RANGE; ++j) {
                for (int k = -RANGE; k <= RANGE; ++k) {
                    BlockPos checkPos = pos.offset(i, j, k);
                    BlockState state = level.getBlockState(checkPos);
                    Block block = state.getBlock();

                    // 如果这个方块在我们的要求列表中，增加计数
                    if (blockCounts.containsKey(block)) {
                        blockCounts.put(block, blockCounts.get(block) + 1);
                    }
                }
            }
        }

        // 检查所有要求是否满足：2 个烟熏炉、1 个炉灶（阴影/暗夜均可）、1 个锅（诅咒/神灵均可）
        return blockCounts.get(Blocks.SMOKER) >= 2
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

    //仪式完成后发生啥事
    @Override
    public void onFinishRitual(Level world, BlockPos darkAltarPos,
                               DarkAltarBlockEntity tileEntity,
                               Player castingPlayer,
                               ItemStack activationItem) {


        RitualRecipe recipe = tileEntity.getCurrentRitualRecipe();

        if (recipe.getId().toString().equals("goetydelight:ritual/ominous_ramune")) {
            returnSpecialItems(world, darkAltarPos, castingPlayer,new ItemStack(BOUNCY_BUBBLE_FOCUS.get()));
        }else if (recipe.getId().toString().equals("goetydelight:ritual/ominous_ramune_2")) {
            returnSpecialItems(world, darkAltarPos, castingPlayer,new ItemStack(BOUNCY_BUBBLE_FOCUS.get()));
        } else if (recipe.getId().toString().equals("goetydelight:metamorphic_scent_grass_ritual")) {
            returnSpecialItems(world, darkAltarPos, castingPlayer,activationItem.copyWithCount(1));
        } else if (recipe.getId().toString().equals("goetydelight:ritual/undeath_potion")) {
            returnSpecialItems(world, darkAltarPos, castingPlayer,new ItemStack(UNDEATH_POTION.get()));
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

    public static void registerRitualType() {
        DelightRitualType delightRitualType = new DelightRitualType();

        Optional<? extends ModContainer> goetyContainer = ModList.get().getModContainerById("goety");
        if (goetyContainer.isPresent()) {
            DefaultArtifactVersion loadedVersion = (DefaultArtifactVersion) goetyContainer.get().getModInfo().getVersion();
            DefaultArtifactVersion requiredVersion = new DefaultArtifactVersion("2.5.38.0");

            if (loadedVersion.compareTo(requiredVersion) >= 0) {
                RitualType.addRitualType("culinary", delightRitualType);
            } else {
                try {
                    java.lang.reflect.Method createMethod = RitualType.class.getDeclaredMethod("create",
                            String.class, IRitualType.class);
                    createMethod.setAccessible(true);
                    createMethod.invoke(null, "DELIGHT", delightRitualType);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


}