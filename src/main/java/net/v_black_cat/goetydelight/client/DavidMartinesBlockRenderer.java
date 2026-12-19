package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.v_black_cat.goetydelight.block.DavidMartinesBlockEntity;

/**
 * 大卫·马丁内斯（放置形态）的方块渲染：用基岩版模型系统绘制。
 */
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
        // 模型 x 中心在 7/16，平移到方块中心（8/16）；底部本身在 y=0
        poseStack.translate(1.0D / 16.0D, 0.0D, 0.0D);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(DavidMartinesItemRenderer.TEXTURE));
        model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
