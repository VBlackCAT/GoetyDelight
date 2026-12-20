package net.v_black_cat.goetydelight.init.client;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.compat.curios.CuriosCompat;
import net.v_black_cat.goetydelight.entities.ghostfarmer.GhostFarmerModel;
import net.v_black_cat.goetydelight.entities.ghostfarmer.GhostFarmerRenderer;
import net.v_black_cat.goetydelight.entities.soul_lich.SoulLichModel;
import net.v_black_cat.goetydelight.entities.soul_lich.SoulLichRenderer;
import net.v_black_cat.goetydelight.entities.spell.GrassCuttingSlashRenderer;
import net.v_black_cat.goetydelight.entities.spell.RichSoilSpellRenderer;
import net.v_black_cat.goetydelight.init.ModBlockEntities;
import net.v_black_cat.goetydelight.init.ModEntities;
import net.v_black_cat.goetydelight.init.ModMenuTypes;
import net.v_black_cat.goetydelight.item.FalseProverbsItemModel;
import net.v_black_cat.goetydelight.render.doll.CustomDollRender;
import net.v_black_cat.goetydelight.render.doll.DollEntityRender;
import net.v_black_cat.goetydelight.render.candy.CanOfCandyRenderer;
import net.v_black_cat.goetydelight.render.candy.CandyProjectileRenderer;
import net.v_black_cat.goetydelight.renderer.FalseProverbsBackLayer;
import net.v_black_cat.goetydelight.screen.CursedIngotPotScreen;
import net.v_black_cat.goetydelight.screen.NightStoveScreen;
import net.v_black_cat.goetydelight.screen.ShadeStoveScreen;
import net.v_black_cat.goetydelight.screen.SoulCageScreen;
import net.v_black_cat.goetydelight.block.SoulCageRenderer;
import net.v_black_cat.goetydelight.client.TripleIceCreamRenderer;
import net.v_black_cat.goetydelight.client.DavidMartinesBlockRenderer;
import net.v_black_cat.goetydelight.entities.TargetDummyEntity;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;

@EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.NIGHT_STOVE.get(), NightStoveScreen::new);
        event.register(ModMenuTypes.SHADE_STOVE.get(), ShadeStoveScreen::new);
        event.register(ModMenuTypes.CURSED_INGOT_POT.get(), CursedIngotPotScreen::new);
        event.register(ModMenuTypes.SOUL_CAGE.get(), SoulCageScreen::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        // 物品栏/BEWLR 用的模型层（背部渲染层直接用物品模型，不需要额外的实体层）
        event.registerLayerDefinition(
                FalseProverbsItemModel.LAYER_LOCATION,
                FalseProverbsItemModel::createBodyLayer
        );
        event.registerLayerDefinition(ModLayerDefinitions.GHOST_FARMER, GhostFarmerModel::createBodyLayer);
        event.registerLayerDefinition(ModLayerDefinitions.SOUL_LICH, SoulLichModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new FalseProverbsBackLayer(playerRenderer));
            }
        }
        CuriosCompat.addEntityLayers(event);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GHOST_FARMER.get(), GhostFarmerRenderer::new);
        event.registerEntityRenderer(ModEntities.PIG_SERVANT.get(), PigRenderer::new);
        event.registerEntityRenderer(ModEntities.SOUL_LICH.get(), SoulLichRenderer::new);

        event.registerEntityRenderer(ModEntities.RICH_SOIL_SPELL.get(), RichSoilSpellRenderer::new);
        event.registerEntityRenderer(ModEntities.TREE_GROWTH_SPELL.get(), RichSoilSpellRenderer::new);
        event.registerEntityRenderer(ModEntities.GRASS_CUTTING_SLASH.get(), GrassCuttingSlashRenderer::new);

        event.registerEntityRenderer(ModEntities.DOLL_ENTITY.get(), DollEntityRender::new);
        event.registerEntityRenderer(ModEntities.CANDY_PROJECTILE.get(), CandyProjectileRenderer::new);
        event.registerEntityRenderer(ModEntities.TARGET_DUMMY.get(), ArmorStandRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DOLL_BLOCK.get(), CustomDollRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BAKAHAOZI_BE.get(), CustomDollRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CAN_OF_CANDY_BE.get(), CanOfCandyRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SOUL_CAGE_BE.get(), SoulCageRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TRIPLE_ICE_CREAM_BE.get(), TripleIceCreamRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DAVID_MARTINES_BE.get(), DavidMartinesBlockRenderer::new);
    }
}
