package net.v_black_cat.goetydelight.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.CustomDollBlockEntity;
import net.v_black_cat.goetydelight.block.CanOfCandyBlockEntity;
import net.v_black_cat.goetydelight.block.BakaHaoZiBlockEntity;
import net.v_black_cat.goetydelight.block.NightStoveBlockEntity;
import net.v_black_cat.goetydelight.block.RenderBlockEntity;
import net.v_black_cat.goetydelight.block.ShadeStoveBlockEntity;
import net.v_black_cat.goetydelight.block.CursedIngotPotBlockEntity;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.block.TripleIceCreamBlockEntity;
import net.v_black_cat.goetydelight.block.DavidMartinesBlockEntity;
import net.v_black_cat.goetydelight.block.StrawberryCakeBlockEntity;
import net.v_black_cat.goetydelight.events.DollRegisterEventHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ModBlockEntities {
    public static final DeferredRegister<
            BlockEntityType<
                    ?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GoetyDelight.MODID);

    public static final DeferredHolder<
            BlockEntityType<?>,
            BlockEntityType<
                    NightStoveBlockEntity>> NIGHT_STOVE_BE = BLOCK_ENTITIES.register("night_stove", () -> BlockEntityType.Builder.of(
            NightStoveBlockEntity::new,
            ModBlocks.NIGHT_STOVE.get()
    ).build(null));

    public static final DeferredHolder<
            BlockEntityType<?>,
            BlockEntityType<
                    ShadeStoveBlockEntity>> SHADE_STOVE_BE = BLOCK_ENTITIES.register("shade_stove", () -> BlockEntityType.Builder.of(
            ShadeStoveBlockEntity::new,
            ModBlocks.SHADE_STOVE.get()
    ).build(null));
    public static final DeferredHolder<
            BlockEntityType<?>,
            BlockEntityType<
                    CursedIngotPotBlockEntity>> CURSED_INGOT_POT_BE = BLOCK_ENTITIES.register("cursed_ingot_pot", () -> BlockEntityType.Builder.of(
            CursedIngotPotBlockEntity::new,
            ModBlocks.CURSED_INGOT_POT.get()
    ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CanOfCandyBlockEntity>> CAN_OF_CANDY_BE =
            BLOCK_ENTITIES.register("can_of_candy", () -> BlockEntityType.Builder.of(
                    CanOfCandyBlockEntity::new,
                    ModBlocks.CAN_OF_CANDY.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulCageBlockEntity>> SOUL_CAGE_BE =
            BLOCK_ENTITIES.register("soul_cage", () -> BlockEntityType.Builder.of(
                    SoulCageBlockEntity::new,
                    ModBlocks.SOUL_CAGE.get()
            ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TripleIceCreamBlockEntity>> TRIPLE_ICE_CREAM_BE =
            BLOCK_ENTITIES.register("triple_ice_cream", () -> BlockEntityType.Builder.of(
                    TripleIceCreamBlockEntity::new, ModBlocks.TRIPLE_ICE_CREAM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DavidMartinesBlockEntity>> DAVID_MARTINES_BE =
            BLOCK_ENTITIES.register("david_martines", () -> BlockEntityType.Builder.of(
                    DavidMartinesBlockEntity::new, ModBlocks.DAVID_MARTINES.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StrawberryCakeBlockEntity>> STRAWBERRY_CAKE_BE =
            BLOCK_ENTITIES.register("strawberry_cake", () -> BlockEntityType.Builder.of(
                    StrawberryCakeBlockEntity::new, ModBlocks.STRAWBERRY_CAKE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CustomDollBlockEntity>> DOLL_BLOCK =
            BLOCK_ENTITIES.register("custom_doll", () -> {
                // 这个 lambda 会在方块注册完成后执行
                // 此时所有方块都已经注册到 BuiltInRegistries.BLOCK 中
                Block[] validBlocks = getAllDollBlocksFromRegistry();
                return BlockEntityType.Builder.of(
                        CustomDollBlockEntity::new,
                        validBlocks
                ).build(null);
            });

    /** 笨蛋耗子玩偶变体：无限水。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BakaHaoZiBlockEntity>> BAKAHAOZI_BE =
            BLOCK_ENTITIES.register("bakahaozi", () -> BlockEntityType.Builder.of(
                    BakaHaoZiBlockEntity::new,
                    getBakaHaoZiBlocks()
            ).build(null));

    public static final DeferredHolder<
            BlockEntityType<?>,
            BlockEntityType<
                    RenderBlockEntity>> RENDER_BLOCK = BLOCK_ENTITIES.register("render_block", () -> BlockEntityType.Builder.of(
            RenderBlockEntity::new,
            ModBlocks.RENDER_BLOCK.get()
    ).build(null));

    private static Block[] getAllDollBlocksFromRegistry() {
        List<Block> blocks = new ArrayList<>();

        for (String dollName : DollRegisterEventHandler.SPECIAL_DOLL_NAMES) {
            // 笨蛋耗子变体使用自己的 BlockEntityType
            if (DollRegisterEventHandler.BAKAHAOZI_DOLL_NAMES.contains(dollName)) {
                continue;
            }
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, dollName);
            Block block = BuiltInRegistries.BLOCK.get(id);
            if (block != null) {
                blocks.add(block);
            }
        }

        // 也添加 CUSTOM_DOLL 如果存在
        Block customDoll = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "custom_doll")
        );
        if (customDoll != null && !blocks.contains(customDoll)) {
            blocks.add(customDoll);
        }

        return blocks.toArray(new Block[0]);
    }

    private static Block[] getBakaHaoZiBlocks() {
        List<Block> blocks = new ArrayList<>();
        for (String dollName : DollRegisterEventHandler.BAKAHAOZI_DOLL_NAMES) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, dollName);
            Block block = BuiltInRegistries.BLOCK.get(id);
            if (block != null) {
                blocks.add(block);
            }
        }
        return blocks.toArray(new Block[0]);
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
