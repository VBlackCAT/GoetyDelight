package net.v_black_cat.goetydelight.init;

import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.Polarice3.Goety.common.items.ServantSpawnEggItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.item.*;
import net.v_black_cat.goetydelight.item.CustomDrinkItem;
import net.v_black_cat.goetydelight.item.food.*;
import net.v_black_cat.goetydelight.item.food.MetamorphicScentGrassItem;
import net.v_black_cat.goetydelight.spell.CropGrowthSpell;
import net.v_black_cat.goetydelight.spell.GrassCuttingSpell;
import net.v_black_cat.goetydelight.spell.HoeHarvestSpell;
import net.v_black_cat.goetydelight.spell.LaowangSpell;
import net.v_black_cat.goetydelight.spell.OldLaowangSpell;
import net.v_black_cat.goetydelight.spell.LoveAndFertilitySpell;
import net.v_black_cat.goetydelight.spell.MarbleWaterSpell;
import net.v_black_cat.goetydelight.spell.RichSoilSpell;
import net.v_black_cat.goetydelight.spell.TreeGrowthSpell;

import static vectorwing.farmersdelight.common.registry.ModItems.basicItem;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.DrinkableItem;
import static net.v_black_cat.goetydelight.util.TickConverterUtil.minToTick;
import static net.v_black_cat.goetydelight.util.TickConverterUtil.sToTick;

public class ModItems {
    // 创建专属于物品的 DeferredRegister，使用模组主类的 MODID
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GoetyDelight.MODID);

    // 示例物品：一个普通的物品（无特殊属性）
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem(
            "example_item",
            new Item.Properties()
    );

    //    // ==================== 物品声明区域 ====================
//    // 块物品
    public static final DeferredItem<Item> METAMORPHIC_SCENT_GRASS;
//
//    //刷子
    public static final DeferredItem<Item> CURSED_METAL_BRUSH;
    public static final DeferredItem<Item> DARK_BRUSH;
//    // 刀具物品
    public static final DeferredItem<Item> APOCALYPTIUM_KNIFE;
    public static final DeferredItem<Item> VENOMOUS_SPIDER_KNIFE;
    public static final DeferredItem<Item> SPECTRE_KNIFE;
    public static final DeferredItem<Item> CURSED_INGOT_KNIFE;
    public static final DeferredItem<Item> DARK_KNIFE;
    public static final DeferredItem<Item> APOCALYPTIUM_INGOT_BRUSH;
//
//    // 武器物品
    public static final DeferredItem<Item> MARBLE_OP_SWORD;
    public static final DeferredItem<Item> FALSE_PROVERBS;
    public static final DeferredItem<Item> PARASITIZED_WARDEN;
    public static final DeferredItem<Item> VIZIERS_COOKBOOK;
//    //刷怪蛋
//
    public static final DeferredItem<Item> GHOST_FARMER_SPAWN_EGG;
    public static final DeferredItem<Item> PIG_SERVANT_SPAWN_EGG;
