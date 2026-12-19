package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.item.ModItems;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GoetyDelight.MODID);

//    public static final RegistryObject<Block> MARBLE_BLOCK = registerBlock("marble_block",
//            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> MARBLE = registerBlock("marble",() -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> SILT_MARBLE_HEAVY = registerBlock("silt_marble_heavy",() -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> BLUE_MARBLE= registerBlock("blue_marble",() -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> JUNGLE_MARBLE = registerBlock("jungle_marble",() -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> NETHER_MARBLE = registerBlock("nether_marble",() -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));


    public static final RegistryObject<Block> DRIPMARBLE_BLOCK = registerBlock("dripmarble_block",() -> new Block(BlockBehaviour.Properties.copy(Blocks.DRIPSTONE_BLOCK).sound(SoundType.AMETHYST).noOcclusion()));
    public static final RegistryObject<Block> POINTED_DRIPMARBLE = registerBlock("pointed_dripmarble",() ->  new PointedDripstoneBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).noOcclusion().sound(SoundType.POINTED_DRIPSTONE).randomTicks().strength(1.5F, 3.0F).dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY).isRedstoneConductor(ModBlocks::never)));
   
    public static final RegistryObject<Block> MARBLE_STAIRS = registerBlock("marble_stairs",() -> new StairBlock(() -> ModBlocks.MARBLE.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> MARBLE_SLAB = registerBlock("marble_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> MARBLE_BUTTON = registerBlock("marble_button",() -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BUTTON).sound(SoundType.AMETHYST),BlockSetType.IRON, 10, true));
    public static final RegistryObject<Block> MARBLE_PRESSURE_PLATE = registerBlock("marble_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST), BlockSetType.IRON));

    public static final RegistryObject<Block> MARBLE_FENCE = registerBlock("marble_fence", () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> MARBLE_FENCE_GATE = registerBlock("marble_fence_gate", () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST), SoundEvents.CHAIN_PLACE, SoundEvents.ANVIL_BREAK));
    public static final RegistryObject<Block> MARBLE_WALL = registerBlock("marble_wall", () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> MARBLE_DOOR = registerBlock("marble_door", () -> new DoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST).noOcclusion(), BlockSetType.IRON));
    public static final RegistryObject<Block> MARBLE_TRAPDOOR = registerBlock("marble_trapdoor", () -> new TrapDoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).sound(SoundType.AMETHYST).noOcclusion(), BlockSetType.IRON));

    public static final RegistryObject<Block> CUSTOM_DOLL = BLOCKS.register("custom_doll", CustomDollBlock::new);

    //暗夜炉灶
    public static final RegistryObject<Block> NIGHT_STOVE = registerBlock("night_stove",() ->
            new NightStoveBlock(BlockBehaviour.Properties
                    .copy(Blocks.IRON_BLOCK)
                    .sound(SoundType.AMETHYST)
                    .strength(50f, 5000f) // 设置硬度和爆炸抗性
                    .requiresCorrectToolForDrops() //需要json中配置的正确工具才能掉落
                    .lightLevel(litBlockEmission(13))));


    //阴影炉灶
    public static final RegistryObject<Block> SHADE_STOVE = registerBlock("shade_stove",() ->
            new ShadeStoveBlock(BlockBehaviour.Properties
                    .copy(Blocks.BRICKS)
                    .lightLevel(litBlockEmission(13))));

    //灵魂之笼
    public static final RegistryObject<Block> CAN_OF_CANDY = BLOCKS.register("can_of_candy",
            () -> new CanOfCandyBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).noOcclusion().strength(0.5F)));
    public static final RegistryObject<Block> SOUL_CAGE = registerSoulCage();

    //灵魂之笼上半部分（仅用于 BER 渲染，无物品形式）
    public static final RegistryObject<Block> SOUL_CAGE_SHUA = registerBlockWithoutBlockItem("soul_cage_shua",() ->
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.0F)
                    .noOcclusion()
                    .noLootTable()
                    .isViewBlocking(ModBlocks::never)
                    .isSuffocating(ModBlocks::never)));

    //诅咒金属锅
    public static final RegistryObject<Block> CURSED_INGOT_POT = registerBlock("cursed_ingot_pot",() ->
            new CursedIngotPotBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.5F, 6.0F)
                    .sound(SoundType.LANTERN)));

    public static final RegistryObject<Block> BLACK_IRON_POT = registerBlock("black_iron_cooking_pot",() ->
            new BlackIronPotBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.5F, 6.0F)
                    .sound(SoundType.LANTERN)));


    //腐尸蛆虫盛宴方块
    public static final RegistryObject<Block> ROTTEN_CORPSE_MAGGOT_FEAST_BLOCK = registerBlock("rotten_corpse_maggot_feast_block",() ->
            new RottenCorpseMaggotFeastBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.ROTTEN_CORPSE_MAGGOT_FEAST, true),1);
    //虚空果冻
    public static final RegistryObject<Block> VOID_GEL_JELLY_BLOCK = registerBlock("void_gel_jelly_block",() ->
            new VoidGelJellyBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.RING_PACKED_VOID_GEL_JELLY, true),1);

    //填馅高头骨
    public static final RegistryObject<Block> STUFFED_TALL_SKULL_RICE_BLOCK = registerBlock("stuffed_tall_skull_rice_block",() ->
            new StuffedTallSkullRiceBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.STUFFED_TALL_SKULL_RICE, true),1);

    public static final RegistryObject<Block> LICHS_CHAOS_STEW_BLOCK = registerBlock("lichs_chaos_stew_block",() ->
            new LichsChaosStewBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.LICHS_CHAOS_STEW, true),1);

    public static final RegistryObject<Block> NIGHT_HEART_PEA_SOUP_BLOCK = registerBlock("night_heart_pea_soup_block",() ->
            new NightHeartPeaSoupBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.NIGHT_HEART_PEA_SOUP, true),1);

    public static final RegistryObject<Block> BONE_LORD_ASH_RICE_BLOCK = registerBlock("bone_lord_ash_rice_block",() ->
            new BoneLordAshRiceBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.BONE_LORD_ASH_RICE, true),1);

    public static final RegistryObject<Block> MENEMEN_BLOCK = registerBlock("menemen_block",() ->
            new MenemenBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.MENEMEN_WITH_BREAD, true),1);

    public static final RegistryObject<Block> SNAP_UNHOLY_TRIPE_BLOCK = registerBlock("snap_unholy_tripe_block",() ->
            new SnapUnholyTripeBlock(BlockBehaviour.Properties.copy(Blocks.CAKE),
                    ModItems.BOWL_OF_SNAP_UNHOLY_TRIPE, true),1);

    //坚守者
    public static final RegistryObject<Block>  BOAT_STUFFED_ROASTED_WARDEN_BlOCK= registerBlock("boat_stuffed_roasted_warden_block",
            () -> new BoatStuffedRoastedWardenBlock(
                    BlockBehaviour.Properties.copy(Blocks.CAKE).noLootTable(),
                    Arrays.asList(
                            ModItems.ROAST_SPIDER_EGG,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_HEAD,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_HAND,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_LEG,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_HAND,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_LEG,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_SOUP,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_SOUP,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_SOUP,
                            ModItems.BOAT_STUFFED_ROASTED_WARDEN_BODY
                    ),
                    true
            ),1
    );
    public static final RegistryObject<Block>  ROAST_LAOWANG_BLOCK= registerBlock("roast_laowang_block",
            () -> new RoastLaowangBlock(
                    BlockBehaviour.Properties.copy(Blocks.CAKE),
                    Arrays.asList(
                            ModItems.ROAST_LAOWANG_EAR,
                            ModItems.ROAST_LAOWANG_EAR,
                            ModItems.ROAST_LAOWANG_HEAD,
                            ModItems.ROAST_LAOWANG_FEET,
                            ModItems.ROAST_LAOWANG_FEET,
                            ModItems.ROAST_LAOWANG_LEG,
                            ModItems.ROAST_LAOWANG_LEG,
                            ModItems.ONION_PORK_CHOP_RICE,
                            ModItems.ONION_PORK_CHOP_RICE,
                            ModItems.ONION_PORK_CHOP_RICE,
                            ModItems.ONION_PORK_CHOP_RICE,
                            ModItems.ONION_PORK_CHOP_RICE,
                            ModItems.ECTOPLASMIC_MELON_SALAD
                    ),
                    true
            ),1
    );
    public static final RegistryObject<Block> ROYAL_CAKE_BLOCK = registerBlock("royal_cake_block",() ->
            new RoyalCakeBlock(BlockBehaviour.Properties.of()
                    .forceSolidOn()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)), 1);

    // 诡怪蛋糕：4 份，可切 3 片，幽匿块恢复 1 份
    public static final RegistryObject<Block> GHOST_CAKE = registerBlock("ghost_cake", () ->
            new GhostCakeBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)), 1);

    // 三色冰淇淋：3 份，模型由 BER 按基岩版格式绘制（任意角度旋转）
    public static final RegistryObject<Block> TRIPLE_ICE_CREAM = registerTripleIceCream();

    // 大卫·马丁内斯（放置形态）：由 BER 按基岩版格式绘制，物品在 ModItems 里注册为 BlockItem
    public static final RegistryObject<Block> DAVID_MARTINES = registerBlockWithoutBlockItem("david_martines", () ->
            new DavidMartinesBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)));

    // 天空蛋糕：4 份，两种模型（model_a / model_b），可用诅咒注入器互相转化
    public static final RegistryObject<Block> SKY_CAKE = registerBlock("sky_cake", () ->
            new SkyCakeBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)), 1);
    public static final RegistryObject<Block> SKY_CAKE_B = registerBlock("sky_cake_b", () ->
            new SkyCakeBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)), 1);

    // 草莓蛋糕：7 份，可切/吃（同装了农夫乐事的原版蛋糕）
    public static final RegistryObject<Block> STRAWBERRY_CAKE = registerBlock("strawberry_cake", () ->
            new StrawberryCakeBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)), 1);

    // 猪咪蛋糕：隐藏变种，仅当游戏里存在名为 TachibanaHikari 的玩家时才注册
    public static final RegistryObject<Block> ZHUMI_CAKE = net.v_black_cat.goetydelight.util.HiddenPlayerChecker.hasHiddenPlayer()
            ? registerBlock("zhumi_cake", () ->
                    new ZhumiCakeBlock(BlockBehaviour.Properties.of()
                            .strength(0.5F)
                            .sound(SoundType.WOOL)
                            .noOcclusion()
                            .noLootTable()
                            .pushReaction(PushReaction.DESTROY)), 1)
            : null;

    private static RegistryObject<Block> registerTripleIceCream() {
        RegistryObject<Block> block = BLOCKS.register("triple_ice_cream", () ->
                new TripleIceCreamBlock(BlockBehaviour.Properties.of()
                        .strength(0.5F)
                        .sound(SoundType.WOOL)
                        .noOcclusion()
                        .noLootTable()
                        .pushReaction(PushReaction.DESTROY)));
        ModItems.ITEMS.register("triple_ice_cream", () ->
                new net.v_black_cat.goetydelight.item.food.TripleIceCreamItem(block.get(),
                        new Item.Properties().stacksTo(1).food(
                                new net.minecraft.world.food.FoodProperties.Builder()
                                        .alwaysEat().nutrition(0).saturationMod(0.0F).build())));
        return block;
    }


    public static final RegistryObject<Block> RENDER_BLOCK = registerBlock("render_block",() ->
            new RenderBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f)
                    .noOcclusion()
                    .noLootTable()
                    .lightLevel(state -> 15)));

    //灵质瓜
    public static final RegistryObject<Block> ECTOPLASMIC_MELON_BLOCK = registerBlock("ectoplasmic_melon_block",
            () -> new EctoplasmicMelonBlock(BlockBehaviour.Properties.copy(Blocks.MELON)));

    //灵质瓜藤
    public static final RegistryObject<Block> ECTOPLASMIC_MELON_STEM = registerBlockWithoutBlockItem("ectoplasmic_melon_stem",
            () -> new StemBlock((StemGrownBlock)ECTOPLASMIC_MELON_BLOCK.get(),
                    () -> ModItems.ECTOPLASMIC_MELON_SEEDS.get(),
                    BlockBehaviour.Properties.copy(Blocks.MELON_STEM).noOcclusion()
                    .noCollission() // 无碰撞箱
                    .instabreak() // 瞬间破坏
                    .sound(SoundType.CROP) // 作物音效
                    .randomTicks() // 需要随机刻
            ));
    //幻味草
    public static final RegistryObject<Block> METAMORPHIC_SCENT_GRASS = registerBlockWithoutBlockItem("metamorphic_scent_grass",
            () -> new MetamorphicScentGrassBlock(
                  BlockBehaviour.Properties.of()
                          .mapColor(MapColor.PLANT)
                          .noCollission().randomTicks().instabreak()
                          .sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)));

    //灵质瓜茎
    public static final RegistryObject<Block> ATTACHED_ECTOPLASMIC_MELON_STEM = registerBlockWithoutBlockItem("attached_ectoplasmic_melon_stem",
            () -> new AttachedStemBlock((StemGrownBlock)ECTOPLASMIC_MELON_BLOCK.get(),
                    () -> ModItems.ECTOPLASMIC_MELON_SEEDS.get(),
                    BlockBehaviour.Properties.copy(Blocks.ATTACHED_MELON_STEM)
                            .noCollission()
                            .instabreak()
                            .sound(SoundType.CROP)

            ));

