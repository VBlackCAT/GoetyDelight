package net.v_black_cat.goetydelight.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBlocks;
import net.v_black_cat.goetydelight.init.ModItemBlockRender;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.init.doll.CustomDollReloadListener;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;
import net.v_black_cat.goetydelight.visual.client.ScreenSpaceDepthEffectPostProcessor;

public class ClientSetupHandler {
    public static void onClientSetup(FMLClientSetupEvent event) {
        GoetyDelight.LOGGER.debug("HELLO FROM CLIENT SETUP");
        GoetyDelight.LOGGER.debug("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

        event.enqueueWork(() -> {
            ModItemBlockRender.setRenderLayer();
            var zhumi = ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "zhumi");
            ItemProperties.register(ModBlocks.STRAWBERRY_CAKE.get().asItem(), zhumi,
                    (stack, level, entity, seed) -> StrawberryCakeVariants.isZhumi(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.STRAWBERRY_CAKE_SLICE.get(), zhumi,
                    (stack, level, entity, seed) -> StrawberryCakeVariants.isZhumi(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.STRAWBERRY_CAKE_SLICE.get(),
                    ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "strawberry"),
                    (stack, level, entity, seed) -> StrawberryCakeVariants.isStrawberry(stack) ? 1.0F : 0.0F);
        });
    }
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new CustomDollReloadListener());
        event.registerReloadListener(ScreenSpaceDepthEffectPostProcessor.reloadListener());
    }
}