//    // 食物物品
    public static final DeferredItem<Item> GOETYDELIGHT_ICON;
    public static final DeferredItem<Item> TAINTED_DRINK;
    public static final DeferredItem<Item> PURE_DRINK;
    public static final DeferredItem<Item> REJECTED_DARK_MEAT_SOUP;
    public static final DeferredItem<Item> SIBLING_SUNDAE;
    public static final DeferredItem<Item> PROMOTION_HARD_CANDY;
    public static final DeferredItem<Item> CUP;
    public static final DeferredItem<Item> TOXIC_MEAL;
    public static final DeferredItem<Item> POACHED_NETHER_WART_EGG;
    public static final DeferredItem<Item> ECTOPLASM_JELLY;
    public static final DeferredItem<Item> ROASTED_CORPSE_MAGGOTS;
    public static final DeferredItem<Item> WHITE_SHARK_CANDY;
    public static final DeferredItem<Item> WHITE_SHARK_SUGAR_PACK;
    public static final DeferredItem<Item> SUNSHINE_SUGAR_BUN;
    public static final DeferredItem<Item> COLD_LEAF_CANDY;
    public static final DeferredItem<Item> CANDY_FISH;
    public static final DeferredItem<Item> GRAPE_SLUSH;
    public static final DeferredItem<Item> FROG_LEG_SANDWICH;
    public static final DeferredItem<Item> SPIDER_EGG_BUBBLE_TEA;
    public static final DeferredItem<Item> SPIDER_EGG_BUBBLE_TEA_2;
    public static final DeferredItem<Item> SAUCE_GRILLED_CANDY_FISH;
    public static final DeferredItem<Item> CRYING_SHARK_SUGAR_PACK;
    public static final DeferredItem<Item> SEVEN_LEAF_PUDDING;
    public static final DeferredItem<Item> BEAR_PAW;
    public static final DeferredItem<Item> BRAISED_BEAR_PAW;
    public static final DeferredItem<Item> SHARK_FIN;
    public static final DeferredItem<Item> COOKED_SHARK_FIN;
    public static final DeferredItem<Item> BREAM;
    public static final DeferredItem<Item> COOKED_BREAM;
    public static final DeferredItem<Item> TAIYAKI;
    public static final DeferredItem<Item> CAKE;
    public static final DeferredItem<Item> OMINOUS_ICE_CREAM;
    public static final DeferredItem<Item> ECTOPLASMIC_MELON;
    public static final DeferredItem<Item> BLUE_ECTOPLASMIC_SUNDAE;
    public static final DeferredItem<Item> SKULL_SHOT;
    public static final DeferredItem<Item> NIGHT_HEART_PEA_SOUP;
    public static final DeferredItem<Item> POACHED_SPIDER_EGG;
    public static final DeferredItem<Item> GRILL_FROG_LEG;
    public static final DeferredItem<Item> FRENZIED_FUNGUS_POP_ROCKS;
    public static final DeferredItem<Item> SOUL_CONVERGENCE_ROOM;
    public static final DeferredItem<Item> SOUL_CONVERGENCE_ROOM_2;
    public static final DeferredItem<Item> BONE_LORD_ASH_RICE;
    public static final DeferredItem<Item> RUBY_HARD_CANDY;
    public static final DeferredItem<Item> GREEN_CANDY;
    public static final DeferredItem<Item> GREEN_SUGAR;
    public static final DeferredItem<Item> SHADOW_CRYSTAL_CANDY;
    public static final DeferredItem<Item> GREEN_TEA;
    public static final DeferredItem<Item> GHOST_CAKE_SLICE;
    public static final DeferredItem<Item> DAVID_MARTINES;
    public static final DeferredItem<Item> STRAWBERRY_CAKE_SLICE;
    public static final DeferredItem<Item> TRIPLE_ICE_CREAM;
    public static final DeferredItem<Item> CRISP_BISCUIT;
    public static final DeferredItem<Item> ROTTEN_CORPSE_MAGGOT_FEAST;
    public static final DeferredItem<Item> CORPSE_MAGGOT;
    public static final DeferredItem<Item> QUICK_GROWING_SEED_POPCORN;
    public static final DeferredItem<Item> NETHER_STYLE_FRIED_EGG_SANDWICH;
    public static final DeferredItem<Item> EXOTIC_BREAKFAST;
    public static final DeferredItem<Item> JUNGLE_SALAD;
    public static final DeferredItem<Item> BOILING_BLOOD_BREW;
    public static final DeferredItem<Item> ASCENSION_MOONCAKE;
    public static final DeferredItem<Item> VILLAGERS_FEAST;
    public static final DeferredItem<Item> NETHER_WART_OMELETTE;
    public static final DeferredItem<Item> WARPED_WART_OMELETTE;
    public static final DeferredItem<Item> FULL_SPIDER_FEAST;
    public static final DeferredItem<Item> LIQUID_VOID_TEA_DRINK;

    public static final DeferredItem<Item> LICHS_CHAOS_STEW;
    public static final DeferredItem<Item> MAGIC_QUARTZ_COOKIE;
    public static final DeferredItem<Item> SNAP_UNHOLY_TRIPE;
    public static final DeferredItem<Item> HAO_ZI;
    public static final DeferredItem<Item> ROAST_HAO_ZI;
    public static final DeferredItem<Item> FLATTENED_HAO_ZI;
    public static final DeferredItem<Item> UNHOLY_COMMUNION;
    public static final DeferredItem<Item> UNHOLY_SAUCE;
    public static final DeferredItem<Item> SUNDAE_OF_THE_PHILOSOPHERS_POTION;
    public static final DeferredItem<Item> THE_BOX_OF_THE_DEAD;
    public static final DeferredItem<Item> RING_PACKED_VOID_GEL_JELLY;
    public static final DeferredItem<Item> STUFFED_TALL_SKULL_RICE;
    public static final DeferredItem<Item> OMINOUS_RAMUNE;
    public static final DeferredItem<Item> BOAT_STUFFED_ROASTED_WARDEN_HEAD;
    public static final DeferredItem<Item> BOAT_STUFFED_ROASTED_WARDEN_HAND;
    public static final DeferredItem<Item> BOAT_STUFFED_ROASTED_WARDEN_BODY;
    public static final DeferredItem<Item> BOAT_STUFFED_ROASTED_WARDEN_LEG;
    public static final DeferredItem<Item> BOAT_STUFFED_ROASTED_WARDEN_SOUP;
    public static final DeferredItem<Item> ANCIENT_ENCHANTED_GOLDEN_APPLE;
    public static final DeferredItem<Item> NOT_ANYTHING;
    public static final DeferredItem<Item> ROAST_LAOWANG;
    public static final DeferredItem<Item> POLARICE;
    public static final DeferredItem<Item> METAMORPHIC_SCENT_FRUIT;
    public static final DeferredItem<Item> FORBIDDDEN_SOUP_BUN;
    public static final DeferredItem<Item> HIDDEN_PANCAKE;
    public static final DeferredItem<Item> CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE;
    public static final DeferredItem<Item> OBSIDIAN_THICK_SOUP;
    public static final DeferredItem<Item> SHAWARMA;
    public static final DeferredItem<Item> RAKI;
    public static final DeferredItem<Item> MENEMEN_WITH_BREAD;
    public static final DeferredItem<Item> BAKLAVA;
    public static final DeferredItem<Item> CUSTOM_DOLL;
    public static final DeferredItem<Item> BISCAT;
    public static final DeferredItem<Item> RUBY_SYRUP;
    public static final DeferredItem<Item> TEN_THOUSAND_POISON_FEAST;

    public static final DeferredItem<Item> ROAST_SPIDER_EGG;
    public static final DeferredItem<Item> ROAST_LAOWANG_EAR;
    public static final DeferredItem<Item> ROAST_LAOWANG_FEET;
    public static final DeferredItem<Item> ROAST_LAOWANG_HEAD;
    public static final DeferredItem<Item> ROAST_LAOWANG_LEG;
    public static final DeferredItem<Item> ONION_PORK_CHOP_RICE;
    public static final DeferredItem<Item> ECTOPLASMIC_MELON_SALAD;

    // 种子
    public static final DeferredItem<Item> ECTOPLASMIC_MELON_SEEDS;
    public static final DeferredItem<Item> METAMORPHIC_SCENT_GRASS_SEEDS;

