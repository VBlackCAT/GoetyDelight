package net.v_black_cat.goetydelight;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.v_black_cat.goetydelight.advancements.ModAdvancementsTrigger;
import net.v_black_cat.goetydelight.compat.CompatRegistry;
import net.v_black_cat.goetydelight.compat.goetyrevelation.RevelationCompatRegistry;
import net.v_black_cat.goetydelight.compat.goetyrevelation.block.ApollyonCakeRenderer;
import net.v_black_cat.goetydelight.entities.display_entity.DisplayEntity;
import net.v_black_cat.goetydelight.entities.display_entity.DisplayEntityRender;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.block.ModBlockEntities;
import net.v_black_cat.goetydelight.block.ModBlocks;
import net.v_black_cat.goetydelight.block.SoulCageRenderer;
import net.v_black_cat.goetydelight.block.RenderBlockRenderer;
import net.v_black_cat.goetydelight.config.Config;
import net.v_black_cat.goetydelight.config.GoetyDelightConfigScreen;
import net.v_black_cat.goetydelight.effect.ModEffects;
import net.v_black_cat.goetydelight.enchantments.ModEnchantments;
import net.v_black_cat.goetydelight.entities.ghostfarmer.GhostFarmerRenderer;
import net.v_black_cat.goetydelight.entities.ModEntities;
import net.v_black_cat.goetydelight.entities.ModEntityDataSerializers;
import net.v_black_cat.goetydelight.entities.ai.ModActivity;
import net.v_black_cat.goetydelight.entities.ai.ModMemory;
import net.v_black_cat.goetydelight.entities.ai.ModSensor;
import net.v_black_cat.goetydelight.entities.soul_lich.SoulLichRenderer;
import net.v_black_cat.goetydelight.entities.spell.GrassCuttingSlashRenderer;
import net.v_black_cat.goetydelight.entities.spell.MalevolentShrineEntityRenderer;
import net.v_black_cat.goetydelight.entities.spell.RichSoilSpellRenderer;
import net.v_black_cat.goetydelight.item.ModCreativeModTabs;
import net.v_black_cat.goetydelight.item.ModItems;
import net.v_black_cat.goetydelight.loot.RegHelper;
import net.v_black_cat.goetydelight.network.NetworkHandler;
import net.v_black_cat.goetydelight.recipe.ModRecipeSerializers;
import net.v_black_cat.goetydelight.recipe.ModRecipeTypes;
import net.v_black_cat.goetydelight.recipe.WorkstationRecipeManager;
import net.v_black_cat.goetydelight.render.item.DollEntityRender;
import net.v_black_cat.goetydelight.render.animation.RotationEffectHandler;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;

import net.v_black_cat.goetydelight.ritual.DelightRitualType;
import net.v_black_cat.goetydelight.screen.*;
import net.v_black_cat.goetydelight.structures.ModStructurePieceTypes;
import net.v_black_cat.goetydelight.structures.ModStructureProcessorTypes;
import net.v_black_cat.goetydelight.structures.ModStructures;
import net.v_black_cat.goetydelight.util.ModSounds;
import org.slf4j.Logger;

import static net.v_black_cat.goetydelight.compat.goetyrevelation.GoetyRevelationCompat.IS_LOADED;
import static net.v_black_cat.goetydelight.loot.ModLootModifier.GLOBAL_LOOT_MODIFIER_CODECS;
import static net.v_black_cat.goetydelight.item.ModItems.ITEMS;
import static net.v_black_cat.goetydelight.block.ModBlocks.BLOCKS;


