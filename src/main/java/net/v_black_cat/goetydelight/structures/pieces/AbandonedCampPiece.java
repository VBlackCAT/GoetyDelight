package net.v_black_cat.goetydelight.structures.pieces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModStructurePieceTypes;
import net.v_black_cat.goetydelight.structures.ChestLootProcessor;
import net.v_black_cat.goetydelight.structures.SmartBottomProtectionProcessor;

import java.util.Optional;

public class AbandonedCampPiece extends StructurePiece {
    private final int variant;
    private final ResourceLocation templateLocation;

    public AbandonedCampPiece(StructureTemplateManager templateManager, BlockPos pos, int variant) {
        super(ModStructurePieceTypes.ABANDONED_CAMP_PIECE.get(), 0,
                createBoundingBox(templateManager, pos, variant));
        this.variant = variant;
        this.templateLocation = getTemplateForVariant(variant);
        this.setOrientation(Direction.NORTH);
    }

    public AbandonedCampPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructurePieceTypes.ABANDONED_CAMP_PIECE.get(), tag);
        this.variant = tag.getInt("Variant");
        this.templateLocation = getTemplateForVariant(this.variant);
    }

    private static BoundingBox createBoundingBox(StructureTemplateManager templateManager,
                                                 BlockPos pos, int variant) {
        ResourceLocation templateLocation = getTemplateForVariant(variant);
        Optional<StructureTemplate> template = templateManager.get(templateLocation);

        if (template.isPresent()) {
            StructureTemplate structureTemplate = template.get();
            int sizeX = structureTemplate.getSize().getX();
            int sizeZ = structureTemplate.getSize().getZ();
            return new BoundingBox(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + sizeX - 1, pos.getY() + structureTemplate.getSize().getY(),
                    pos.getZ() + sizeZ - 1);
        }

        return new BoundingBox(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 16 - 1, pos.getY() + 10, pos.getZ() + 10 - 1);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Variant", this.variant);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager,
                            ChunkGenerator chunkGenerator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pos) {

        StructureTemplateManager templateManager = level.getLevel().getStructureManager();
        Optional<StructureTemplate> templateOptional = templateManager.get(this.templateLocation);

        if (templateOptional.isEmpty()) {
            GoetyDelight.LOGGER.error("Template not found: {}", this.templateLocation);
            return;
        }

        StructureTemplate template = templateOptional.get();

        StructurePlaceSettings placementSettings = new StructurePlaceSettings()
                .setRotation(this.getRotation())
                .setMirror(this.getMirror())
                .setBoundingBox(box)
                .setIgnoreEntities(false)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
                .addProcessor(new SmartBottomProtectionProcessor(2))
                .addProcessor(new ChestLootProcessor(
                        ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "chests/abandoned_camp")))
                .setFinalizeEntities(true);

        BlockPos placementPos = new BlockPos(
                this.boundingBox.minX(),
                this.boundingBox.minY() - 2,
                this.boundingBox.minZ()
        );

        template.placeInWorld(level, placementPos, placementPos, placementSettings, random, 2);
    }

    private static ResourceLocation getTemplateForVariant(int variant) {
        return ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "abandoned_camp");
    }
}