//
//    //    public static final DeferredItem<Item> MENU;
    public static final DeferredItem<Item> DOLL_ITEM;
    public static final DeferredItem<Item> BOAT_PLATE;

    // 聚晶（法杖 Focus）
    public static final DeferredItem<Item> GRASS_CUTTING_FOCUS;
    public static final DeferredItem<Item> HOE_FOCUS;
    public static final DeferredItem<Item> MARBLE_FOCUS;
    public static final DeferredItem<Item> LOVE_AND_FERTILITY_FOCUS;
    public static final DeferredItem<Item> RICH_SOIL_FOCUS;
    public static final DeferredItem<Item> LAOWANG_FOCUS;
    public static final DeferredItem<Item> LAOWANG_FOCUS_SERVANT;
    public static final DeferredItem<Item> TREE_GROWTH_FOCUS;
    public static final DeferredItem<Item> CROP_GROWTH_FOCUS;

    //    // ==================== 静态初始化块：物品定义区域 ====================
    static {
        NOT_ANYTHING = ITEMS.register("not_anything",
                () -> new Item(basicItem().stacksTo(1)));

        BOAT_PLATE = ITEMS.register("boat_plate",
                () -> new Item(basicItem().stacksTo(64)));
//
//        CUSTOM_DOLL = ITEMS.register("custom_doll", () -> new
// CustomDollItem(ModBlocks.CUSTOM_DOLL.get()));
//
        METAMORPHIC_SCENT_GRASS = ITEMS.register("metamorphic_scent_grass",
                () -> new MetamorphicScentGrassItem(basicItem().stacksTo(64).food(simpleFoodItemProperties(2,
                        3).build())));
//
//        // 神金刀
        APOCALYPTIUM_KNIFE = ITEMS.register("apocalyptium_knife",
                () -> new KnifeItem(Tiers.NETHERITE, basicItem().durability(1666)
                        .attributes(DiggerItem.createAttributes(Tiers.NETHERITE, 4F, -2.0F))));

        VENOMOUS_SPIDER_KNIFE = ITEMS.register("venomous_spider_knife",
                () -> new KnifeItem(Tiers.IRON, basicItem()
                        .attributes(DiggerItem.createAttributes(Tiers.IRON, 0.5F, -2.0F))));
        SPECTRE_KNIFE = ITEMS.register("spectre_knife",
                () -> new KnifeItem(Tiers.IRON, basicItem()
                        .attributes(DiggerItem.createAttributes(Tiers.IRON, 0.5F, -2.0F))));
        // 诅咒金属刀
        CURSED_INGOT_KNIFE = ITEMS.register("cursed_ingot_knife",
                () -> new CursedIngotKnifeItem(ModTiers.SPECIAL,basicItem().durability(256)));

        DARK_KNIFE = ITEMS.register("dark_knife",
                () -> new DarkKnifeItem(ModTiers.DARK,new Item.Properties().durability(512)));

        FALSE_PROVERBS = ITEMS.register("false_proverbs",
                () -> new FalseProverbsItem(ModTiers.VOID, 0, -2.4F,
                basicItem().rarity(Rarity.EPIC)));
//
//        // 诅咒金属刷子
        CURSED_METAL_BRUSH = ITEMS.register("cursed_metal_brush",
                () -> new DarkBrushItem(basicItem().durability(128), 2));
//
//        // 黑暗金属刷子
        DARK_BRUSH = ITEMS.register("dark_brush",
                () -> new DarkBrushItem(basicItem().durability(256), 3));
//
//        // 神金刷子
        APOCALYPTIUM_INGOT_BRUSH = ITEMS.register("apocalyptium_ingot_brush",
                () -> new DarkBrushItem(basicItem().durability(166), 4));
//
//        // 大理石op剑
        MARBLE_OP_SWORD = ITEMS.register("marble_op_sword",
                () -> new MarbleOpSwordItem(Tiers.WOOD, basicItem().rarity(Rarity.EPIC)));

        PARASITIZED_WARDEN = ITEMS.register("parasitized_warden",
                () -> new Item(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON)));

        VIZIERS_COOKBOOK = ITEMS.register("viziers_cookbook",
                () -> new ViziersCookbookItem());
//
        GOETYDELIGHT_ICON = ITEMS.register("goetydelight_icon",
                () -> simpleFoodItem(666, 666, true));
//
        TAINTED_DRINK = ITEMS.register("tainted_drink",
                () -> new CustomDrinkItem(basicItem()
                        .stacksTo(1)
                        .rarity(Rarity.RARE)
                        .food(
                                ModFoods.TAINTED_DRINK
                        )
                )
        );
