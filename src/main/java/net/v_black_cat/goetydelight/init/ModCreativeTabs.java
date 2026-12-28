package net.v_black_cat.goetydelight.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.item.CustomDollItem;
import net.v_black_cat.goetydelight.init.ModBlocks;

import java.util.Set;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GoetyDelight.MODID);

    /**
     * 这些物品只应存在于注册表/游戏逻辑中，不应被其他模组扫描注册表后展示。
     * 除了本地创造栏跳过它们之外，JEI/EMI 和所有创造栏也会统一过滤。
     */
    private static final Set<String> HIDDEN_REGISTRY_ITEMS = Set.of(
            "goetydelight:marble_op_sword",
            "goetydelight:goetydelight_icon",
            "goetydelight:promotion_hard_candy",
            "goetydelight:not_anything",
            "goetydelight:roast_laowang",
            "goetydelight:metamorphic_scent_fruit",
            "goetydelight:doll_item",
            "goetydelight:nether_marble",
            "goetydelight:pointed_dripmarble",
            "goetydelight:dripmarble_block",
            "goetydelight:marble_stairs",
            "goetydelight:marble_slab",
            "goetydelight:marble_button",
            "goetydelight:marble",
            "goetydelight:marble_pressure_plate",
            "goetydelight:marble_fence",
            "goetydelight:marble_wall",
            "goetydelight:marble_fence_gate",
            "goetydelight:marble_door",
            "goetydelight:silt_marble_heavy",
            "goetydelight:blue_marble",
            "goetydelight:jungle_marble",
            "goetydelight:marble_trapdoor",
            "goetydelight:render_block",
            "goetydelight:david_martines",
            "goetydelight:apocalyptium_knife",
            "goetydelight:venomous_spider_knife",
            "goetydelight:spectre_knife",
            "goetydelight:apocalyptium_ingot_brush",
            "goetydelight:spider_egg_bubble_tea_2",
            "goetydelight:ascension_mooncake",
            "goetydelight:apocalyptium_pot"
    );

    public static boolean isHiddenFromRegistry(Item item) {
        if (item == null || item == Items.AIR) {
            return false;
        }
        return HIDDEN_REGISTRY_ITEMS.contains(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB =
            CREATIVE_MODE_TABS.register("goetydelight_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.goetydelight_tab"))
                    // 排到原版最后一个标签页（刷怪蛋）之后。
                    // 创造栏每页固定 10 个标签，而原版恰好有 10 个非默认标签
                    // （building_blocks ... spawn_eggs），所以第一页被原版占满；
                    // 排在 spawn_eggs 之后就一定落到第二页，不会挤占原版排布。
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                    .icon(() -> new ItemStack(ModBlocks.NIGHT_STOVE.get()))
                    .displayItems((parameters, output) -> {
                        // ==================== 物品 ====================
                        // 武器
                        output.accept(ModItems.CURSED_INGOT_KNIFE.get());
                        output.accept(ModItems.DARK_KNIFE.get());
//                        output.accept(ModItems.APOCALYPTIUM_KNIFE.get());
//                        output.accept(ModItems.VENOMOUS_SPIDER_KNIFE.get());
//                        output.accept(ModItems.SPECTRE_KNIFE.get());
//                        output.accept(ModItems.MARBLE_OP_SWORD.get());
                        output.accept(ModItems.FALSE_PROVERBS.get());
                        output.accept(ModItems.CURSED_METAL_BRUSH.get());
                        output.accept(ModItems.DARK_BRUSH.get());
//                        output.accept(ModItems.APOCALYPTIUM_INGOT_BRUSH.get());

                        // 图标
                      //  output.accept(ModItems.GOETYDELIGHT_ICON.get());

                        // 饮品
                        output.accept(ModItems.TAINTED_DRINK.get());
                        output.accept(ModItems.PURE_DRINK.get());
                        output.accept(ModItems.SPIDER_EGG_BUBBLE_TEA.get());
                        output.accept(ModItems.BOILING_BLOOD_BREW.get());
                        output.accept(ModItems.SKULL_SHOT.get());
                        output.accept(ModItems.GRAPE_SLUSH.get());
                        output.accept(ModItems.LIQUID_VOID_TEA_DRINK.get());
                        output.accept(ModItems.OMINOUS_RAMUNE.get());
                        output.accept(ModItems.RAKI.get());
                        output.accept(ModItems.RUBY_SYRUP.get());

                        // 普通食物
//                        output.accept(ModItems.PROMOTION_HARD_CANDY.get());
                        output.accept(ModItems.PARASITIZED_WARDEN.get());
                        output.accept(ModItems.RUBY_HARD_CANDY.get());
                        output.accept(ModItems.GREEN_CANDY.get());
                        output.accept(ModItems.GREEN_SUGAR.get());
                        output.accept(ModItems.SHADOW_CRYSTAL_CANDY.get());
                        output.accept(ModItems.GREEN_TEA.get());
                         output.accept(ModItems.GHOST_CAKE_SLICE.get());
//                         output.accept(ModItems.DAVID_MARTINES.get());
                         output.accept(ModBlocks.GHOST_CAKE.get());
                         output.accept(ModItems.STRAWBERRY_CAKE_SLICE.get());
                         output.accept(ModBlocks.STRAWBERRY_CAKE.get());
                          output.accept(ModItems.TRIPLE_ICE_CREAM.get());
                        output.accept(ModItems.ECTOPLASM_JELLY.get());
                        output.accept(ModItems.WHITE_SHARK_SUGAR_PACK.get());
                        output.accept(ModItems.SUNSHINE_SUGAR_BUN.get());
                        output.accept(ModItems.COLD_LEAF_CANDY.get());
                        output.accept(ModItems.CANDY_FISH.get());
                        output.accept(ModItems.FROG_LEG_SANDWICH.get());
                        output.accept(ModItems.CREAMY_BERRY_FISH_PASTE_DUMPLING_WITH_CHOCOLATE_SAUCE.get());
//                        output.accept(ModItems.SPIDER_EGG_BUBBLE_TEA_2.get());
                        output.accept(ModItems.CRYING_SHARK_SUGAR_PACK.get());
                        output.accept(ModItems.SIBLING_SUNDAE.get());
                        output.accept(ModItems.BEAR_PAW.get());
                        output.accept(ModItems.BRAISED_BEAR_PAW.get());
                        output.accept(ModItems.SHARK_FIN.get());
                        output.accept(ModItems.COOKED_SHARK_FIN.get());
                        output.accept(ModItems.BREAM.get());
                        output.accept(ModItems.COOKED_BREAM.get());
                        output.accept(ModItems.TAIYAKI.get());
                        output.accept(ModItems.ECTOPLASMIC_MELON.get());
                        output.accept(ModItems.BLUE_ECTOPLASMIC_SUNDAE.get());
                        output.accept(ModItems.POACHED_SPIDER_EGG.get());
                        output.accept(ModItems.GRILL_FROG_LEG.get());
                        output.accept(ModItems.SOUL_CONVERGENCE_ROOM.get());
                        output.accept(ModItems.SOUL_CONVERGENCE_ROOM_2.get());
                        output.accept(ModItems.QUICK_GROWING_SEED_POPCORN.get());
                        output.accept(ModItems.NETHER_STYLE_FRIED_EGG_SANDWICH.get());
                        output.accept(ModItems.EXOTIC_BREAKFAST.get());
//                        output.accept(ModItems.ASCENSION_MOONCAKE.get());
                        output.accept(ModItems.VILLAGERS_FEAST.get());
                        output.accept(ModItems.NETHER_WART_OMELETTE.get());
                        output.accept(ModItems.WARPED_WART_OMELETTE.get());
                        output.accept(ModItems.FULL_SPIDER_FEAST.get());
//                        output.accept(ModItems.METAMORPHIC_SCENT_FRUIT.get());
                        output.accept(ModItems.METAMORPHIC_SCENT_GRASS.get());
                        output.accept(ModItems.SHAWARMA.get());
                        output.accept(ModItems.MENEMEN_WITH_BREAD.get());
                        output.accept(ModItems.BAKLAVA.get());
                        output.accept(ModItems.BISCAT.get());
                        output.accept(ModItems.CAKE.get());
                        output.accept(ModItems.JUNGLE_SALAD.get());

                        // 特殊食物（有特殊效果的）
                        output.accept(ModItems.REJECTED_DARK_MEAT_SOUP.get());
                        output.accept(ModItems.TOXIC_MEAL.get());
                        output.accept(ModItems.SAUCE_GRILLED_CANDY_FISH.get());
                        output.accept(ModItems.FRENZIED_FUNGUS_POP_ROCKS.get());
                        output.accept(ModItems.BONE_LORD_ASH_RICE.get());
                        output.accept(ModItems.CRISP_BISCUIT.get());
                        output.accept(ModItems.ROTTEN_CORPSE_MAGGOT_FEAST.get());
                        output.accept(ModItems.CORPSE_MAGGOT.get());
                        output.accept(ModItems.LICHS_CHAOS_STEW.get());
                        output.accept(ModItems.SNAP_UNHOLY_TRIPE.get());
                        output.accept(ModItems.HAO_ZI.get());
                        output.accept(ModItems.ROAST_HAO_ZI.get());
                        output.accept(ModItems.FLATTENED_HAO_ZI.get());
                        output.accept(ModItems.UNHOLY_COMMUNION.get());
                        output.accept(ModItems.UNHOLY_SAUCE.get());
                        output.accept(ModItems.THE_BOX_OF_THE_DEAD.get());
                        output.accept(ModItems.STUFFED_TALL_SKULL_RICE.get());
                        output.accept(ModItems.NIGHT_HEART_PEA_SOUP.get());
                        output.accept(ModItems.BOAT_STUFFED_ROASTED_WARDEN_HEAD.get());
                        output.accept(ModItems.BOAT_STUFFED_ROASTED_WARDEN_HAND.get());
                        output.accept(ModItems.BOAT_STUFFED_ROASTED_WARDEN_BODY.get());
                        output.accept(ModItems.BOAT_STUFFED_ROASTED_WARDEN_LEG.get());
                        output.accept(ModItems.BOAT_STUFFED_ROASTED_WARDEN_SOUP.get());
                        output.accept(ModItems.FORBIDDDEN_SOUP_BUN.get());
                        output.accept(ModItems.CUP.get());
                        output.accept(ModItems.OMINOUS_ICE_CREAM.get());
                        output.accept(ModItems.MAGIC_QUARTZ_COOKIE.get());
                        output.accept(ModItems.ROASTED_CORPSE_MAGGOTS.get());
//                        output.accept(ModItems.ROAST_LAOWANG.get());
                        output.accept(ModItems.ANCIENT_ENCHANTED_GOLDEN_APPLE.get());
                        output.accept(ModItems.HIDDEN_PANCAKE.get());
                        output.accept(ModItems.POLARICE.get());
                        output.accept(ModItems.TEN_THOUSAND_POISON_FEAST.get());

                        // 盛宴食物（烤肉相关）
                        output.accept(ModItems.RING_PACKED_VOID_GEL_JELLY.get());
                        output.accept(ModItems.ROAST_SPIDER_EGG.get());
                        output.accept(ModItems.ROAST_LAOWANG_EAR.get());
                        output.accept(ModItems.ROAST_LAOWANG_FEET.get());
                        output.accept(ModItems.ROAST_LAOWANG_HEAD.get());
                        output.accept(ModItems.ROAST_LAOWANG_LEG.get());
                        output.accept(ModItems.ONION_PORK_CHOP_RICE.get());
                        output.accept(ModItems.ECTOPLASMIC_MELON_SALAD.get());
                        //刷怪蛋
                        output.accept(ModItems.GHOST_FARMER_SPAWN_EGG.get());
                        output.accept(ModItems.PIG_SERVANT_SPAWN_EGG.get());
                        //杂项物品
                        output.accept(ModItems.BOAT_PLATE.get());
                        //卷轴
                        output.accept(ModItems.VIZIERS_COOKBOOK.get());
                        // 种子
                        output.accept(ModItems.ECTOPLASMIC_MELON_SEEDS.get());
                        output.accept(ModItems.METAMORPHIC_SCENT_GRASS_SEEDS.get());

                        // 聚晶（法杖 Focus）
                        output.accept(ModItems.GRASS_CUTTING_FOCUS.get());
                        output.accept(ModItems.HOE_FOCUS.get());
                        output.accept(ModItems.MARBLE_FOCUS.get());
                        output.accept(ModItems.LOVE_AND_FERTILITY_FOCUS.get());
                        output.accept(ModItems.RICH_SOIL_FOCUS.get());
                        output.accept(ModItems.LAOWANG_FOCUS.get());
                        output.accept(ModItems.LAOWANG_FOCUS_SERVANT.get());
                        output.accept(ModItems.TREE_GROWTH_FOCUS.get());
                        output.accept(ModItems.CROP_GROWTH_FOCUS.get());

                        // 人偶
                        CustomDollItem.addCreativeTab(output);

                        // ==================== 方块 ====================
                        // 建筑方块 - 大理石系列
                     /*   output.accept(ModBlocks.MARBLE.get());
                        output.accept(ModBlocks.SILT_MARBLE_HEAVY.get());
                        output.accept(ModBlocks.BLUE_MARBLE.get());
                        output.accept(ModBlocks.JUNGLE_MARBLE.get());
                        output.accept(ModBlocks.NETHER_MARBLE.get());
                        output.accept(ModBlocks.DRIPMARBLE_BLOCK.get());
                        output.accept(ModBlocks.POINTED_DRIPMARBLE.get());
                        output.accept(ModBlocks.MARBLE_STAIRS.get());
                        output.accept(ModBlocks.MARBLE_SLAB.get());
                        output.accept(ModBlocks.MARBLE_BUTTON.get());
                        output.accept(ModBlocks.MARBLE_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.MARBLE_FENCE.get());
                        output.accept(ModBlocks.MARBLE_FENCE_GATE.get());
                        output.accept(ModBlocks.MARBLE_WALL.get());
                        output.accept(ModBlocks.MARBLE_DOOR.get());
                        output.accept(ModBlocks.MARBLE_TRAPDOOR.get());    */

                        // 功能方块 - 炉灶与设备
                        output.accept(ModBlocks.NIGHT_STOVE.get());
                        output.accept(ModBlocks.SHADE_STOVE.get());
                        output.accept(ModBlocks.CURSED_INGOT_POT.get());
                        output.accept(ModBlocks.CAN_OF_CANDY.get());
                     //   output.accept(ModBlocks.APOCALYPTIUM_POT.get());

                        // 作物
                        output.accept(ModBlocks.ECTOPLASMIC_MELON_BLOCK.get());

                        // 食物方块 - Feast 类
                        output.accept(ModBlocks.ROTTEN_CORPSE_MAGGOT_FEAST_BLOCK.get());
                        output.accept(ModBlocks.VOID_GEL_JELLY_BLOCK.get());
                        output.accept(ModBlocks.STUFFED_TALL_SKULL_RICE_BLOCK.get());
                        output.accept(ModBlocks.LICHS_CHAOS_STEW_BLOCK.get());
                        output.accept(ModBlocks.NIGHT_HEART_PEA_SOUP_BLOCK.get());
                        output.accept(ModBlocks.BONE_LORD_ASH_RICE_BLOCK.get());
                        output.accept(ModBlocks.MENEMEN_BLOCK.get());
                        output.accept(ModBlocks.BOAT_STUFFED_ROASTED_WARDEN_BlOCK.get());
                        output.accept(ModBlocks.SNAP_UNHOLY_TRIPE_BLOCK.get());
                        output.accept(ModBlocks.ROAST_LAOWANG_BLOCK.get());
                        output.accept(ModBlocks.ROYAL_CAKE_BLOCK.get());
                    })
                    .withSearchBar()
                    .build());

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
