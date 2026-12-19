package net.v_black_cat.goetydelight.item;

import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.ModBlocks;
import net.v_black_cat.goetydelight.compat.goetyrevelation.item.*;
import net.v_black_cat.goetydelight.effect.ModEffects;
import net.v_black_cat.goetydelight.entities.ModEntities;
import net.v_black_cat.goetydelight.item.food.*;
import net.v_black_cat.goetydelight.spell.CropGrowthSpell;
import net.v_black_cat.goetydelight.spell.GrassCuttingSpell;
import net.v_black_cat.goetydelight.spell.HoeHarvestSpell;
import net.v_black_cat.goetydelight.spell.LaowangSpell;
import net.v_black_cat.goetydelight.spell.LoveAndFertilitySpell;
import net.v_black_cat.goetydelight.spell.MarbleWaterSpell;
import net.v_black_cat.goetydelight.spell.RichSoilSpell;
import net.v_black_cat.goetydelight.spell.TreeGrowthSpell;
import net.v_black_cat.goetydelight.item.food.BaklavaItem;
import net.v_black_cat.goetydelight.item.food.BowlFoodItem;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.Random;
import java.util.function.Supplier;

import static com.Polarice3.Goety.common.effects.GoetyEffects.*;
import static net.v_black_cat.goetydelight.util.TimeConverter.minToTick;
import static net.v_black_cat.goetydelight.util.TimeConverter.sToTick;
import static vectorwing.farmersdelight.common.registry.ModItems.basicItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GoetyDelight.MODID);

    // ==================== 物品声明区域 ====================
    // 块物品
    public static final RegistryObject<Item> METAMORPHIC_SCENT_GRASS;

    //刷子
    public static final RegistryObject<Item> CURSED_METAL_BRUSH;
    public static final RegistryObject<Item> DARK_BRUSH;
    // 刀具物品
    public static final RegistryObject<Item> CURSED_INGOT_KNIFE;
    public static final RegistryObject<Item> DARK_KNIFE;

    // 武器物品
    public static final RegistryObject<Item> MARBLE_OP_SWORD;
    public static final RegistryObject<Item> FALSE_PROVERBS;
    public static final RegistryObject<Item> PARASITIZED_WARDEN;
    public static final RegistryObject<Item> VIZIERS_COOKBOOK;
    //刷怪蛋

    public static final RegistryObject<Item> GHOST_FARMER_SPAWN_EGG;
    // 食物物品
    public static final RegistryObject<Item> GOETYDELIGHT_ICON;
    public static final RegistryObject<Item> TAINTED_DRINK;
    public static final RegistryObject<Item> REJECTED_DARK_MEAT_SOUP;
    public static final RegistryObject<Item> SIBLING_SUNDAE;
    public static final RegistryObject<Item> PROMOTION_HARD_CANDY;
    public static final RegistryObject<Item> CUP;
    public static final RegistryObject<Item> TOXIC_MEAL;
    public static final RegistryObject<Item> POACHED_NETHER_WART_EGG;
    public static final RegistryObject<Item> ECTOPLASM_JELLY;
    public static final RegistryObject<Item> ROASTED_CORPSE_MAGGOTS;
    public static final RegistryObject<Item> WHITE_SHARK_CANDY;
    public static final RegistryObject<Item> WHITE_SHARK_SUGAR_PACK;
    public static final RegistryObject<Item> SUNSHINE_SUGAR_BUN;
    public static final RegistryObject<Item> CANDY_FISH;
    public static final RegistryObject<Item> GRAPE_SLUSH;
    public static final RegistryObject<Item> DAVID_MARTINES;
    public static final RegistryObject<Item> FROG_LEG_SANDWICH;
    public static final RegistryObject<Item> SPIDER_EGG_BUBBLE_TEA;
    public static final RegistryObject<Item> SAUCE_GRILLED_CANDY_FISH;
    public static final RegistryObject<Item> CRYING_SHARK_SUGAR_PACK;
    public static final RegistryObject<Item> SEVEN_LEAF_PUDDING;
    public static final RegistryObject<Item> BEAR_PAW;
    // ===== 1.21.1 独占食物移植 =====
    public static final RegistryObject<Item> BREAM;
    public static final RegistryObject<Item> COOKED_BREAM;
    public static final RegistryObject<Item> SHARK_FIN;
    public static final RegistryObject<Item> COOKED_SHARK_FIN;
    public static final RegistryObject<Item> TAIYAKI;
    public static final RegistryObject<Item> BRAISED_BEAR_PAW;

    public static final RegistryObject<Item> CAKE;
    public static final RegistryObject<Item> OMINOUS_ICE_CREAM;
    public static final RegistryObject<Item> ECTOPLASMIC_MELON;
    public static final RegistryObject<Item> BLUE_ECTOPLASMIC_SUNDAE;
    public static final RegistryObject<Item> SKULL_SHOT;
    public static final RegistryObject<Item> NIGHT_HEART_PEA_SOUP;
    public static final RegistryObject<Item> POACHED_SPIDER_EGG;
    public static final RegistryObject<Item> GRILL_FROG_LEG;
    public static final RegistryObject<Item> FRENZIED_FUNGUS_POP_ROCKS;
    public static final RegistryObject<Item> SOUL_CONVERGENCE_ROOM;
    public static final RegistryObject<Item> SOUL_CONVERGENCE_ROOM_2;
    public static final RegistryObject<Item> BONE_LORD_ASH_RICE;
    public static final RegistryObject<Item> RUBY_HARD_CANDY;
    public static final RegistryObject<Item> GREEN_CANDY;
    public static final RegistryObject<Item> GREEN_SUGAR;
    public static final RegistryObject<Item> SHADOW_CRYSTAL_CANDY;
    public static final RegistryObject<Item> GREEN_TEA;
    public static final RegistryObject<Item> GHOST_CAKE_SLICE;
    public static final RegistryObject<Item> STRAWBERRY_CAKE_SLICE;
    public static final RegistryObject<Item> STRAWBERRY;
    public static final RegistryObject<Item> ZHUMI_CAKE_SLICE;
    public static final RegistryObject<Item> CAN_OF_CANDY;
    public static final RegistryObject<Item> CRISP_BISCUIT;
    public static final RegistryObject<Item> ROTTEN_CORPSE_MAGGOT_FEAST;
    public static final RegistryObject<Item> CORPSE_MAGGOT;
    public static final RegistryObject<Item> QUICK_GROWING_SEED_POPCORN;
    public static final RegistryObject<Item> NETHER_STYLE_FRIED_EGG_SANDWICH;
    public static final RegistryObject<Item> EXOTIC_BREAKFAST;
    public static final RegistryObject<Item> JUNGLE_SALAD;
    public static final RegistryObject<Item> BOILING_BLOOD_BREW;
    public static final RegistryObject<Item> VILLAGERS_FEAST;
    public static final RegistryObject<Item> NETHER_WART_OMELETTE;
    public static final RegistryObject<Item> WARPED_WART_OMELETTE;
    public static final RegistryObject<Item> FULL_SPIDER_FEAST;
    public static final RegistryObject<Item> LIQUID_VOID_TEA_DRINK;
    public static final RegistryObject<Item> PURE_DRINK;
    public static final RegistryObject<Item> LICHS_CHAOS_STEW;
    public static final RegistryObject<Item> MAGIC_QUARTZ_COOKIE;
    public static final RegistryObject<Item> BOWL_OF_SNAP_UNHOLY_TRIPE;
    public static final RegistryObject<Item> SUNDAE_OF_THE_PHILOSOPHERS_POTION;
    public static final RegistryObject<Item> THE_BOX_OF_THE_DEAD;
    public static final RegistryObject<Item> RING_PACKED_VOID_GEL_JELLY;
    public static final RegistryObject<Item> STUFFED_TALL_SKULL_RICE;
    public static final RegistryObject<Item> OMINOUS_RAMUNE;
    public static final RegistryObject<Item> BOAT_STUFFED_ROASTED_WARDEN_HEAD;
    public static final RegistryObject<Item> BOAT_STUFFED_ROASTED_WARDEN_HAND;
    public static final RegistryObject<Item> BOAT_STUFFED_ROASTED_WARDEN_BODY;
    public static final RegistryObject<Item> BOAT_STUFFED_ROASTED_WARDEN_LEG;
    public static final RegistryObject<Item> BOAT_STUFFED_ROASTED_WARDEN_SOUP;
    public static final RegistryObject<Item> ANCIENT_ENCHANTED_GOLDEN_APPLE;
    public static final RegistryObject<Item> NOT_ANYTHING;
    public static final RegistryObject<Item> ROAST_LAOWANG;
    public static final RegistryObject<Item> POLARICE;
    public static final RegistryObject<Item> METAMORPHIC_SCENT_FRUIT;
    public static final RegistryObject<Item> FORBIDDDEN_SOUP_BUN;
    public static final RegistryObject<Item> HIDDEN_PANCAKE;
    public static final RegistryObject<Item> CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE;
    public static final RegistryObject<Item> OBSIDIAN_THICK_SOUP;
    public static final RegistryObject<Item> SHAWARMA;
    public static final RegistryObject<Item> RAKI;
    public static final RegistryObject<Item> MENEMEN_WITH_BREAD;
    public static final RegistryObject<Item> BAKLAVA;
    public static final RegistryObject<Item> CUSTOM_DOLL;
    public static final RegistryObject<Item> BISCAT;
    public static final RegistryObject<Item> RUBY_SYRUP;
    public static final RegistryObject<Item> ROAST_LAOWANG_EAR;
    public static final RegistryObject<Item> ROAST_LAOWANG_FEET;
    public static final RegistryObject<Item> ROAST_LAOWANG_HEAD;
    public static final RegistryObject<Item> ROAST_LAOWANG_LEG;
    public static final RegistryObject<Item> ONION_PORK_CHOP_RICE;
    public static final RegistryObject<Item> ECTOPLASMIC_MELON_SALAD;
    public static final RegistryObject<Item> ROAST_SPIDER_EGG;
    public static final RegistryObject<Item> BOAT_PLATE;
    public static final RegistryObject<Item> TEN_THOUSAND_POISON_FEAST;
    public static final RegistryObject<Item> UNHOLY_SAUCE;
    public static final RegistryObject<Item> COLDLEMONLEAF;
    public static final RegistryObject<Item> THERMAL_PULSE_PIE;
    public static final RegistryObject<Item> HAO_ZI;
    public static final RegistryObject<Item> ROAST_HAO_ZI;
    public static final RegistryObject<Item> UNHOLY_COMMUNION;
    public static final RegistryObject<Item> FLATTENED_HAO_ZI;

    //种子
    public static final RegistryObject<Item> ECTOPLASMIC_MELON_SEEDS;
    public static final RegistryObject<Item> METAMORPHIC_SCENT_GRASS_SEEDS;

    // 聚晶（法杖 Focus）
    public static final RegistryObject<Item> GRASS_CUTTING_FOCUS;
    public static final RegistryObject<Item> HOE_FOCUS;
    public static final RegistryObject<Item> MARBLE_FOCUS;
    public static final RegistryObject<Item> LOVE_AND_FERTILITY_FOCUS;
    public static final RegistryObject<Item> RICH_SOIL_FOCUS;
    public static final RegistryObject<Item> LAOWANG_FOCUS;
    public static final RegistryObject<Item> TREE_GROWTH_FOCUS;
    public static final RegistryObject<Item> CROP_GROWTH_FOCUS;