//    public static final RegistryObject<Block> RESTAURANT = registerBlock("restaurant",
//            () -> new RestaurantBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
//                    .noLootTable()
//                    .noOcclusion()
//                    .sound(SoundType.AMETHYST)));



    private static ToIntFunction<BlockState> litBlockEmission(int lightValue) {
        return (state) -> {
            return (Boolean)state.getValue(BlockStateProperties.LIT) ? lightValue : 0;
        };
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block, int stackSize) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn, stackSize);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static boolean never(BlockState p_50806_, BlockGetter p_50807_, BlockPos p_50808_) {
        return false;
    }

    /**
     * 灵魂之笼的 BlockItem 需要自定义物品渲染器（和方块一样双面渲染），
     * 所以不用通用的 registerBlock，物品在这里单独注册。
     */
    private static RegistryObject<Block> registerSoulCage() {
        RegistryObject<Block> block = BLOCKS.register("soul_cage", () ->
                new SoulCageBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.METAL)
                        // 黑曜石硬度 50，抗爆 1200（两倍 = 2400）
                        .strength(50.0F, 2400.0F)
                        .requiresCorrectToolForDrops()
                        .sound(SoundType.METAL)
                        .noOcclusion()
                        .isViewBlocking(ModBlocks::never)
                        .isSuffocating(ModBlocks::never)));
        ModItems.ITEMS.register("soul_cage",
                () -> new net.v_black_cat.goetydelight.item.SoulCageBlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block, int stackSize) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().stacksTo(stackSize)));
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    // 专用于注册没有物品形式的方块
    private static <T extends Block> RegistryObject<T> registerBlockWithoutBlockItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    public static <T extends Block> RegistryObject<Item> getBlockItem(RegistryObject<T> block) {
        return RegistryObject.create(
            net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block.get()), 
            net.minecraftforge.registries.ForgeRegistries.ITEMS
        );
    }
}