//
        PURE_DRINK = ITEMS.register("pure_drink",
                () -> {
                    FoodProperties food = ModFoods.TAINTED_DRINK;
                    return new CustomDrinkItem(basicItem().stacksTo(1).rarity(Rarity.RARE).food(food)) {
                        @Override
                        public boolean isFoil(ItemStack pStack) {
                            return true;
                        }
                    };
                });

        CUP = ITEMS.register("eternal_refusal_of_black_meat_soup",
                () -> new EternalRefusalOfBlackMeatSoupItem(basicItem().stacksTo(1).rarity(Rarity.RARE).food(
                        ModFoods.CUP
                )));
        GHOST_FARMER_SPAWN_EGG = ITEMS.register("ghost_farmer_spawn_egg",
                () -> new SpawnEggItem(ModEntities.GHOST_FARMER.get(), 0xABCDEF, 0x123456, new Item.Properties()));
        PIG_SERVANT_SPAWN_EGG = ITEMS.register("pig_servant_spawn_egg",
                () -> new ServantSpawnEggItem(ModEntities.PIG_SERVANT, 15771042, 14377823, new Item.Properties()));

        REJECTED_DARK_MEAT_SOUP = ITEMS.register("rejected_dark_meat_soup",
                () -> new RejectedDarkMeatSoupItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.REJECTED_DARK_MEAT_SOUP
                )));
//
        PROMOTION_HARD_CANDY = ITEMS.register("promotion_hard_candy",
                () -> new ConsumableItem(basicItem().stacksTo(1).food(ModFoods.PROMOTION_HARD_CANDY)));
//
        TOXIC_MEAL = ITEMS.register("toxic_meal",
                () -> new ToxicMealItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.TOXIC_MEAL
                )));
        POACHED_NETHER_WART_EGG = ITEMS.register("poached_nether_wart_egg",
                () -> new PoachedNetherWartEggItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.POACHED_NETHER_WART_EGG
                )));
        ECTOPLASM_JELLY = ITEMS.register("ectoplasm_jelly",
                () -> new ConsumableItem(basicItem()
                        .stacksTo(1)
                        .rarity(Rarity.RARE)
                        .food(ModFoods.ECTOPLASM_JELLY)
                )
        );
        FROG_LEG_SANDWICH = ITEMS.register("frog_leg_sandwich",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(ModFoods.FROG_LEG_SANDWICH)));
//
        SPIDER_EGG_BUBBLE_TEA_2 = ITEMS.register("spider_egg_bubble_tea_2",
                () -> new ConsumableItem(basicItem().stacksTo(1).food(ModFoods.SPIDER_EGG_BUBBLE_TEA_2)));
//
//        // 特殊效果食物物品初始化
//
        ASCENSION_MOONCAKE = ITEMS.register("ascension_mooncake",
                () -> new ConsumableItem(basicItem().stacksTo(1).rarity(Rarity.EPIC).food(
                        ModFoods.ASCENSION_MOONCAKE
                )));
//
        SPIDER_EGG_BUBBLE_TEA = ITEMS.register("spider_egg_bubble_tea",
                () -> new CustomDrinkItem(basicItem().stacksTo(16).food(
                        ModFoods.SPIDER_EGG_BUBBLE_TEA
                )));

        BOILING_BLOOD_BREW = ITEMS.register("boiling_blood_brew",
                () -> new CustomDrinkItem(basicItem().stacksTo(16).food(
                        ModFoods.BOILING_BLOOD_BREW
                )));
//
        NETHER_STYLE_FRIED_EGG_SANDWICH = ITEMS.register("nether_style_fried_egg_sandwich",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.NETHER_STYLE_FRIED_EGG_SANDWICH
                )));
//
        EXOTIC_BREAKFAST = ITEMS.register("exotic_breakfast",
                () -> new ConsumableItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.EXOTIC_BREAKFAST
                )));
//
        VILLAGERS_FEAST = ITEMS.register("villagers_feast",
                () -> new ConsumableItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.VILLAGERS_FEAST
                )));
//
        JUNGLE_SALAD = ITEMS.register("jungle_salad",
                () -> new BowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.JUNGLE_SALAD
                )));

        QUICK_GROWING_SEED_POPCORN = ITEMS.register("quick_growing_seed_popcorn",
                () -> new ConsumableItem(basicItem().stacksTo(16).food(ModFoods.QUICK_GROWING_SEED_POPCORN)));
//
        SAUCE_GRILLED_CANDY_FISH = ITEMS.register("sauce_grilled_candy_fish",
                () -> new SauceGrilledCandyFishItem(basicItem().stacksTo(8).food(
                        ModFoods.SAUCE_GRILLED_CANDY_FISH
                )));
//
        CANDY_FISH = ITEMS.register("candy_fish",
                () -> new ConsumableItem(basicItem().stacksTo(8).food(
                        ModFoods.CANDY_FISH
                )));
//
        WHITE_SHARK_SUGAR_PACK = ITEMS.register("sugar_pack",
                () -> new ConsumableItem(basicItem().stacksTo(16).food(
                        ModFoods.WHITE_SHARK_SUGAR_PACK
                )));
