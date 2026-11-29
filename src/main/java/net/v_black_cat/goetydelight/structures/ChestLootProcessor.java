package net.v_black_cat.goetydelight.structures;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModStructureProcessorTypes;

import java.util.List;

public class ChestLootProcessor extends StructureProcessor {

    /** 默认会被替换战利品表的方块列表（含木桶）。 */
    private static final List<ResourceLocation> DEFAULT_CHEST_BLOCKS = List.of(
            ResourceLocation.withDefaultNamespace("barrel"),
            ResourceLocation.withDefaultNamespace("chest"),
            ResourceLocation.withDefaultNamespace("trapped_chest"),
            ResourceLocation.fromNamespaceAndPath("goety", "rotten_chest")
    );

    private static final ResourceLocation DEFAULT_LOOT_TABLE =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "chests/ectoplasmic_melon_field");

    public static final MapCodec<ChestLootProcessor> CODEC =
            ResourceLocation.CODEC.optionalFieldOf("loot_table", DEFAULT_LOOT_TABLE)
                    .xmap(ChestLootProcessor::new, processor -> processor.lootTable);

    private final ResourceLocation lootTable;

    /** 无参构造：使用默认方块列表 + 瓜农小屋战利品表（保持旧行为）。 */
    public ChestLootProcessor() {
        this(DEFAULT_LOOT_TABLE);
    }

    /** 使用默认方块列表 + 指定战利品表。 */
    public ChestLootProcessor(ResourceLocation lootTable) {
        this.lootTable = lootTable;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos worldPos, BlockPos pivotPos,
                                                             StructureTemplate.StructureBlockInfo blockInfoLocal,
                                                             StructureTemplate.StructureBlockInfo blockInfoGlobal,
                                                             StructurePlaceSettings settings) {
        // 获取方块实例
        Block block = blockInfoGlobal.state().getBlock();

        ResourceLocation blockName = BuiltInRegistries.BLOCK.getKey(block);

        // 检查是否是箱子/木桶类方块
        if (blockName != null && DEFAULT_CHEST_BLOCKS.contains(blockName)) {

            // 创建或获取NBT标签
            CompoundTag nbt = blockInfoGlobal.nbt() != null ? blockInfoGlobal.nbt().copy() : new CompoundTag();

            // 设置战利品表
            nbt.putString("LootTable", lootTable.toString());

            // 使用worldPos的坐标生成确定性种子
            long seed = ((long)worldPos.getX() * 31L + (long)worldPos.getY()) * 31L + (long)worldPos.getZ();
            nbt.putLong("LootTableSeed", seed);

            // 返回带有战利品表信息的方块信息
            return new StructureTemplate.StructureBlockInfo(blockInfoGlobal.pos(), blockInfoGlobal.state(), nbt);
        }

        return blockInfoGlobal;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructureProcessorTypes.CHEST_LOOT.get();
    }
}