//    public static final RegistryObject<Item> MENU;
    public static final RegistryObject<Item> DOLL_ITEM;

    // ==================== 效果供应商常量 ====================
    public static final Supplier<MobEffect> COMFORT_EFFECT_SUPPLIER = farmersDelightBuff("comfort");
    public static final Supplier<MobEffect> NOURISHMENT_EFFECT_SUPPLIER = farmersDelightBuff("nourishment");
    public static final Supplier<MobEffect> WILD_RAGE_EFFECT_SUPPLIER = goetyBuff("wild_rage");
    public static final Supplier<MobEffect> RAMPAGE_EFFECT_SUPPLIER = goetyBuff("rampage");
    public static final Supplier<MobEffect> FORTUNATE_EFFECT_SUPPLIER = goetyBuff("fortunate");
    public static final Supplier<MobEffect> CHILL_HIDE_EFFECT_SUPPLIER = goetyBuff("chill_hide");
    public static final Supplier<MobEffect> CURSED_EFFECT_SUPPLIER = goetyBuff("cursed");
    public static final Supplier<MobEffect> CORPSE_EATER_EFFECT_SUPPLIER = goetyBuff("corpse_eater");
    public static final Supplier<MobEffect> SHADOW_WALK_EFFECT_SUPPLIER = goetyBuff("shadow_walk");
    public static final Supplier<MobEffect> CLIMBING_EFFECT_SUPPLIER = goetyBuff("climbing");
    public static final Supplier<MobEffect> FROG_LEG_EFFECT_SUPPLIER = goetyBuff("frog_leg");
    public static final Supplier<MobEffect> CHARGED_EFFECT_SUPPLIER = goetyBuff("charged");
    public static final Supplier<MobEffect> SOUL_ARMOR_EFFECT_SUPPLIER = goetyBuff("soul_armor");
    public static final Supplier<MobEffect> BUFF_EFFECT_SUPPLIER = goetyBuff("buff");
    public static final Supplier<MobEffect> SAVE_EFFECTS_SUPPLIER = goetyBuff("save_effects");
    public static final Supplier<MobEffect> PHOTOSYNTHESIS_SUPPLIER = goetyBuff("photosynthesis");
    public static final Supplier<MobEffect> FROSTY_AURA_SUPPLIER = goetyBuff("frosty_aura");
    public static final Supplier<MobEffect> FIERY_AURA_SUPPLIER = goetyBuff("fiery_aura");
    public static final Supplier<MobEffect> ILLAGUE = goetyBuff("illague");
    public static final Supplier<MobEffect> VENOMOUS_HANDS = goetyBuff("venomous_hands");
    public static final Supplier<MobEffect> ELECTRIFIED = goetyBuff("electrified");
    public static final Supplier<MobEffect> RALLIED = goetyBuff("rallied");

    // ==================== 静态初始化块：物品定义区域 ====================
    static {

        NOT_ANYTHING = ITEMS.register("not_anything",
                () -> new Item(basicItem().stacksTo(1)));

        BOAT_PLATE = ITEMS.register("boat_plate",
                () -> new Item(basicItem().stacksTo(64)));

        CUSTOM_DOLL = ITEMS.register("custom_doll", () -> new CustomDollItem(ModBlocks.CUSTOM_DOLL.get()));

        METAMORPHIC_SCENT_GRASS = ITEMS.register("metamorphic_scent_grass",
            () -> new MetamorphicScentGrassItem(basicItem().stacksTo(64).food(simpleFoodItemProperties(2,3).build())));

        //诅咒金属刀
        CURSED_INGOT_KNIFE = registerWithTab("cursed_ingot_knife",
                () -> new KnifeItem(ModTiers.SPECIAL, 0F, -2.0F, basicItem().durability(256)));

        //黑暗金属刀
        DARK_KNIFE = registerWithTab("dark_knife",
                () -> new DarkKnifeItem(ModTiers.DARK, 1F, -2.0F, basicItem().durability(512)));

        FALSE_PROVERBS = ITEMS.register("false_proverbs",
                () -> new FalseProverbsItem(ModTiers.VOID, 9,-2, basicItem().rarity(Rarity.EPIC)));


        //诅咒金属刷子
        CURSED_METAL_BRUSH = ITEMS.register("cursed_metal_brush",
                () -> new DarkBrushItem(basicItem().durability(64),2));

        //黑暗金属刷子
        DARK_BRUSH = ITEMS.register("dark_brush",
                () -> new DarkBrushItem(basicItem().durability(64),3));

        //大理石op剑
        MARBLE_OP_SWORD = ITEMS.register("marble_op_sword",
                () -> new MarbleOpSwordItem(Tiers.WOOD, 1, 2, basicItem().rarity(Rarity.EPIC)));

        PARASITIZED_WARDEN = ITEMS.register("parasitized_warden",
                () -> new Item(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON)));

        VIZIERS_COOKBOOK = ITEMS.register("viziers_cookbook",
                () -> new ViziersCookbookItem());

        GOETYDELIGHT_ICON = ITEMS.register("goetydelight_icon",
                () -> simpleFoodItem(666, 666, true));

        TAINTED_DRINK = ITEMS.register("tainted_drink",
                () -> new CustomDrinkItem(basicItem().stacksTo(1).rarity(Rarity.RARE).rarity(Rarity.RARE).food(
                        simpleFoodItemProperties(4, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 150, 1), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 1), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), minToTick(3), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.ZOMBIFIED_PIGLIN_BRUTE_SERVANT_SUPPORT.get(), minToTick(6), 0), 1.0F)
                                .build())));

        PURE_DRINK = ITEMS.register("pure_drink",
                () -> new CustomDrinkItem(basicItem().stacksTo(1).rarity(Rarity.RARE).food(
                        simpleFoodItemProperties(4, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 600, 3), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 3), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), minToTick(15), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.ZOMBIFIED_PIGLIN_BRUTE_SERVANT_SUPPORT.get(), minToTick(30), 0), 1.0F)
                                .build())) {
                    @Override
                    public boolean isFoil(ItemStack pStack) {
                        return true;
                    }
                });

        CUP = ITEMS.register("eternal_refusal_of_black_meat_soup",
                () -> new EternalRefusalOfBlackMeatSoupItem(basicItem().stacksTo(1).rarity(Rarity.RARE).food(
                        simpleFoodItemProperties(10, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 600, 0), 1.0F)
                                .effect(() -> {
                                    int randomAmplifier = new Random().nextInt(5);
                                    return new MobEffectInstance(MobEffects.POISON, 600, randomAmplifier, false, true);
                                }, 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, 600, 1), 1.0F)
                                .build())));

        REJECTED_DARK_MEAT_SOUP = ITEMS.register("rejected_dark_meat_soup",
                () -> new RejectedDarkMeatSoupItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(10, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 600, 0), 1.0F)
                                .effect(() -> {
                                    int randomAmplifier = new Random().nextInt(5);
                                    return new MobEffectInstance(MobEffects.POISON, 600, randomAmplifier, false, true);
                                }, 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, 600, 1), 1.0F)
                                .build())));

        PROMOTION_HARD_CANDY = ITEMS.register("promotion_hard_candy",
                () -> simpleFoodItem(1, 1, true));

        TOXIC_MEAL = ITEMS.register("toxic_meal",
                () -> new ToxicMealItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(8, 4)
                                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 2000, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.POISON, 2000, 9), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WEAKNESS, 2000, 4), 1.0F)
                                .build())));
        POACHED_NETHER_WART_EGG = ITEMS.register("poached_nether_wart_egg",
                () -> new PoachedNetherWartEggItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(7, 2).fast().build())));
        ECTOPLASM_JELLY = ITEMS.register("ectoplasm_jelly",
                () -> simpleFastFoodItem(4, 4, false));
        FROG_LEG_SANDWICH = ITEMS.register("frog_leg_sandwich",
                () -> simpleFoodItem(10, 8, false));
        ROAST_LAOWANG_EAR = ITEMS.register("roast_laowang_ear",
                () -> simpleFoodItem(6, 6, false));

        SPIDER_EGG_BUBBLE_TEA = ITEMS.register("spider_egg_bubble_tea",
                () -> new CustomDrinkItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(CLIMBING_EFFECT_SUPPLIER.get(), minToTick(7), 0), 1.0F)
                                .build())));

        BOILING_BLOOD_BREW = ITEMS.register("boiling_blood_brew",
                () -> new CustomDrinkItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(FIERY_AURA_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        NETHER_STYLE_FRIED_EGG_SANDWICH = ITEMS.register("nether_style_fried_egg_sandwich",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(11, 6)
                                .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, minToTick(8), 0), 1.0F)
                                .build())));

        EXOTIC_BREAKFAST = ITEMS.register("exotic_breakfast",
                () -> new Item(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(WILD_RAGE_EFFECT_SUPPLIER.get(), minToTick(1), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(3), 0), 1.0F)
                                .build())));

        VILLAGERS_FEAST = ITEMS.register("villagers_feast",
                () -> new Item(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(16, 10)
                                .effect(() -> new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, minToTick(3), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        JUNGLE_SALAD = ITEMS.register("jungle_salad",
                () -> new BowlFoodItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(8, 4)
                                .effect(() -> new MobEffectInstance(PHOTOSYNTHESIS_SUPPLIER.get(), minToTick(2), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(1), 0), 1.0F)
                                .build())));

        QUICK_GROWING_SEED_POPCORN = ITEMS.register("quick_growing_seed_popcorn",
                () -> new Item(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(MobEffects.SATURATION, 20, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(PHOTOSYNTHESIS_SUPPLIER.get(), minToTick(2), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));


        SAUCE_GRILLED_CANDY_FISH = ITEMS.register("sauce_grilled_candy_fish",
                () ->  new SauceGrilledCandyFishItem(basicItem().stacksTo(8).food(
                        simpleFoodItemProperties(9, 6)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(FIERY_AURA.get(), minToTick(1), 0), 1.0F)
                                .build())));

        CANDY_FISH = ITEMS.register("candy_fish",
                () -> new CandyFishItem(basicItem().stacksTo(8).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(2), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, minToTick(3), 0), 1.0F)
                                .build())));

        // ===== 1.21.1 独占食物移植 =====
        // 饱和度换算：1.21.1 写 saturationModifier(M)，本项目 helper 第二参 = M × nutrition
        //（两边最终都是 nutrition × modifier × 2，故换算后效果与 1.21.1 一致）
        BREAM = ITEMS.register("bream",
                () -> new Item(basicItem().stacksTo(64).food(
                        new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).build())));

        COOKED_BREAM = ITEMS.register("cooked_bream",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(6, 4.8F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        SHARK_FIN = ITEMS.register("shark_fin",
                () -> new Item(basicItem().stacksTo(64).food(
                        new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).build())));

        COOKED_SHARK_FIN = ITEMS.register("cooked_shark_fin",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(5, 4.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, sToTick(60), 0), 1.0F)
                                .build())));

        TAIYAKI = ITEMS.register("taiyaki",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(8, 5.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(3), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, sToTick(30), 0), 1.0F)
                                .build())));

        BRAISED_BEAR_PAW = ITEMS.register("braised_bear_paw",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(9, 7.5F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(8), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(RAMPAGE_EFFECT_SUPPLIER.get(), 3600, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, minToTick(1), 0), 1.0F)
                                .build())));

        WHITE_SHARK_SUGAR_PACK = ITEMS.register("sugar_pack",
                () -> new Item(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(4), 0), 1.0F)
                                .build())));

        WHITE_SHARK_CANDY = ITEMS.register("sugar_scepter",
                () ->  new SugarScepterItem(basicItem().stacksTo(8).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(30), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        SIBLING_SUNDAE = ITEMS.register("possible_holy_representative",
                () -> new SiblingSundaeItem(basicItem().stacksTo(8).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(6, 5)
                                .effect(() -> new MobEffectInstance(INSIGHT.get(), minToTick(2.5F), 3), 1.0F)
                                .build())));


        ROASTED_CORPSE_MAGGOTS = ITEMS.register("roasted_corpse_maggots",
                () -> new RoastedCorpseMaggotsitem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        simpleFoodItemProperties(5, 2)
                                .build())));


        CORPSE_MAGGOT = ITEMS.register("corpse_maggot",
                () -> new CorpseMaggotItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(3, 1)
                                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, sToTick(10), 0), 1.0F)
                                .build())));


        CRYING_SHARK_SUGAR_PACK = ITEMS.register("cry_sugar_pack",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(7, 4)
                                .effect(() -> new MobEffectInstance(ModEffects.HYDRATION.get(), minToTick(15), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        SUNSHINE_SUGAR_BUN = ITEMS.register("sunshine_sugar_bun",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(7, 4)
                                .effect(() -> new MobEffectInstance(PHOTOSYNTHESIS_SUPPLIER.get(), minToTick(15), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        GRAPE_SLUSH = ITEMS.register("grape_slush",
                () -> new NoGlassBottleDrinkItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(9, 6)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(),sToTick(90), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(FROSTY_AURA_SUPPLIER.get(), 600, 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        // 大卫·马丁内斯：喝下 -> 远地点 -> 结束后赛博精神病
        DAVID_MARTINES = ITEMS.register("david_martines",
                () -> new DavidMartinesItem(ModBlocks.DAVID_MARTINES.get(), basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(4, 2).build())));

        SEVEN_LEAF_PUDDING = ITEMS.register("sweet_berry_pudding",
                () -> new SevenLeafPuddingItem(basicItem().stacksTo(64).craftRemainder(Items.BOWL).food(
                        simpleFoodItemProperties(7, 5)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, minToTick(1.5F), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(1), 0), 1.0F)
                                .build())));

        BEAR_PAW = ITEMS.register("bear_paw",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(6, 5)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(30), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(RAMPAGE_EFFECT_SUPPLIER.get(), 2400, 0), 1.0F)
                                .build())));
        CAKE = ITEMS.register("royal_cake",
                () -> new CakeItem(basicItem().stacksTo(64).rarity(Rarity.RARE).food(
                        simpleFoodItemProperties(6, 3)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), 4500, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(FORTUNATE_EFFECT_SUPPLIER.get(), 1500, 2), 1.0F)
                                .effect(() -> new MobEffectInstance(BOTTLING.get(), 1500, 2), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1500, 1), 1.0F)
                                .build())));
        OMINOUS_ICE_CREAM = ITEMS.register("ominous_ice_cream",
                () -> new OminousIceCreamItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                                simpleFoodItemProperties(8, 5)
                                        .effect(() -> new MobEffectInstance(MobEffects.BAD_OMEN, minToTick(5), 4), 1.0F)
                                        .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), sToTick(60), 0), 1.0F)
                                        .build())));
        ECTOPLASMIC_MELON = ITEMS.register("ectoplasmic_melon",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(3, 1)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), 100, 0), 1.0F)
                                .build())));
        BLUE_ECTOPLASMIC_SUNDAE = ITEMS.register("blue_ectoplasmic_sundae",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(FORTUNATE_EFFECT_SUPPLIER.get(), minToTick(2), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(90), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), sToTick(90), 0), 1.0F)
                                .build())));

        SKULL_SHOT = ITEMS.register("skull_shot",
                () -> new NoGlassBottleDrinkItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(CORPSE_EATER_EFFECT_SUPPLIER.get(), 1200, 0), 1.0F)
                                .build())));

        NIGHT_HEART_PEA_SOUP = ITEMS.register("night_heart_pea_soup",
                () -> new NightHeartPeaSoupItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(7, 3)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(5), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(150), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(8), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SERVANT_REINFORCEMENT.get(), minToTick(3), 0), 1.0F)
                                .build())));
        POACHED_SPIDER_EGG = ITEMS.register("poached_spider_egg",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(5, 2)
                                .effect(() -> new MobEffectInstance(CLIMBING_EFFECT_SUPPLIER.get(), 200, 0), 1.0F)
                                .fast()
                                .build())));
        GRILL_FROG_LEG = ITEMS.register("grill_frog_leg",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(FROG_LEG_EFFECT_SUPPLIER.get(), 1200, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 400, 1), 1.0F)
                                .build())));
        FRENZIED_FUNGUS_POP_ROCKS = ITEMS.register("frenzied_fungus_pop_rocks",
                () -> new FrenziedFungusPopRocksItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(6, 4)
                                .build())));
        SOUL_CONVERGENCE_ROOM = ITEMS.register("gathering_soul_embryos",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(8, 12)
                                .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 200, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(SOUL_ARMOR_EFFECT_SUPPLIER.get(), 1200, 1), 1.0F)
                                .build())));
        SOUL_CONVERGENCE_ROOM_2 = ITEMS.register("soul_convergence_room",
                () -> new Item(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(20, 30)
                                .effect(() -> new MobEffectInstance(SOUL_ARMOR_EFFECT_SUPPLIER.get(), 6000, 4), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.HEALTH_BOOST, 6000, 2), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(10), 0), 1.0F)
                                .build())));
        BONE_LORD_ASH_RICE = ITEMS.register("bone_lord_ash_rice",
                () -> new BoneLordAshRiceItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        simpleFoodItemProperties(6, 4)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), minToTick(3), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(BUFF_EFFECT_SUPPLIER.get(), minToTick(3), 2), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(CORPSE_EATER.get(), minToTick(1), 2), 1.0F)
                                .build())));
        RUBY_HARD_CANDY = ITEMS.register("ruby_hard_candy",
                () -> new RubyHardCandyItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(10, 8)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_MASTERY.get(), minToTick(10), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_DURATION.get(), minToTick(10), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, minToTick(3), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(10), 0), 1.0F)
                                .build())));
        GREEN_CANDY = ITEMS.register("green_candy",
                () -> new GreenCandyItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(3, 2.25F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(90), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, sToTick(120), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_MASTERY.get(), sToTick(60), 0), 1.0F)
                                .build())));

        // 翡翠糖粉：食用回复 1 饱食度，提供 10s 滋养与 15s 迅捷 II
        GREEN_SUGAR = ITEMS.register("green_sugar",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(1, 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(10), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, sToTick(15), 1), 1.0F)
                                .build())));

        // 阴影水晶糖：0 饱食度、3 饱和度，120s 寒庇 II、1s 诅咒、5s 再生 IV
        SHADOW_CRYSTAL_CANDY = ITEMS.register("shadow_crystal_candy",
                () -> new ShadowCrystalCandyItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON).food(
                        new FoodProperties.Builder()
                                .alwaysEat()
                                .nutrition(0)
                                .saturationMod(0.0F)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), sToTick(120), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(CURSED_EFFECT_SUPPLIER.get(), sToTick(1), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(5), 3), 1.0F)
                                .build())));
        CAN_OF_CANDY = ITEMS.register("can_of_candy",
                () -> new net.v_black_cat.goetydelight.item.CanOfCandyBlockItem(
                        net.v_black_cat.goetydelight.block.ModBlocks.CAN_OF_CANDY.get(),
                        new Item.Properties().stacksTo(1)));

        // 翡翠凉茶：4 饱食度 / 6 饱和度 / 150s 滋养 / 180s 迅捷 I / 30s 寒庇 I
        GREEN_TEA = ITEMS.register("green_tea",
                () -> new NoGlassBottleDrinkItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(4, 3.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(150), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, sToTick(180), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), sToTick(30), 0), 1.0F)
                                .build())));

        // 诡怪蛋糕切片：2 饱食度 / 4 饱和度，+450 灵魂能量（ISoulFood），90s 寒庇 IV、30s 再生 III、600s 猎杀拒止
        GHOST_CAKE_SLICE = ITEMS.register("ghost_cake_slice",
                () -> new GhostCakeSliceItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(2, 2.0F)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), sToTick(90), 3), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(30), 2), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), sToTick(600), 0), 1.0F)
                                .build())));

        // 草莓蛋糕切片：2 饱食度 / 3 饱和度，再生 II 15s
        STRAWBERRY_CAKE_SLICE = ITEMS.register("strawberry_cake_slice",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(2, 1.5F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(15), 1), 1.0F)
                                .build())));

        // 以下为猪咪蛋糕相关（隐藏内容）：仅当游戏里存在 TachibanaHikari 时才注册
        boolean hiddenPlayer = net.v_black_cat.goetydelight.util.HiddenPlayerChecker.hasHiddenPlayer();
        STRAWBERRY = hiddenPlayer ? ITEMS.register("strawberry",
                () -> new StrawberryItem(basicItem().stacksTo(64).food(
                        new FoodProperties.Builder()
                                .alwaysEat()
                                .nutrition(0)
                                .saturationMod(0.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(300), 14), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(1), 254), 1.0F)
                                .build()))) : null;

        // 猪咪蛋糕切片：通用抗性 II 1 分钟 + 再生 III 30s（玩家相关效果在 ZhumiCakeSliceItem 里）
        ZHUMI_CAKE_SLICE = hiddenPlayer ? ITEMS.register("zhumi_cake_slice",
                () -> new ZhumiCakeSliceItem(basicItem().stacksTo(64).food(
                        new FoodProperties.Builder()
                                .alwaysEat()
                                .nutrition(0)
                                .saturationMod(0.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(60), 1), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(30), 2), 1.0F)
                                .build()))) : null;
        CRISP_BISCUIT = ITEMS.register("crisp_biscuit",
                () -> new CrispBiscuitItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(9, 6)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 2), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.SPELL_MASTERY.get(), minToTick(2), 0), 1.0F)
                                .build())));
        ROTTEN_CORPSE_MAGGOT_FEAST = ITEMS.register("rotten_corpse_maggot_feast",
                () -> new RottenCorpseMaggotFeastItem(basicItem().stacksTo(16).food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(2), 0), 1.0F)
                                .build())));
        NETHER_WART_OMELETTE = ITEMS.register("nether_wart_omelette",
                () -> new NetherWartOmeletteItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(6, 2)
                                .build())));
        WARPED_WART_OMELETTE = ITEMS.register("warped_wart_omelette",
                () -> new WarpedWartOmeletteItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(6, 2)
                                .build())));
        FULL_SPIDER_FEAST = ITEMS.register("full_spider_feast",
                () -> new Item(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(3), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(CLIMBING.get(), minToTick(5), 0), 1.0F)
                                .build())));
        LIQUID_VOID_TEA_DRINK = ITEMS.register("liquid_void_tea_drink",
                () -> new LiquidVoidTeaDrinkItem(basicItem().stacksTo(16)
                        .food(new FoodProperties.Builder()
                                .nutrition(0)
                                .alwaysEat()
                               .build())));

        LICHS_CHAOS_STEW = ITEMS.register("lichs_chaos_stew",
                () -> new LichsChaosStewItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(16, 12)
                                .effect(() -> new MobEffectInstance(SAVE_EFFECTS.get(), -1, 2), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.WIGHT_DENIAL.get(), minToTick(30), 0,false,false), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, -1, 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, minToTick(10), 2), 1.0F)
                                .build())));
        MAGIC_QUARTZ_COOKIE = ITEMS.register("magic_quartz_cookie",
                () -> new MagicQuartzCookieItem(basicItem().stacksTo(64).food(
                        simpleFoodItemProperties(8, 4)
                               .build())));
        BOWL_OF_SNAP_UNHOLY_TRIPE = ITEMS.register("bowl_of_snap_unholy_tripe",
                () -> new SnapUnholyTripeItem(basicItem().stacksTo(16).rarity(Rarity.RARE).craftRemainder(Items.BOWL).food(
                        simpleFoodItemProperties(18, 20)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(10), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.SATURATION, sToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), minToTick(2), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE,  minToTick(10), 0), 1.0F)
                                .build())));
        SUNDAE_OF_THE_PHILOSOPHERS_POTION = ITEMS.register("sundae_of_the_philosophers_potion",
                () -> new SundaeOfThePhilosophersPotionItem(basicItem().stacksTo(16).rarity(Rarity.EPIC).food(
                        simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(SAVE_EFFECTS.get(), -1, 1,false,false), 1.0F)
                                .effect(() -> new MobEffectInstance(GOLD_TOUCHED.get(), minToTick(30), 0,false,false), 1.0F)
                                .effect(() -> new MobEffectInstance(SOUL_ARMOR.get(), -1, 1,false,false), 1.0F)
                                .build())));
        THE_BOX_OF_THE_DEAD = ITEMS.register("the_box_of_the_dead",
                () -> new TheBoxOfTheDeadItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        simpleFoodItemProperties(6, 3)
                                .effect(() -> new MobEffectInstance(CURSED.get(), sToTick(20), 1), 1.0F)
                                .build())));
        RING_PACKED_VOID_GEL_JELLY = ITEMS.register("ring_packed_void_gel_jelly",
                () -> new FoiledBowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64)
                        .food(
                        simpleFoodItemProperties(8, 4)
                                .effect(() -> new MobEffectInstance(ModEffects.VOID_AFFIX.get(), sToTick(60), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(300), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(MobEffects.HUNGER, sToTick(60), 4), 1.0F)
                                .build())));
        STUFFED_TALL_SKULL_RICE = ITEMS.register("stuffed_tall_skull_rice",
                () -> new StuffedTallSkullRiceItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64)
                        .food(
                        simpleFoodItemProperties(8, 5)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(60), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(PHOTOSYNTHESIS.get(), minToTick(5), 1), 1.0F)
                                .build())));

        OMINOUS_RAMUNE = ITEMS.register("ominous_ramune",
                    () -> new GlassBottleFoodItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(
                                simpleFoodItemProperties(2, 1)
                                        .effect(() -> new MobEffectInstance(ModEffects.TINGLING.get(), sToTick(60), 0), 1.0F)
                                        .build())));

        BOAT_STUFFED_ROASTED_WARDEN_HEAD = ITEMS.register("boat_stuffed_roasted_warden_head",
                    () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(simpleFoodItemProperties(25, 20)
                                        .effect(() ->new MobEffectInstance(SOUL_ARMOR.get(), minToTick(5), 3), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(10), 0), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, minToTick(5), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(5), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.WARDEN.get(), minToTick(10), 0), 1.0F)
                                        .build())));

        BOAT_STUFFED_ROASTED_WARDEN_HAND = ITEMS.register("boat_stuffed_roasted_warden_hand",
                    () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(simpleFoodItemProperties(30, 25)
                                        .effect(() ->new MobEffectInstance(SOUL_ARMOR.get(), minToTick(5), 3), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(10), 0), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, minToTick(5), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(5), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.WARDEN.get(), minToTick(10), 0), 1.0F)
                                        .build())));

        BOAT_STUFFED_ROASTED_WARDEN_BODY = ITEMS.register("boat_stuffed_roasted_warden_body",
                    () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(simpleFoodItemProperties(40, 30)
                                        .effect(() ->new MobEffectInstance(SOUL_ARMOR.get(), minToTick(5), 3), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(15), 0), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, minToTick(7.5f), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(7.5f), 1), 1.0F)
                                        .effect(() ->new MobEffectInstance(ModEffects.WARDEN.get(), minToTick(15), 0), 1.0F)
                                        .build())));

        BOAT_STUFFED_ROASTED_WARDEN_LEG = ITEMS.register("boat_stuffed_roasted_warden_leg",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(simpleFoodItemProperties(30, 25)
                                .effect(() ->new MobEffectInstance(SOUL_ARMOR.get(), minToTick(5), 3), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(10), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, minToTick(5), 1), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(5), 1), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.WARDEN.get(), minToTick(10), 0), 1.0F)
                                .build())));

        BOAT_STUFFED_ROASTED_WARDEN_SOUP = ITEMS.register("boat_stuffed_roasted_warden_soup",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(simpleFoodItemProperties(40, 30)
                                .effect(() ->new MobEffectInstance(SOUL_ARMOR.get(), minToTick(5), 3), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.HUNTING_DENIAL.get(), minToTick(15), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, minToTick(7.5f), 1), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(7.5f), 1), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.WARDEN.get(), minToTick(15), 0), 1.0F)
                                .build())));

        ANCIENT_ENCHANTED_GOLDEN_APPLE = ITEMS.register("ancient_enchanted_golden_apple",
                () -> new AncientEnchantedGoldenAppleItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(simpleFoodItemProperties(6, 6)
                                .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.ABSORPTION, minToTick(2), 3), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, 600, 5), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.FIRE_RESISTANCE, minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG = ITEMS.register("roast_laowang",
                () -> new RoastLaowangItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(simpleFoodItemProperties(22, 18)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        POLARICE = ITEMS.register("polarice",
                () -> new PolariceItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(simpleFoodItemProperties(10, 4)
                                .effect(() ->new MobEffectInstance(ILLAGUE.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.DIG_SPEED, minToTick(5), 2), 1.0F)
                                .build())));
        METAMORPHIC_SCENT_FRUIT=ITEMS.register("metamorphic_scent_fruit",
                () -> simpleFoodItem(10, 8,false));;

        FORBIDDDEN_SOUP_BUN = ITEMS.register("forbidden_soup_bun",
                () -> new ForbiddenSoupBunItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON)
                        .food(simpleFoodItemProperties(13, 5)
                                .effect(() ->new MobEffectInstance(NYCTOPHOBIA.get(), 600, 0), 0.3F)
                                .effect(() ->new MobEffectInstance(SENSE_LOSS.get(),600, 0), 0.7F)
                                .build())));

        HIDDEN_PANCAKE = ITEMS.register("hidden_pancake",
                () -> new HiddenPancakeItem(basicItem().stacksTo(64).rarity(Rarity.RARE)
                        .food(simpleFoodItemProperties(15, 7)
                                .effect(() ->new MobEffectInstance(IRON_HIDE.get(), minToTick(1), 4), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(2), 1), 1.0F)
                                .build())));

        CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE = ITEMS.register("creamy_berry_fish_paste_dumpling_with_chocolate_sauce",
                () -> new CreamyBerryFishPasteDumplingWithChocolateSauceItem(basicItem().stacksTo(64)
                        .food(simpleFoodItemProperties(20, 10)
                                .effect(() ->new MobEffectInstance(MobEffects.WITHER, minToTick(1), 4), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.CONFUSION, minToTick(2), 9), 1.0F)
                                .effect(() ->new MobEffectInstance(SENSE_LOSS.get(), minToTick(1), 0), 1.0F)
                                .build())));

        OBSIDIAN_THICK_SOUP = ITEMS.register("obsidian_thick_soup",
                () -> new BowlFoodItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(simpleFoodItemProperties(6, 3)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(FIERY_AURA_SUPPLIER.get(), 1320, 0), 1.0F)
                                .effect(() ->new MobEffectInstance(FLAME_HANDS.get(), 1320, 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), 120, 0), 1.0F)
                                .build())));

        SHAWARMA = ITEMS.register("shawarma",
                () -> new Item(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(16, 12.5f)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(15), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.DAMAGE_BOOST, minToTick(2), 0), 1.0F)
                                .build())));

        RAKI = ITEMS.register("raki",
                () -> new GlassBottleFoodItem(basicItem().stacksTo(64)
                        .food(simpleFoodItemProperties(2, 1)
                                .effect(() ->new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.TINGLING.get(), 600, 0), 1.0F)
                                .build())));

        MENEMEN_WITH_BREAD = ITEMS.register("menemen_with_bread",
                () -> new Item(basicItem().stacksTo(64).rarity(Rarity.COMMON).craftRemainder(Items.BREAD)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(PHOTOSYNTHESIS_SUPPLIER.get(), 600, 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.WIGHT_DENIAL.get(), minToTick(30), 0), 1.0F)
                                .build())));

        BAKLAVA = ITEMS.register("baklava",
                () -> new BaklavaItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(simpleFoodItemProperties(6, 3)
                                .effect(() ->new MobEffectInstance(MobEffects.REGENERATION, sToTick(10), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(45), 0), 1.0F)
                                .build())));

        BISCAT = ITEMS.register("biscat",
                () -> new BiscatItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(6, 2)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(MobEffects.LUCK, minToTick(1), 0), 1.0F)
                                .build())));

        RUBY_SYRUP = ITEMS.register("ruby_syrup",
                () -> new GlassBottleFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(5, 4)
                                .effect(() ->new MobEffectInstance(ModEffects.SPELL_MASTERY.get(), minToTick(1), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.SPELL_DURATION.get(), minToTick(1), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(1), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_HEAD = ITEMS.register("roast_laowang_head",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(22, 16)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_FEET = ITEMS.register("roast_laowang_feet",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(12, 9)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_LEG = ITEMS.register("roast_laowang_leg",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(12, 9)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        ONION_PORK_CHOP_RICE = ITEMS.register("onion_pork_chop_rice",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(12, 8)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .build())));

        ECTOPLASMIC_MELON_SALAD = ITEMS.register("ectoplasmic_melon_salad",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(6, 5)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(CHILL_HIDE_EFFECT_SUPPLIER.get(), minToTick(1), 2), 1.0F)
                                .build())));

        ROAST_SPIDER_EGG = ITEMS.register("roast_spider_egg",
                () -> new Item(basicItem().stacksTo(16).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(CLIMBING_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(VENOMOUS_HANDS.get(), minToTick(5), 0), 1.0F)
                                .build())));

        TEN_THOUSAND_POISON_FEAST = ITEMS.register("ten_thousand_poison_feast",
                () -> new TenThousandPoisonFeast(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(simpleFoodItemProperties(10, 6)
                                .build())));

        UNHOLY_SAUCE = ITEMS.register("unholy_sauce",
                () -> new GlassBottleFoodItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(simpleFoodItemProperties(5, 4)
                                .effect(() ->new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.ZOMBIFIED_PIGLIN_BRUTE_SERVANT_SUPPORT.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(5), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ModEffects.INFERNO.get(), minToTick(5), 0), 1.0F)
                                .build())));

        COLDLEMONLEAF = ITEMS.register("coldlemonleaf",
                () -> new Item(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(3, 2)
                                .effect(() ->new MobEffectInstance(ModEffects.TINGLING.get(), sToTick(10), 1), 1.0F)
                                .effect(() ->new MobEffectInstance(FROSTY_AURA_SUPPLIER.get(), minToTick(1.5F), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(INSIGHT.get(), minToTick(3), 0), 1.0F).build())));

        THERMAL_PULSE_PIE = ITEMS.register("thermal_pulse_pie",
                () -> new ThermalPulsePieItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() ->new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), minToTick(3), 0), 1.0F)
                                .effect(() ->new MobEffectInstance(ELECTRIFIED.get(), minToTick(3), 0), 1.0F)
                                .build())));

        HAO_ZI = ITEMS.register("hao_zi",
                () -> new HaoZiItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(3, 1)
                               .build())));

        ROAST_HAO_ZI = ITEMS.register("roast_hao_zi",
                () -> new RoastHaoZiItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(5, 3)
                                .build())));

        FLATTENED_HAO_ZI = ITEMS.register("flattened_hao_zi",
                () -> new FlattenedHaoZiItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(2, 2)
                                .build())));

        UNHOLY_COMMUNION = ITEMS.register("unholy_communion",
                () -> new UnholyCommunionItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(simpleFoodItemProperties(14, 10)
                                .effect(() -> new MobEffectInstance(NOURISHMENT_EFFECT_SUPPLIER.get(), sToTick(100), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(ModEffects.THE_PALE_MESSRNGER.get(), sToTick(50), 0), 1.0F)
                                .build())));

        // ==================== 种子物品 ====================

        ECTOPLASMIC_MELON_SEEDS = ITEMS.register("ectoplasmic_melon_seeds",
                () -> new ItemNameBlockItem(ModBlocks.ECTOPLASMIC_MELON_STEM.get(),
                        new Item.Properties()
                ));
        METAMORPHIC_SCENT_GRASS_SEEDS = ITEMS.register("metamorphic_scent_grass_seeds",
                () -> new ItemNameBlockItem(ModBlocks.METAMORPHIC_SCENT_GRASS.get(),
                        new Item.Properties()
                ));
        // ==================== 杂项物品 ====================
        GHOST_FARMER_SPAWN_EGG = ITEMS.register("ghost_farmer_spawn_egg",
                () -> new ForgeSpawnEggItem(ModEntities.GHOST_FARMER, 0xFFFFFF,0xFFFFFF, new Item.Properties()));

