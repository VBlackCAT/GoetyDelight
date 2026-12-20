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
        // 模型坐标与方块碰撞箱都直接使用源模型的 x 4..10 / z 5..11，不再额外平移。
        // 模型里的玻璃/液体壳是内翻的，必须启用背面剔除，否则外壳会变成不透明杯子。
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutout(DavidMartinesItemRenderer.TEXTURE));
        model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
