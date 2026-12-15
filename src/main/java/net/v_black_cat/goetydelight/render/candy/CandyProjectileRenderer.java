package net.v_black_cat.goetydelight.render.candy;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.entities.CandyProjectile;

public class CandyProjectileRenderer extends EntityRenderer<CandyProjectile> {
    public CandyProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CandyProjectile entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight) {
        pose.pushPose();
        pose.scale(0.6F, 0.6F, 0.6F);
        pose.translate(0.0F, 0.05F, 0.0F);
        CandyCubeRenderer.renderBox(pose, buffer,
                entity.getCandyType() == CandyType.RED
                        ? CanOfCandyRenderer.RED_TEXTURE : CanOfCandyRenderer.GREEN_TEXTURE,
                -0.125F, -0.125F, -0.125F, 0.125F, 0.125F, 0.125F,
                CandyCubeRenderer.CUBE_UVS, packedLight);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CandyProjectile entity) {
        return entity.getCandyType() == CandyType.RED
                ? CanOfCandyRenderer.RED_TEXTURE : CanOfCandyRenderer.GREEN_TEXTURE;
    }
}