//
        WHITE_SHARK_CANDY = ITEMS.register("sugar_scepter",
                () -> new SugarScepterItem(basicItem().stacksTo(8).rarity(Rarity.UNCOMMON).food(
                        ModFoods.WHITE_SHARK_CANDY
                )));

        SIBLING_SUNDAE = ITEMS.register("possible_holy_representative",
                () -> new SiblingSundaeItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(8).rarity(Rarity.UNCOMMON).food(
                        ModFoods.SIBLING_SUNDAE
                )));

        ROASTED_CORPSE_MAGGOTS = ITEMS.register("roasted_corpse_maggots",
                () -> new RoastedCorpseMaggotsItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.ROASTED_CORPSE_MAGGOTS
                )));

        CORPSE_MAGGOT = ITEMS.register("corpse_maggot",
                () -> new CorpseMaggotItem(basicItem().stacksTo(64).food(
                        ModFoods.CORPSE_MAGGOT
                )));
//
        CRYING_SHARK_SUGAR_PACK = ITEMS.register("cry_sugar_pack",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.CRYING_SHARK_SUGAR_PACK
                )));
//
        SUNSHINE_SUGAR_BUN = ITEMS.register("sunshine_sugar_bun",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.SUNSHINE_SUGAR_BUN
                )));
        COLD_LEAF_CANDY = ITEMS.register("cold_leaf_candy",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.COLD_LEAF_CANDY
                )));
//
        GRAPE_SLUSH = ITEMS.register("grape_slush",
                () -> new DrinkableItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        ModFoods.GRAPE_SLUSH
                )));
//
        SEVEN_LEAF_PUDDING = ITEMS.register("sweet_berry_pudding",
                () -> new SevenLeafPuddingItem(basicItem().stacksTo(64).craftRemainder(Items.BOWL).food(
                        ModFoods.SEVEN_LEAF_PUDDING
                )));

        BEAR_PAW = ITEMS.register("bear_paw",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.BEAR_PAW
                )));
        BRAISED_BEAR_PAW = ITEMS.register("braised_bear_paw",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.BRAISED_BEAR_PAW
                )));
        SHARK_FIN = ITEMS.register("shark_fin",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.SHARK_FIN
                )));
        COOKED_SHARK_FIN = ITEMS.register("cooked_shark_fin",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.COOKED_SHARK_FIN
                )));
        BREAM = ITEMS.register("bream",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.BREAM
                )));
        COOKED_BREAM = ITEMS.register("cooked_bream",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.COOKED_BREAM
                )));
        TAIYAKI = ITEMS.register("taiyaki",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.TAIYAKI
                )));
        CAKE = ITEMS.register("royal_cake",
                () -> new CakeItem(basicItem().stacksTo(64).rarity(Rarity.RARE).food(
                        ModFoods.CAKE
                )));
        OMINOUS_ICE_CREAM = ITEMS.register("ominous_ice_cream",
                () -> new OminousIceCreamItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        ModFoods.OMINOUS_ICE_CREAM
                )));
        ECTOPLASMIC_MELON = ITEMS.register("ectoplasmic_melon",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.ECTOPLASMIC_MELON
                )));
        BLUE_ECTOPLASMIC_SUNDAE = ITEMS.register("blue_ectoplasmic_sundae",
                () -> new ConsumableItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        ModFoods.BLUE_ECTOPLASMIC_SUNDAE
                )));
//
        SKULL_SHOT = ITEMS.register("skull_shot",
                () -> new NoGlassBottleDrinkItem(basicItem().stacksTo(16).food(
                        ModFoods.SKULL_SHOT
                )));
