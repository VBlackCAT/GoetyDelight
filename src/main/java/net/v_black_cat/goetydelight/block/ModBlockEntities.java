package net.v_black_cat.goetydelight.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.event.ModRegisterEvent;

import java.util.Objects;
import java.util.stream.Stream;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GoetyDelight.MODID);

    public static final RegistryObject<BlockEntityType<CursedIngotPotBlockEntity>> CURSED_INGOT_POT_BE =
            BLOCK_ENTITIES.register("cursed_ingot_pot", () ->
                    BlockEntityType.Builder.of(CursedIngotPotBlockEntity::new,
                            ModBlocks.CURSED_INGOT_POT.get()).build(null));

    public static final RegistryObject<BlockEntityType<CanOfCandyBlockEntity>> CAN_OF_CANDY_BE =
            BLOCK_ENTITIES.register("can_of_candy", () ->
                    BlockEntityType.Builder.of(CanOfCandyBlockEntity::new, ModBlocks.CAN_OF_CANDY.get()).build(null));
    public static final RegistryObject<BlockEntityType<SoulCageBlockEntity>> SOUL_CAGE_BE =
            BLOCK_ENTITIES.register("soul_cage", () ->
                    BlockEntityType.Builder.of(SoulCageBlockEntity::new,
                            ModBlocks.SOUL_CAGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<TripleIceCreamBlockEntity>> TRIPLE_ICE_CREAM_BE =
            BLOCK_ENTITIES.register("triple_ice_cream", () ->
                    BlockEntityType.Builder.of(TripleIceCreamBlockEntity::new,
                            ModBlocks.TRIPLE_ICE_CREAM.get()).build(null));

    public static final RegistryObject<BlockEntityType<StrawberryCakeBlockEntity>> STRAWBERRY_CAKE_BE =
            BLOCK_ENTITIES.register("strawberry_cake", () ->
                    BlockEntityType.Builder.of(StrawberryCakeBlockEntity::new,
                            ModBlocks.STRAWBERRY_CAKE.get()).build(null));

    public static final RegistryObject<BlockEntityType<DavidMartinesBlockEntity>> DAVID_MARTINES_BE =
            BLOCK_ENTITIES.register("david_martines", () ->
                    BlockEntityType.Builder.of(DavidMartinesBlockEntity::new,
                            ModBlocks.DAVID_MARTINES.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlackIronPotBlockEntity>> BLACK_IRON_POT_BE =
            BLOCK_ENTITIES.register("black_iron_cooking_pot", () ->
                    BlockEntityType.Builder.of(BlackIronPotBlockEntity::new,
                            ModBlocks.BLACK_IRON_POT.get()).build(null));

    public static final RegistryObject<BlockEntityType<ShadeStoveBlockEntity>> SHADE_STOVE_BE =
            BLOCK_ENTITIES.register("shade_stove", () ->
                    BlockEntityType.Builder.of(ShadeStoveBlockEntity::new,
                            ModBlocks.SHADE_STOVE.get()).build(null));


    public static final RegistryObject<BlockEntityType<RenderBlockEntity>> RENDER_BLOCK =
            BLOCK_ENTITIES.register("render_block", () ->
                    BlockEntityType.Builder.of(RenderBlockEntity::new,
                            ModBlocks.RENDER_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<NightStoveBlockEntity>> NIGHT_STOVE_BE = BLOCK_ENTITIES.register("night_stove",
            () -> BlockEntityType.Builder.of(NightStoveBlockEntity::new, ModBlocks.NIGHT_STOVE.get()).build(null));
//
//    public static final RegistryObject<BlockEntityType<RestaurantBlockEntity>> RESTAURANT_BE = BLOCK_ENTITIES.register("restaurant",
//            () -> BlockEntityType.Builder.of(RestaurantBlockEntity::new, ModBlocks.RESTAURANT.get()).build(null));

    public static RegistryObject<BlockEntityType<CustomDollBlockEntity>> CUSTOM_DOLL_BE = BLOCK_ENTITIES.register("custom_doll", () ->
            BlockEntityType.Builder.of(CustomDollBlockEntity::new, getDollBlocks()).build(null));

    public static RegistryObject<BlockEntityType<BakaHaoZiBlockEntity>> BAKAHAOZI_BE = BLOCK_ENTITIES.register("bakahaozi", () ->
            BlockEntityType.Builder.of(BakaHaoZiBlockEntity::new, getBakaHaoZiBlocks()).build(null));

    private static Block[] getDollBlocks() {
        return Stream.concat(Stream.of(ModBlocks.CUSTOM_DOLL.get()), ModRegisterEvent.DOLL_BLOCKS.entrySet().stream()
                        .filter(entry -> !ModRegisterEvent.BAKAHAOZI_DOLL_NAMES.contains(entry.getKey().getPath()))
                        .map(java.util.Map.Entry::getValue))
                .toArray(Block[]::new);
    }

    private static Block[] getBakaHaoZiBlocks() {
        Block[] blocks = ModRegisterEvent.BAKAHAOZI_DOLL_NAMES.stream()
                .map(name -> ModRegisterEvent.DOLL_BLOCKS.get(new ResourceLocation(GoetyDelight.MODID, name)))
                .filter(Objects::nonNull)
                .toArray(Block[]::new);
        if (blocks.length == 0) {
            return new Block[]{ModBlocks.CUSTOM_DOLL.get()};
        }
        return blocks;
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}