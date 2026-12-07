package net.v_black_cat.goetydelight.compat.goetyrevelation;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.mega.revelationfix.common.item.ModItemTiers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.compat.goetyrevelation.block.*;
import net.v_black_cat.goetydelight.compat.goetyrevelation.item.*;
import net.v_black_cat.goetydelight.effect.ModEffects;
import net.v_black_cat.goetydelight.spell.MalevolentShrineSpell;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.List;

import static net.v_black_cat.goetydelight.item.ModItems.NOURISHMENT_EFFECT_SUPPLIER;
import static net.v_black_cat.goetydelight.item.ModItems.RALLIED;
import static net.v_black_cat.goetydelight.util.TimeConverter.minToTick;
import static net.v_black_cat.goetydelight.util.TimeConverter.sToTick;
import static vectorwing.farmersdelight.common.registry.ModItems.basicItem;

public class RevelationCompatRegistry {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GoetyDelight.MODID);

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GoetyDelight.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GoetyDelight.MODID);

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, GoetyDelight.MODID);

    public static final RegistryObject<Block> APOCALYPTIUM_POT;
    public static final RegistryObject<Item> APOCALYPTIUM_POT_ITEM;
    public static final RegistryObject<BlockEntityType<ApocalyptiumCookingPotBlockEntity>> APOCALYPTIUM_POT_BE;
    public static final RegistryObject<MenuType<ApocalyptiumCookingPotMenu>> APOCALYPTIUM_POT_MENU;

    public static final RegistryObject<Block> APOLLYON_CAKE;
    public static final RegistryObject<BlockEntityType<ApollyonCakeBlockEntity>> APOLLYON_CAKE_BE;

    public static final RegistryObject<Item> APOCALYPTIUM_KNIFE;
    public static final RegistryObject<Item> VENOMOUS_SPIDER_KNIFE;
    public static final RegistryObject<Item> SPECTRE_KNIFE;
    public static final RegistryObject<Item> APOCALYPTIUM_INGOT_BRUSH;
    public static final RegistryObject<Item> STONE_SWORD_SKEWER;
    public static final RegistryObject<Item> PI_PIE;
    public static final RegistryObject<Item> SHARK_GUMMY;
    public static final RegistryObject<Item> APOCALYPTIUM_COD;
    public static final RegistryObject<Item> DOOM_COOKIE;
    public static final RegistryObject<Item> ATONEMENT_VOUCHER_WRAPED_COD;
    public static final RegistryObject<Item> ASCENSION_MOONCAKE;
    public static final RegistryObject<Item> QUIETUS_MARROW;
