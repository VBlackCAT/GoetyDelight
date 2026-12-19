package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.v_black_cat.goetydelight.block.TripleIceCreamBlockEntity;

/**
 * 三色冰淇淋方块的模型渲染（基岩版模型，任意角度旋转）。
 */
public class TripleIceCreamRenderer implements BlockEntityRenderer<TripleIceCreamBlockEntity> {
    public static final ResourceLocation TEXTURE =
            new ResourceLocation("goetydelight", "textures/block/triple_ice_cream.png");

    private static TripleIceCreamModel model;

    public TripleIceCreamRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TripleIceCreamBlockEntity blockEntity, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (model == null) {
            model = new TripleIceCreamModel();
        }
        // yepian 组的零厚度叶片是双面的；启用背面剔除后，正反面各用自己那一侧的
        // 法线/贴图，避免从背面看时因法线朝反而变黑。
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        model.renderToBuffer(pose, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
