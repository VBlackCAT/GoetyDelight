package net.v_black_cat.goetydelight.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.ModBlocks;
import net.v_black_cat.goetydelight.compat.goetyrevelation.GoetyRevelationCompat;
import net.v_black_cat.goetydelight.compat.goetyrevelation.RevelationCompatRegistry;

import java.util.HashSet;
import java.util.Set;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GoetyDelight.MODID);

    // 阻止列表 - 包含不应该出现在创造模式标签页的物品
    private static final Set<RegistryObject<?>> BLACKLIST = new HashSet<>();

    static {
         BLACKLIST.add(ModItems.MARBLE_OP_SWORD);
         BLACKLIST.add(ModItems.GOETYDELIGHT_ICON);
         BLACKLIST.add(ModItems.PROMOTION_HARD_CANDY);
         BLACKLIST.add(ModItems.NOT_ANYTHING);
         BLACKLIST.add(ModItems.ROAST_LAOWANG);
         BLACKLIST.add(ModItems.METAMORPHIC_SCENT_FRUIT);
         BLACKLIST.add(ModItems.DOLL_ITEM);
         // 糖罐是方块物品：从物品区移除，由下面的方块循环统一加入方块区
         BLACKLIST.add(ModItems.CAN_OF_CANDY);

         // 猪咪蛋糕相关（隐藏内容）：不注册创造栏
         if (ModBlocks.ZHUMI_CAKE != null) {
              BLACKLIST.add(ModBlocks.ZHUMI_CAKE);
         }
         if (ModItems.ZHUMI_CAKE_SLICE != null) {
              BLACKLIST.add(ModItems.ZHUMI_CAKE_SLICE);
         }
         if (ModItems.STRAWBERRY != null) {
              BLACKLIST.add(ModItems.STRAWBERRY);
         }

         BLACKLIST.add(ModBlocks.NETHER_MARBLE);
         BLACKLIST.add(ModBlocks.POINTED_DRIPMARBLE);
         BLACKLIST.add(ModBlocks.DRIPMARBLE_BLOCK);
         BLACKLIST.add(ModBlocks.MARBLE_STAIRS);
         BLACKLIST.add(ModBlocks.MARBLE_SLAB);
         BLACKLIST.add(ModBlocks.MARBLE_BUTTON);
         BLACKLIST.add(ModBlocks.MARBLE);
         BLACKLIST.add(ModBlocks.MARBLE_PRESSURE_PLATE);
         BLACKLIST.add(ModBlocks.MARBLE_FENCE);
         BLACKLIST.add(ModBlocks.MARBLE_WALL);
         BLACKLIST.add(ModBlocks.MARBLE_FENCE_GATE);
         BLACKLIST.add(ModBlocks.MARBLE_DOOR);
         BLACKLIST.add(ModBlocks.SILT_MARBLE_HEAVY);
         BLACKLIST.add(ModBlocks.BLUE_MARBLE);
         BLACKLIST.add(ModBlocks.JUNGLE_MARBLE);
         BLACKLIST.add(ModBlocks.MARBLE_TRAPDOOR);
         BLACKLIST.add(ModBlocks.RENDER_BLOCK);
         BLACKLIST.add(ModBlocks.BLACK_IRON_POT);
         // 大卫·马丁内斯（放置形态）的物品已在物品循环里添加，避免重复条目
         BLACKLIST.add(ModBlocks.DAVID_MARTINES);
    }

    public static final RegistryObject<CreativeModeTab> GOETYDELIGHT_TAB = CREATIVE_MODE_TABS.register("goetydelight_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.NIGHT_STOVE.get()))
                    .title(Component.translatable("creativetab.goetydelight_tab"))
                    .displayItems((parameters, output) -> {
                        // 添加所有物品，但排除阻止列表中的物品
                        ModItems.ITEMS.getEntries().forEach(item -> {
                            if (item.isPresent() && !BLACKLIST.contains(item)) {
                                Item itemInstance = item.get();
                                if (itemInstance != null && itemInstance != Items.AIR) {
                                    output.accept(itemInstance);
                                }
                            }
                        });

                        if (GoetyRevelationCompat.IS_LOADED) {
                            // apocalyptium_pot 暂无模型/材质，隐藏它的 BlockItem
                            Set<RegistryObject<?>> compatBlacklist = Set.of(
                                    RevelationCompatRegistry.SPECTRE_KNIFE,
                                    RevelationCompatRegistry.VENOMOUS_SPIDER_KNIFE
                            );
                            RevelationCompatRegistry.ITEMS.getEntries().forEach(item -> {
                                if (item.isPresent() && !compatBlacklist.contains(item)) {
                                    Item itemInstance = item.get();
                                    if (itemInstance != null && itemInstance != Items.AIR) {
                                        output.accept(itemInstance);
                                    }
                                }
                            });
                        }

                        ModBlocks.BLOCKS.getEntries().forEach(block -> {
                            if (block.isPresent() && !BLACKLIST.contains(block)) {
                                Block blockInstance = block.get();
                                Item blockItem = blockInstance.asItem();
                                if (blockItem != null && blockItem != Items.AIR) {
                                    output.accept(blockItem);
                                }
                            }
                        });
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    // 辅助方法：添加物品到阻止列表
    public static void addToBlacklist(RegistryObject<?> item) {
        BLACKLIST.add(item);
    }

    // 辅助方法：从阻止列表移除物品
    public static void removeFromBlacklist(RegistryObject<?> item) {
        BLACKLIST.remove(item);
    }
}