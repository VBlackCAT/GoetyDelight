package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.block.ModBlocks;
import net.v_black_cat.goetydelight.block.SoulCageRenderer;

/**
 * 灵魂之笼的物品渲染：直接用方块模型 + {@link SoulCageRenderer#CAGE_RENDER_TYPE}
 * （关闭背面剔除的 cutout），保证背包图标 / 手持 / 掉落物和世界里的方块看起来一致。
 */
public class SoulCageItemRenderer extends BlockEntityWithoutLevelRenderer {
    public SoulCageItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        SoulCageRenderer.renderCageModel(ModBlocks.SOUL_CAGE.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay);
        SoulCageRenderer.renderCageModel(ModBlocks.SOUL_CAGE_SHUA.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay);
    }
}
