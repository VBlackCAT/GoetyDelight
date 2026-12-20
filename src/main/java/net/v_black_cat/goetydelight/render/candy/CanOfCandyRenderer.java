package net.v_black_cat.goetydelight.render.candy;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.block.CanOfCandyBlockEntity;
import net.v_black_cat.goetydelight.block.CanOfCandySlots;

public class CanOfCandyRenderer implements BlockEntityRenderer<CanOfCandyBlockEntity> {
    public static final ResourceLocation RED_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("goetydelight", "block/can_of_candy_3");
    public static final ResourceLocation GREEN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("goetydelight", "block/can_of_candy_1");
    public static final ResourceLocation SHADOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("goetydelight", "block/can_of_candy_4");

    public static ResourceLocation textureFor(CandyType type) {
        return switch (type) {
            case RED -> RED_TEXTURE;
            case GREEN -> GREEN_TEXTURE;
            case SHADOW -> SHADOW_TEXTURE;
        };
    }

    public CanOfCandyRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CanOfCandyBlockEntity blockEntity, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        CandyType[] candies = blockEntity.getCandies();
        for (int i = 0; i < candies.length && i < CanOfCandySlots.SLOTS.length; i++) {
            CandyType type = candies[i];
            if (type == null) {
                continue;
            }
            CanOfCandySlots.Slot slot = CanOfCandySlots.SLOTS[i];
            CandyCubeRenderer.renderSlot(pose, buffer, textureFor(type),
                    slot.minX(), slot.minY(), slot.minZ(), slot.maxX(), slot.maxY(), slot.maxZ(),
                    slot.rotX(), slot.rotY(), slot.rotZ(), slot.originX(), slot.originY(), slot.originZ(),
                    slot.uvs(), packedLight);
        }
    }
}
