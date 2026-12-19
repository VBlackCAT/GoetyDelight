package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 大卫·马丁内斯（饮品）的物品渲染：用基岩版模型系统画（支持三轴任意角度旋转），
 * 模型见 {@link DavidMartinesModel}。
 */
public class DavidMartinesItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation TEXTURE =
            new ResourceLocation("goetydelight", "textures/item/david_martines.png");

    private DavidMartinesModel model;

    public DavidMartinesItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (this.model == null) {
            this.model = new DavidMartinesModel();
        }
        // 模型本身底在 y=0、x 中心在 7/16，物品渲染需要把它居中到物品原点
        // （ItemRenderer 已经在调用前 translate(-0.5, -0.5, -0.5)）
        poseStack.pushPose();
        poseStack.translate(1.0D / 16.0D, 1.25D / 16.0D, 0.0D);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