//
        NIGHT_HEART_PEA_SOUP = ITEMS.register("night_heart_pea_soup",
                () -> new NightHeartPeaSoupItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        ModFoods.NIGHT_HEART_PEA_SOUP
                )));
        POACHED_SPIDER_EGG = ITEMS.register("poached_spider_egg",
                () -> new ConsumableItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        ModFoods.POACHED_SPIDER_EGG
                )));
        GRILL_FROG_LEG = ITEMS.register("grill_frog_leg",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.GRILL_FROG_LEG
                )));
        FRENZIED_FUNGUS_POP_ROCKS = ITEMS.register("frenzied_fungus_pop_rocks",
                () -> new FrenziedFungusPopRocksItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(64).food(
                        ModFoods.FRENZIED_FUNGUS_POP_ROCKS
                )));
        SOUL_CONVERGENCE_ROOM = ITEMS.register("gathering_soul_embryos",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(
                        ModFoods.SOUL_CONVERGENCE_ROOM
                )));
        SOUL_CONVERGENCE_ROOM_2 = ITEMS.register("soul_convergence_room",
                () -> new ConsumableItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        ModFoods.SOUL_CONVERGENCE_ROOM_2
                )));
        BONE_LORD_ASH_RICE = ITEMS.register("bone_lord_ash_rice",
                () -> new BoneLordAshRiceItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        ModFoods.BONE_LORD_ASH_RICE
                )));
        RUBY_HARD_CANDY = ITEMS.register("ruby_hard_candy",
                () -> new RubyHardCandyItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        ModFoods.RUBY_HARD_CANDY
                )));
        GREEN_CANDY = ITEMS.register("green_candy",
                () -> new GreenCandyItem(basicItem().stacksTo(64).food(
                        ModFoods.GREEN_CANDY
                )));
        CRISP_BISCUIT = ITEMS.register("crisp_biscuit",
                () -> new CrispBiscuitItem(basicItem().stacksTo(64).food(
                        ModFoods.CRISP_BISCUIT
                )));
        ROTTEN_CORPSE_MAGGOT_FEAST = ITEMS.register("rotten_corpse_maggot_feast",
                () -> new RottenCorpseMaggotFeastItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).food(
                        ModFoods.ROTTEN_CORPSE_MAGGOT_FEAST
                )));
        NETHER_WART_OMELETTE = ITEMS.register("nether_wart_omelette",
                () -> new NetherWartOmeletteItem(basicItem().stacksTo(64).food(
                        ModFoods.NETHER_WART_OMELETTE
                )));
        WARPED_WART_OMELETTE = ITEMS.register("warped_wart_omelette",
                () -> new WarpedWartOmeletteItem(basicItem().stacksTo(64).food(
                        ModFoods.WARPED_WART_OMELETTE
                )));
        FULL_SPIDER_FEAST = ITEMS.register("full_spider_feast",
                () -> new BowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).food(
                        ModFoods.FULL_SPIDER_FEAST
                )));
        LIQUID_VOID_TEA_DRINK = ITEMS.register("liquid_void_tea_drink",
                () -> new LiquidVoidTeaDrinkItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                        .food(ModFoods.LIQUID_VOID_TEA_DRINK)));

        LICHS_CHAOS_STEW = ITEMS.register("lichs_chaos_stew",
                () -> new LichsChaosStewItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).rarity(Rarity.EPIC).food(
                        ModFoods.LICHS_CHAOS_STEW
                )));
        MAGIC_QUARTZ_COOKIE = ITEMS.register("magic_quartz_cookie",
                () -> new MagicQuartzCookieItem(basicItem().stacksTo(64).food(
                        ModFoods.MAGIC_QUARTZ_COOKIE
                )));
        SNAP_UNHOLY_TRIPE = ITEMS.register("snap_unholy_tripe",
                () -> new SnapUnholyTripeItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).rarity(Rarity.RARE).food(
                        ModFoods.SNAP_UNHOLY_TRIPE
                )));
        HAO_ZI = ITEMS.register("hao_zi",
                () -> new HaoZiItem(basicItem().stacksTo(64).food(
                        ModFoods.HAO_ZI
                )));
        ROAST_HAO_ZI = ITEMS.register("roast_hao_zi",
                () -> new RoastHaoZiItem(basicItem().stacksTo(64).food(
                        ModFoods.ROAST_HAO_ZI
                )));
        FLATTENED_HAO_ZI = ITEMS.register("flattened_hao_zi",
                () -> new FlattenedHaoZiItem(basicItem().stacksTo(64).food(
                        ModFoods.FLATTENED_HAO_ZI
                )));
        UNHOLY_COMMUNION = ITEMS.register("unholy_communion",
                () -> new UnholyCommunionItem(basicItem().craftRemainder(com.Polarice3.Goety.common.items.ModItems.UNHOLY_HAT.get()).stacksTo(16).rarity(Rarity.UNCOMMON).food(
                        ModFoods.UNHOLY_COMMUNION
                )));
        UNHOLY_SAUCE = ITEMS.register("unholy_sauce",
                () -> new ConsumableItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(ModFoods.UNHOLY_SAUCE)));
        SUNDAE_OF_THE_PHILOSOPHERS_POTION = ITEMS.register("sundae_of_the_philosophers_potion",
                () -> new SundaeOfThePhilosophersPotionItem(basicItem().craftRemainder(Items.BOWL).stacksTo(16).rarity(Rarity.EPIC).food(
                        ModFoods.SUNDAE_OF_THE_PHILOSOPHERS_POTION
                )));
        THE_BOX_OF_THE_DEAD = ITEMS.register("the_box_of_the_dead",
                () -> new TheBoxOfTheDeadItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON).food(
                        ModFoods.THE_BOX_OF_THE_DEAD
                )));
//        RING_PACKED_VOID_GEL_JELLY = ITEMS.register("ring_packed_void_gel_jelly",
//                () -> new FoiledBowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64)
//                        .food(ModFoods.RING_PACKED_VOID_GEL_JELLY)));
        STUFFED_TALL_SKULL_RICE = ITEMS.register("stuffed_tall_skull_rice",
                () -> new StuffedTallSkullRiceItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64)
                        .food(ModFoods.STUFFED_TALL_SKULL_RICE)));
//
        OMINOUS_RAMUNE = ITEMS.register("ominous_ramune",
                () -> new GlassBottleFoodItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(ModFoods.OMINOUS_RAMUNE)));
