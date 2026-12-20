package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.v_black_cat.goetydelight.block.DavidMartinesBlockEntity;

/** 大卫·马丁内斯放置形态的基岩模型渲染器。 */
public class DavidMartinesBlockRenderer implements BlockEntityRenderer<DavidMartinesBlockEntity> {
    private static DavidMartinesModel model;

    public DavidMartinesBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DavidMartinesBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (model == null) {
            model = new DavidMartinesModel();
        }
        poseStack.pushPose();
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutout(DavidMartinesItemRenderer.TEXTURE));
        model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