// The value here should match an entry in the META-INF/mods.toml file
@Mod(GoetyDelight.MODID)
public class GoetyDelight
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "goetydelight";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public GoetyDelight(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        ModCreativeModTabs.register(modEventBus);
        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);

        ModSounds.SOUND_EVENTS.register(modEventBus);

        GLOBAL_LOOT_MODIFIER_CODECS.register(modEventBus);
        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(net.v_black_cat.goetydelight.event.CursedIngotPotTooltipEvents.class);
        }
        RegHelper.LOOT_CONDITIONS.register(modEventBus);
        ModEnchantments.ENCHANTMENTS.register(modEventBus);
        ModEffects.register(modEventBus);
        ModRecipeSerializers.SERIALIZERS.register(modEventBus);
        ModRecipeTypes.RECIPE_TYPES.register(modEventBus);
        MinecraftForge.EVENT_BUS.addListener(WorkstationRecipeManager::onServerStarted);
        ModEntities.register(modEventBus);
        ModBuffTypes.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModActivity.register(modEventBus);
        ModSensor.register(modEventBus);
        ModMemory.register(modEventBus);
        ModEntityDataSerializers.register(modEventBus);

        // 注册结构和结构片段、结构处理器
        ModStructures.register(modEventBus);
        ModStructurePieceTypes.register(modEventBus);
        ModStructureProcessorTypes.register(modEventBus);

        // 注册自定义成就触发器
        ModAdvancementsTrigger.init();

        // 挂载所有模组联动（各模块自带模组存在性判断）
        CompatRegistry.register(modEventBus);

        modEventBus.register(Config.class);
        modEventBus.addListener(ModEntities::registerAttributes);
        Config.captureLegacyConfig(FMLPaths.CONFIGDIR.get());
        context.registerConfig(
                ModConfig.Type.COMMON,
                Config.SPEC,
                "goetydelight-common.toml"
        );
}


    private void commonSetup(final FMLCommonSetupEvent event)
    {
        // Some common setup code
        //LOGGER.info("HELLO FROM COMMON SETUP");

        //if (Config.logDirtBlock)
           // LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        //LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);
        NetworkHandler.register();

        // 联动模块的注册表后置初始化（curios 部分由 CommonRegistry 负责）
        event.enqueueWork(CompatRegistry::commonSetup);

        event.enqueueWork(() -> {
            ComposterBlock.COMPOSTABLES.put(ModItems.METAMORPHIC_SCENT_GRASS.get(), 0.5F);
            ComposterBlock.COMPOSTABLES.put(ModItems.METAMORPHIC_SCENT_FRUIT.get(), 1.0F);
            ComposterBlock.COMPOSTABLES.put(ModItems.METAMORPHIC_SCENT_GRASS_SEEDS.get(), 0.35F);
            ComposterBlock.COMPOSTABLES.put(ModItems.ECTOPLASMIC_MELON.get(), 0.50F);
            ComposterBlock.COMPOSTABLES.put(ModItems.ECTOPLASMIC_MELON_SEEDS.get(), 0.25F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.ECTOPLASMIC_MELON_BLOCK.get().asItem(), 0.95F);
            DelightRitualType.registerRitualType();
        });


        //Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        // Do something when the server starts
        //LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Register a config screen for the Mods list (Forge 1.20.1 has no built-in config GUI).
            MinecraftForge.registerConfigScreen(GoetyDelightConfigScreen::new);
            MinecraftForge.EVENT_BUS.addListener(RotationEffectHandler::onRenderTick);
            MinecraftForge.EVENT_BUS.addListener(RotationEffectHandler::onRenderLivingEvent);
            MenuScreens.register(ModMenuTypes.CURSED_INGOT_POT.get(), CursedIngotPotScreen::new);
            MenuScreens.register(ModMenuTypes.SOUL_CAGE.get(), SoulCageScreen::new);
            BlockEntityRenderers.register(ModBlockEntities.SOUL_CAGE_BE.get(), SoulCageRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.CAN_OF_CANDY_BE.get(),
                    net.v_black_cat.goetydelight.client.CanOfCandyRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.TRIPLE_ICE_CREAM_BE.get(),
                    net.v_black_cat.goetydelight.client.TripleIceCreamRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.DAVID_MARTINES_BE.get(),
                    net.v_black_cat.goetydelight.client.DavidMartinesBlockRenderer::new);
            EntityRenderers.register(ModEntities.CANDY_PROJECTILE.get(),
                    net.v_black_cat.goetydelight.client.CandyProjectileRenderer::new);
            EntityRenderers.register(ModEntities.TARGET_DUMMY.get(), net.minecraft.client.renderer.entity.ArmorStandRenderer::new);
            MenuScreens.register(ModMenuTypes.SHADE_STOVE.get(), ShadeStoveScreen::new);
            MenuScreens.register(ModMenuTypes.NIGHT_STOVE.get(), NightStoveScreen::new);
//            MenuScreens.register(ModMenuTypes.RESTAURANT.get(), RestaurantScreen::new);
            BlockEntityRenderers.register(ModBlockEntities.RENDER_BLOCK.get(), RenderBlockRenderer::new);
//            BlockEntityRenderers.register(ModBlockEntities.RESTAURANT_BE.get(), RestaurantBlockRenderer::new);
            EntityRenderers.register(ModEntities.GHOST_FARMER.get(), GhostFarmerRenderer::new);
            EntityRenderers.register(ModEntities.SOUL_LICH.get(), SoulLichRenderer::new);
            EntityRenderers.register(ModEntities.RICH_SOIL_SPELL.get(), RichSoilSpellRenderer::new);
            EntityRenderers.register(ModEntities.TREE_GROWTH_SPELL.get(), RichSoilSpellRenderer::new);
            EntityRenderers.register(ModEntities.GRASS_CUTTING_SLASH.get(), GrassCuttingSlashRenderer::new);
            EntityRenderers.register(ModEntities.MALEVOLENT_SHRINE.get(), MalevolentShrineEntityRenderer::new);
            EntityRenderers.register(ModEntities.DOLL_ENTITY.get(),DollEntityRender::new);
            EntityRenderers.register(ModEntities.DISPLAY_ENTITY.get(), DisplayEntityRender::new);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CAN_OF_CANDY.get(), RenderType.translucent());
            // 灵魂之笼：贴图有大量 alpha=0 的镂空。方块本体由 BER 用 CAGE_RENDER_TYPE 绘制
            // （renderShape = INVISIBLE），物品形态有自己的 SoulCageItemRenderer，
            // 这里只是给可能走默认方块模型渲染的路径一个合法的 chunk 渲染层。
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOUL_CAGE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ECTOPLASMIC_MELON_STEM.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ATTACHED_ECTOPLASMIC_MELON_STEM.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.DRIPMARBLE_BLOCK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ROYAL_CAKE_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.GHOST_CAKE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SKY_CAKE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SKY_CAKE_B.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.STRAWBERRY_CAKE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ECTOPLASMIC_MELON_BLOCK.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BOAT_STUFFED_ROASTED_WARDEN_BlOCK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ROAST_LAOWANG_BLOCK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.METAMORPHIC_SCENT_GRASS.get(), RenderType.cutout());
            // 蛋糕/切片物品模型同时支持语义 NBT 字段（zhumi / strawberry）；
            // 旧版的 CustomModelData 仍由读取函数兼容。
            event.enqueueWork(() -> {
                ItemProperties.register(ModBlocks.STRAWBERRY_CAKE_ITEM.get(),
                        new ResourceLocation(MODID, "zhumi"),
                        (stack, level, entity, seed) -> StrawberryCakeVariants.isZhumi(stack) ? 1.0F : 0.0F);
                ItemProperties.register(ModItems.STRAWBERRY_CAKE_SLICE.get(),
                        new ResourceLocation(MODID, "zhumi"),
                        (stack, level, entity, seed) -> StrawberryCakeVariants.isZhumi(stack) ? 1.0F : 0.0F);
                ItemProperties.register(ModItems.STRAWBERRY_CAKE_SLICE.get(),
                        new ResourceLocation(MODID, "strawberry"),
                        (stack, level, entity, seed) -> StrawberryCakeVariants.isStrawberry(stack) ? 1.0F : 0.0F);
            });
            if (IS_LOADED) {
                BlockEntityRenderers.register(
                        RevelationCompatRegistry.APOLLYON_CAKE_BE.get(),
                        ApollyonCakeRenderer::new
                );
            }
        }
    }
}
