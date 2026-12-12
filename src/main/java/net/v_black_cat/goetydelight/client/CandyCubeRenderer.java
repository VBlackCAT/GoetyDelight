package net.v_black_cat.goetydelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

public final class CandyCubeRenderer {
    /**
     * UVs of one complete candy cube inside the 16x16 candy sprite.
     * The sprite stores the six faces as 4x4 cells (a triangle-shaped net at 0,0-12,12),
     * ordered down, up, north, south, west, east - the same order as {@code renderBox}.
     */
    public static final float[][] CUBE_UVS = new float[][]{
            {8, 0, 12, 4}, {0, 8, 4, 12}, {0, 0, 4, 4},
            {4, 0, 8, 4}, {4, 4, 8, 8}, {0, 4, 4, 8}
    };

    /**
     * Edge length (in block-model units) that every candy cube is drawn at.
     * can_of_candy.bbmodel mixed 4x4x4 and 2x2x2 cubes, so the slots alone produce candies of
     * different sizes; drawing is normalised to this single edge length around each slot centre
     * (the bottom row's centres are at y=2, so a 2-unit cube still stands on the y=1 floor).
     */
    public static final float CANDY_EDGE = 2.0F;

    private CandyCubeRenderer() {
    }

    public static void renderSlot(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture,
                                  float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
                                  float rotX, float rotY, float rotZ,
                                  float originX, float originY, float originZ,
                                  float[][] uvs, int light) {
        float centerX = (minX + maxX) * 0.5F;
        float centerY = (minY + maxY) * 0.5F;
        float centerZ = (minZ + maxZ) * 0.5F;
        float half = CANDY_EDGE * 0.5F;
        minX = centerX - half;
        minY = centerY - half;
        minZ = centerZ - half;
        maxX = centerX + half;
        maxY = centerY + half;
        maxZ = centerZ + half;
        pose.pushPose();
        pose.translate(originX / 16.0F, originY / 16.0F, originZ / 16.0F);
        if (Math.abs(rotX) > 0.001F) {
            pose.mulPose(Axis.XP.rotationDegrees(rotX));
        }
        if (Math.abs(rotY) > 0.001F) {
            pose.mulPose(Axis.YP.rotationDegrees(rotY));
        }
        if (Math.abs(rotZ) > 0.001F) {
            pose.mulPose(Axis.ZP.rotationDegrees(rotZ));
        }
        pose.translate(-originX / 16.0F, -originY / 16.0F, -originZ / 16.0F);
        renderBox(pose, buffer, texture, minX / 16.0F, minY / 16.0F, minZ / 16.0F,
                maxX / 16.0F, maxY / 16.0F, maxZ / 16.0F, uvs, light);
        pose.popPose();
    }

    public static void renderBox(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture,
                                 float x0, float y0, float z0, float x1, float y1, float z1,
                                 float[][] uvs, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        Matrix4f matrix = pose.last().pose();
        int overlay = OverlayTexture.NO_OVERLAY;

        quad(consumer, matrix, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, uvs[0], 0, -1, 0, sprite, light, overlay);
        quad(consumer, matrix, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, uvs[1], 0, 1, 0, sprite, light, overlay);
        quad(consumer, matrix, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, uvs[2], 0, 0, -1, sprite, light, overlay);
        quad(consumer, matrix, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, uvs[3], 0, 0, 1, sprite, light, overlay);
        quad(consumer, matrix, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, uvs[4], -1, 0, 0, sprite, light, overlay);
        quad(consumer, matrix, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, uvs[5], 1, 0, 0, sprite, light, overlay);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float[] uv, float nx, float ny, float nz,
                             TextureAtlasSprite sprite, int light, int overlay) {
        // TextureAtlasSprite#getU(double)/getV(double) already take a texture-pixel coordinate
        // (0..16) and divide by 16 internally (see FaceBakery). Dividing here as well collapsed
        // every face onto texel (0,0), which is why the candy looked like one flat colour.
        float u0 = uv == null ? 0.0F : sprite.getU(uv[0]);
        float v0 = uv == null ? 0.0F : sprite.getV(uv[1]);
        float u1 = uv == null ? 16.0F : sprite.getU(uv[2]);
        float v1 = uv == null ? 16.0F : sprite.getV(uv[3]);
        // Minecraft culls back faces for RenderType.entityCutout (front face = counter-clockwise
        // when viewed from outside). The corners below are listed clockwise when seen from
        // outside, so emit them in reverse order, otherwise the cube is drawn inside-out and the
        // player sees the inner side of the opposite faces.
        vertex(consumer, matrix, x3, y3, z3, u0, v1, nx, ny, nz, light, overlay);
        vertex(consumer, matrix, x2, y2, z2, u1, v1, nx, ny, nz, light, overlay);
        vertex(consumer, matrix, x1, y1, z1, u1, v0, nx, ny, nz, light, overlay);
        vertex(consumer, matrix, x0, y0, z0, u0, v0, nx, ny, nz, light, overlay);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float nx, float ny, float nz, int light, int overlay) {
        consumer.vertex(matrix, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(nx, ny, nz).endVertex();
    }
}