//
        BOAT_STUFFED_ROASTED_WARDEN_HEAD = ITEMS.register("boat_stuffed_roasted_warden_head",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(ModFoods.BOAT_STUFFED_ROASTED_WARDEN_HEAD)));

        BOAT_STUFFED_ROASTED_WARDEN_HAND = ITEMS.register("boat_stuffed_roasted_warden_hand",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(ModFoods.BOAT_STUFFED_ROASTED_WARDEN_HAND)));

        BOAT_STUFFED_ROASTED_WARDEN_BODY = ITEMS.register("boat_stuffed_roasted_warden_body",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(ModFoods.BOAT_STUFFED_ROASTED_WARDEN_BODY)));

        BOAT_STUFFED_ROASTED_WARDEN_LEG = ITEMS.register("boat_stuffed_roasted_warden_leg",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(ModFoods.BOAT_STUFFED_ROASTED_WARDEN_LEG)));

        BOAT_STUFFED_ROASTED_WARDEN_SOUP = ITEMS.register("boat_stuffed_roasted_warden_soup",
                () -> new BoatStuffedRoastedWardenItem(basicItem().stacksTo(1).rarity(Rarity.UNCOMMON).craftRemainder(ModItems.BOAT_PLATE.get())
                        .food(ModFoods.BOAT_STUFFED_ROASTED_WARDEN_SOUP)));
//
        ANCIENT_ENCHANTED_GOLDEN_APPLE = ITEMS.register("ancient_enchanted_golden_apple",
                () -> new AncientEnchantedGoldenAppleItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(ModFoods.ANCIENT_ENCHANTED_GOLDEN_APPLE)));

        ROAST_LAOWANG = ITEMS.register("roast_laowang",
                () -> new RoastLaowangItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(ModFoods.ROAST_LAOWANG)));

        POLARICE = ITEMS.register("polarice",
                () -> new PolariceItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(ModFoods.POLARICE)));
        METAMORPHIC_SCENT_FRUIT = ITEMS.register("metamorphic_scent_fruit",
                () -> new ConsumableItem(basicItem().stacksTo(64).food(ModFoods.METAMORPHIC_SCENT_FRUIT)));
//
        FORBIDDDEN_SOUP_BUN = ITEMS.register("forbidden_soup_bun",
                () -> new ForbiddenSoupBunItem(basicItem().stacksTo(64).rarity(Rarity.UNCOMMON)
                        .food(ModFoods.FORBIDDDEN_SOUP_BUN)));

        HIDDEN_PANCAKE = ITEMS.register("hidden_pancake",
                () -> new HiddenPancakeItem(basicItem().stacksTo(64).rarity(Rarity.RARE)
                        .food(ModFoods.HIDDEN_PANCAKE)));
                        
        TEN_THOUSAND_POISON_FEAST = ITEMS.register("ten_thousand_poison_feast",
                () -> new TenThousandPoisonFeastItem(basicItem().stacksTo(16).rarity(Rarity.UNCOMMON)
                        .food(ModFoods.TEN_THOUSAND_POISON_FEAST)));
                        
        CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE = ITEMS.register("creamy_berry_fish_paste_dumpling_with_chocolate_sauce",
                () -> new ConsumableItem(basicItem().stacksTo(64)
                        .food(ModFoods.CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE)
                ) {
                    @Override
                    public int getUseDuration(ItemStack stack, LivingEntity entity) {
                        return (int) (32 * 4);
                    }
                });

        OBSIDIAN_THICK_SOUP = ITEMS.register("obsidian_thick_soup",
                () -> new BowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64).rarity(Rarity.EPIC)
                        .food(ModFoods.OBSIDIAN_THICK_SOUP)));

        SHAWARMA = ITEMS.register("shawarma",
                () -> new ConsumableItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(ModFoods.SHAWARMA)));
//
        RAKI = ITEMS.register("raki",
                () -> new GlassBottleFoodItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(64)
                        .food(ModFoods.RAKI)));
//
        MENEMEN_WITH_BREAD = ITEMS.register("menemen_with_bread",
                () -> new ConsumableItem(basicItem().stacksTo(64).rarity(Rarity.COMMON).craftRemainder(Items.BREAD)
                        .food(ModFoods.MENEMEN_WITH_BREAD)));
//
        BAKLAVA = ITEMS.register("baklava",
                () -> new BaklavaItem(basicItem().stacksTo(64).rarity(Rarity.EPIC)
                        .food(ModFoods.BAKLAVA)));
//
        BISCAT = ITEMS.register("biscat",
                () -> new BiscatItem(basicItem().stacksTo(64).rarity(Rarity.COMMON)
                        .food(ModFoods.BISCAT)));