//        MENU = registerWithTab("menu", () -> new MenuItem(new Item.Properties()));

        DOLL_ITEM = registerWithTab("doll_item", DollEntityItem::new);

        // ==================== 聚晶（法杖 Focus，复用 Goety MagicFocus） ====================
        GRASS_CUTTING_FOCUS = ITEMS.register("grass_cutting_focus",
                () -> new MagicFocus(new GrassCuttingSpell()));
        HOE_FOCUS = ITEMS.register("hoe_focus",
                () -> new MagicFocus(new HoeHarvestSpell()));
        MARBLE_FOCUS = ITEMS.register("marble_focus",
                () -> new MagicFocus(new MarbleWaterSpell()));
        LOVE_AND_FERTILITY_FOCUS = ITEMS.register("love_and_fertility_focus",
                () -> new MagicFocus(new LoveAndFertilitySpell()));
        RICH_SOIL_FOCUS = ITEMS.register("rich_soil_focus",
                () -> new MagicFocus(new RichSoilSpell()));
        LAOWANG_FOCUS = ITEMS.register("laowang_focus",
                () -> new MagicFocus(new LaowangSpell()));
        TREE_GROWTH_FOCUS = ITEMS.register("tree_growth_focus",
                () -> new MagicFocus(new TreeGrowthSpell()));
        CROP_GROWTH_FOCUS = ITEMS.register("crop_growth_focus",
                () -> new MagicFocus(new CropGrowthSpell()));
    }





    // ==================== 辅助方法 ====================
    public static RegistryObject<Item> registerWithTab(String name, Supplier<Item> supplier) {
        return ITEMS.register(name, supplier);
    }

    private static Supplier<MobEffect> farmersDelightBuff(String effectId) {
        return () -> ForgeRegistries.MOB_EFFECTS.getValue(
                new ResourceLocation("farmersdelight", effectId));
    }

    private static Supplier<MobEffect> goetyBuff(String effectId) {
        return () -> ForgeRegistries.MOB_EFFECTS.getValue(
                new ResourceLocation("goety", effectId));
    }

    private static FoodProperties.Builder simpleFoodItemProperties(int nutrition, float saturationMod) {
        return new FoodProperties
                .Builder()
                .alwaysEat()
                .nutrition(nutrition)
                .saturationMod(saturationMod / nutrition);
    }

    // 修改辅助方法，添加unstackable参数控制是否不可堆叠
    private static Item simpleFoodItem(int nutrition, float saturationMod, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        return new Item(properties.food(
                simpleFoodItemProperties(nutrition, saturationMod).build()));
    }

    private static Item simpleFastFoodItem(int nutrition, float saturationMod, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        return new Item(properties.food(
                simpleFoodItemProperties(nutrition, saturationMod).fast().build()));
    }

    private static Item simpleFoodItem(FoodProperties.Builder builder, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        return new Item(properties.food(builder.build()));
    }

    private static Item simpleFoodItem(int nutrition, float saturationMod,
                                       Supplier<MobEffect> effectSupplier,
                                       int duration, int amplifier, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        FoodProperties.Builder builder = simpleFoodItemProperties(nutrition, saturationMod)
                .effect(() -> new MobEffectInstance(effectSupplier.get(), duration, amplifier), 1.0F);
        return new Item(properties.food(builder.build()));
    }

    private static Item simpleFoodItem(int nutrition, float saturationMod,
                                       MobEffect mobEffect, int duration, int amplifier, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        FoodProperties.Builder builder = simpleFoodItemProperties(nutrition, saturationMod)
                .effect(() -> new MobEffectInstance(mobEffect, duration, amplifier), 1.0F);
        return new Item(properties.food(builder.build()));
    }

    /*
    @Mod.EventBusSubscriber(modid = GoetyDelight.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public class ClientSetup {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemProperties.register(
                        RegistryItem.EQUIPMENT_ITEM.get(),
                        ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID,"quality"),
                        (stack, world, entity, seed) -> {
                            if(stack.hasTag()){
                                CompoundTag nbt = stack.getTag();
                                if (nbt ==  null) return 1.0F;
                                if (nbt.contains("quality")){
                                    int quality = nbt.getInt("quality");
                                    switch ( quality){
                                        case 0: return 0.3F;
                                        case 1: return 0.1F;
                                        case 2: return 0.2F;
                                        case 3: return 0.3F;
                                        case 4: return 0.4F;
                                        case 5: return 0.5F;
                                        case 6: return 0.6F;
                                        case 7: return 0.7F;
                                        case 8: return 0.8F;
                                        case 9: return 0.9F;

                                        default: return 1.0F;
                                    }
                                }
                            }
                            return 1.0F;
                        }
                );
            });
        }
    }
    */
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