//    public static final RegistryObject<Item> MALEVOLENT_SHRINE_FOCUS;
    public static final RegistryObject<Item> APOLLYON_CAKE_ITEM;
    public static final RegistryObject<Item> APOLLYON_CAKE_SLICE;
    public static final RegistryObject<Item> APOCALYPTIUM_POPSICLE;
    public static final RegistryObject<Item> APOCALYPTIUM_LOLLIPOP;
    public static final RegistryObject<Item> ASCENSION_COD_STEW;
    public static final RegistryObject<Item> DIMENSIONAL_JELL;
    public static final RegistryObject<Item> ROAST_NEEDLE;
    public static final RegistryObject<Item> CRYSTAL_CANDY;

    static {
        APOCALYPTIUM_POT = BLOCKS.register("apocalyptium_cooking_pot",
                () -> new ApocalyptiumCookingPotBlock(
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(0.5F, 6.0F)
                                .sound(SoundType.LANTERN)));
        APOCALYPTIUM_POT_ITEM = ITEMS.register("apocalyptium_cooking_pot",
                () -> new BlockItem(APOCALYPTIUM_POT.get(), new Item.Properties().fireResistant()));
        APOCALYPTIUM_POT_BE = BLOCK_ENTITIES.register("apocalyptium_cooking_pot",
                () -> BlockEntityType.Builder
                        .of(ApocalyptiumCookingPotBlockEntity::new, APOCALYPTIUM_POT.get())
                        .build(null));
        APOCALYPTIUM_POT_MENU = MENUS.register("apocalyptium_cooking_pot",
                () -> IForgeMenuType.create(ApocalyptiumCookingPotMenu::new));

        APOLLYON_CAKE = BLOCKS.register("apollyon_cake",
                () -> new ApollyonCakeBlock(
                        BlockBehaviour.Properties.copy(Blocks.CAKE)
                                .strength(0.5F)
                                .sound(SoundType.WOOL)
                                .noOcclusion(),
                        List.of(RevelationCompatRegistry.APOLLYON_CAKE_SLICE,
                                RevelationCompatRegistry.APOLLYON_CAKE_SLICE,
                                RevelationCompatRegistry.APOLLYON_CAKE_SLICE),
                        true
                ));
        APOLLYON_CAKE_BE = BLOCK_ENTITIES.register("apollyon_cake",
                () -> BlockEntityType.Builder
                        .of(ApollyonCakeBlockEntity::new, APOLLYON_CAKE.get())
                        .build(null));

        APOLLYON_CAKE_ITEM = ITEMS.register("apollyon_cake",
                () -> new ApollyonCakeItem(
                        APOLLYON_CAKE.get(),
                        new Item.Properties().stacksTo(1)));

        APOCALYPTIUM_KNIFE = ITEMS.register("apocalyptium_knife",
                () -> new ApocalyptiumKnifeItem(
                        ModItemTiers.APOCALYPTIUM, -5.0F, -2.0F,
                        basicItem().durability(666).rarity(Rarity.UNCOMMON).fireResistant()));

        VENOMOUS_SPIDER_KNIFE = ITEMS.register("venomous_spider_knife",
                () -> new KnifeItem(Tiers.IRON, 0.5F, -2.0F, basicItem()));

        SPECTRE_KNIFE = ITEMS.register("spectre_knife",
                () -> new KnifeItem(Tiers.IRON, 0.5F, -2.0F, basicItem()));

        APOCALYPTIUM_INGOT_BRUSH = ITEMS.register("apocalyptium_ingot_brush",
                () -> new ApocalyptiumBrushItem(
                        basicItem().durability(166).rarity(Rarity.UNCOMMON).fireResistant()));

        STONE_SWORD_SKEWER = ITEMS.register("stone_sword_skewer",
                () -> new StoneSwordSkewerItem(Tiers.STONE, 4, -2.4F,
                        basicItem().stacksTo(1).rarity(Rarity.EPIC)
                                .food(simpleFoodItemProperties(8, 4).build())));

        PI_PIE = ITEMS.register("pi_pie",
                () -> new PiPieItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(15, 10)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        SHARK_GUMMY = ITEMS.register("shark_gummy",
                () -> new SharkGummyItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(10, 7)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(3), 0), 1.0F)
                                .build())));

        APOCALYPTIUM_COD = ITEMS.register("apocalyptium_cod",
                () -> new ApocalyptiumCodItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).fireResistant().food(
                        simpleFoodItemProperties(12, 8)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(6), 0), 1.0F)
                                .build())));

        DOOM_COOKIE = ITEMS.register("doom_cookie",
                () -> new DoomCookieItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON).food(
                                simpleFoodItemProperties(6, 4)
                                        .effect(() -> new MobEffectInstance(GoetyEffects.DOOM.get(), minToTick(1), 19), 1.0F)
                                        .build())));

        ATONEMENT_VOUCHER_WRAPED_COD = ITEMS.register("atonement_voucher_wraped_cod",
                () -> new AtonementVoucherWrapedCodItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON).food(
                                simpleFoodItemProperties(10, 7)
                                        .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(10), 0), 1.0F)
                                        .build())));

        ASCENSION_MOONCAKE = ITEMS.register("ascension_mooncake",
                () -> new AscensionMooncakeItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(66, 333)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(66), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(66), 2), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(66), 3), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(66), 0), 1.0F)
                                .build())));

        QUIETUS_MARROW = ITEMS.register("quietus_marrow",
                () -> new QuietusMarrowItem(basicItem().stacksTo(16).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(5, 0)
                                .effect(() -> new MobEffectInstance(com.mega.revelationfix.common.init.ModEffects.QUIETUS.get(), -1, 1), 1.0F)
                                .effect(() -> new MobEffectInstance(net.v_black_cat.goetydelight.effect.ModEffects.FASTING.get(), -1, 0), 1.0F)
                                .build())));

        APOLLYON_CAKE_SLICE = ITEMS.register("apollyon_cake_slice",
                () -> new ApollyonCakeSliceItem(basicItem().stacksTo(64).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(16, 33)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(66), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(66), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(66), 3), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, sToTick(66), 9), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.LUCK, sToTick(66), 9), 1.0F)
                                .build())));

        APOCALYPTIUM_POPSICLE = ITEMS.register("apocalyptium_popsicle",
                () -> new ApocalyptiumPopsicleItem(Tiers.NETHERITE, 3, -2.4F,
                        basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()
                                .food(simpleFoodItemProperties(5, 8)
                                        .effect(() -> new MobEffectInstance(RALLIED.get(), sToTick(300), 2), 1.0F)
                                        .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(30), 0), 1.0F)
                                        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(3), 4), 1.0F)
                                        .build())));

        APOCALYPTIUM_LOLLIPOP = ITEMS.register("ascension_lollipop",
                () -> new AscensionLollipopItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(-1, 20)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(10), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(10), 4), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(10), 3), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, sToTick(10), 4), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_MASTERY.get(), sToTick(10), 4), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_DURATION.get(), sToTick(10), 4), 1.0F)
                                .build())));

        ASCENSION_COD_STEW = ITEMS.register("ascension_cod_stew",
                () -> new AscensionCodStewItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(15, 12)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(90), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(90), 0), 1.0F)
                                .build())));

        DIMENSIONAL_JELL = ITEMS.register("dimensional_jell",
                () -> new DimensionalJellItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(25, 20)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(90), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(90), 0), 1.0F)
                                .build())));

        ROAST_NEEDLE = ITEMS.register("roast_needle",
                () -> new RoastNeedleItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(5, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.UNLUCK, sToTick(90), 4), 1.0F)
                                .build())));

        CRYSTAL_CANDY = ITEMS.register("crystal_candy",
                () -> new CrystalCandyItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(12, 8)
                                .effect(() -> new MobEffectInstance(MobEffects.LUCK, sToTick(90), 4), 1.0F)
                                .build())));


//        MALEVOLENT_SHRINE_FOCUS = ITEMS.register("malevolent_shrine_focus",
//                () -> new PetroleumMistFocus(new MalevolentShrineSpell()));
    }

    private static FoodProperties.Builder simpleFoodItemProperties(int nutrition, float saturationMod) {
        return new FoodProperties.Builder()
                .alwaysEat()
                .nutrition(nutrition)
                .saturationMod(saturationMod / nutrition);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
        MENUS.register(eventBus);
    }
}