//
        RUBY_SYRUP = ITEMS.register("ruby_syrup",
                () -> new GlassBottleFoodItem(basicItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16).rarity(Rarity.COMMON)
                        .food(ModFoods.RUBY_SYRUP)));

        RING_PACKED_VOID_GEL_JELLY = ITEMS.register("ring_packed_void_gel_jelly",
                () -> new FoiledBowlFoodItem(basicItem().craftRemainder(Items.BOWL).stacksTo(64)
                        .food(ModFoods.RING_PACKED_VOID_GEL_JELLY)));

        ROAST_SPIDER_EGG = ITEMS.register("roast_spider_egg",
                () -> new ConsumableItem(basicItem().stacksTo(16).rarity(Rarity.COMMON)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(
                                        com.Polarice3.Goety.common.effects.GoetyEffects.CLIMBING,
                                        minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(
                                        com.Polarice3.Goety.common.effects.GoetyEffects.VENOMOUS_HANDS,
                                        minToTick(5), 0), 1.0F)
                                 .build())));
         GREEN_SUGAR = ITEMS.register("green_sugar", () -> new ConsumableItem(basicItem().stacksTo(64)
                .food(simpleFoodItemProperties(1, 2.0F)
                        .effect(() -> new MobEffectInstance(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT, 200, 0), 1.0F)
                        .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1), 1.0F).build())));
        SHADOW_CRYSTAL_CANDY = ITEMS.register("shadow_crystal_candy", () -> new ShadowCrystalCandyItem(
                basicItem().stacksTo(16).rarity(Rarity.UNCOMMON).food(new FoodProperties.Builder().alwaysEdible()
                        .nutrition(0).saturationModifier(0.0F)
                        .effect(() -> new MobEffectInstance(com.Polarice3.Goety.common.effects.GoetyEffects.CHILL_HIDE, sToTick(120), 1), 1.0F)
                        .effect(() -> new MobEffectInstance(com.Polarice3.Goety.common.effects.GoetyEffects.CURSED, sToTick(1), 0), 1.0F)
                        .effect(() -> new MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, sToTick(5), 3), 1.0F)
                        .build())));
        GREEN_TEA = ITEMS.register("green_tea", () -> new NoGlassBottleDrinkItem(basicItem().stacksTo(64)
                .food(simpleFoodItemProperties(4, 6.0F).build())));
        GHOST_CAKE_SLICE = ITEMS.register("ghost_cake_slice", () -> new GhostCakeSliceItem(basicItem().stacksTo(64)
                .food(simpleFoodItemProperties(2, 4.0F).build())));
        DAVID_MARTINES = ITEMS.register("david_martines", () -> new DavidMartinesItem(ModBlocks.DAVID_MARTINES.get(),
                basicItem().stacksTo(16).food(simpleFoodItemProperties(4, 2.0F).build())));
         STRAWBERRY_CAKE_SLICE = ITEMS.register("strawberry_cake_slice", () -> new StrawberryCakeSliceItem(basicItem().stacksTo(64)
                 .food(simpleFoodItemProperties(2, 1.5F)
                         .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 15 * 20, 1), 1.0F)
                         .build())));
        TRIPLE_ICE_CREAM = ITEMS.register("triple_ice_cream", () -> new net.v_black_cat.goetydelight.item.food.TripleIceCreamItem(
                ModBlocks.TRIPLE_ICE_CREAM.get(), basicItem().stacksTo(1)));

        ROAST_LAOWANG_EAR = ITEMS.register("roast_laowang_ear",
                () -> new ConsumableItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(4, 3)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_FEET = ITEMS.register("roast_laowang_feet",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_HEAD = ITEMS.register("roast_laowang_head",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(20, 13)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .build())));

        ROAST_LAOWANG_LEG = ITEMS.register("roast_laowang_leg",
                () -> new ConsumableItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(10, 6)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .build())));

        ONION_PORK_CHOP_RICE = ITEMS.register("onion_pork_chop_rice",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(12, 8)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .build())));

        ECTOPLASMIC_MELON_SALAD = ITEMS.register("ectoplasmic_melon_salad",
                () -> new BowlFoodItem(basicItem().stacksTo(16).rarity(Rarity.COMMON).craftRemainder(Items.BOWL)
                        .food(simpleFoodItemProperties(6, 5)
                                .effect(() -> new MobEffectInstance(
                                        vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT,
                                        minToTick(5), 0), 1.0F)
                                .effect(() -> new MobEffectInstance(
                                        com.Polarice3.Goety.common.effects.GoetyEffects.CHILL_HIDE,
                                        minToTick(1), 2), 1.0F)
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
        DOLL_ITEM = ITEMS.register("doll_item", DollEntityItem::new);
        CUSTOM_DOLL = ITEMS.register("custom_doll", () -> new CustomDollItem(ModBlocks.CUSTOM_DOLL.get()));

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
                () -> new MagicFocus(new OldLaowangSpell()));
        LAOWANG_FOCUS_SERVANT = ITEMS.register("laowang_focus_servant",
                () -> new MagicFocus(new LaowangSpell()));
        TREE_GROWTH_FOCUS = ITEMS.register("tree_growth_focus",
                () -> new MagicFocus(new TreeGrowthSpell()));
        CROP_GROWTH_FOCUS = ITEMS.register("crop_growth_focus",
                () -> new MagicFocus(new CropGrowthSpell()));
    }

    // ==================== 辅助方法 ====================

    private static Item simpleFoodItem(int nutrition, float saturationMod, boolean unstackable) {
        Item.Properties properties = basicItem();
        if (unstackable) {
            properties = properties.stacksTo(1);
        }
        return new Item(properties.food(
                simpleFoodItemProperties(nutrition, saturationMod).build()));
    }

    /**
     * 生成食物属性构建器，适用于 1.21.1 的饱和度计算规则。 传入的 saturationMod 表示你期望的**总饱和点数**（即食物提供的实际饱和度）， 方法内部会自动计算正确的
     * saturationModifier 值。 实际饱和度 = nutrition × saturationModifier × 2 因此修正值 = saturationMod /
     * (nutrition × 2)
     */
    public static FoodProperties.Builder simpleFoodItemProperties(int nutrition, float saturationMod) {
        return new FoodProperties.Builder()
                .alwaysEdible()
                .nutrition(nutrition)
                .saturationModifier(saturationMod / (nutrition * 2.0f)); // 修复：按 1.21.1 正确计算
    }

    // 注册方法：供主类调用，将 DeferredRegister 绑定到 mod 事件总线
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
