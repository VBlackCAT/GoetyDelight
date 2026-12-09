package net.v_black_cat.goetydelight.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;

/**
 * 灵魂之笼的方块实体渲染：灵魂槽物品悬浮旋转 + 生物槽目标模型显示。
 * <p>
 * 笼体本身使用方块模型（active 状态时 "shua" 部分上移 16 像素）。
 */
public class SoulCageRenderer implements BlockEntityRenderer<SoulCageBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityDispatcher;

    private String previewMobId;
    private LivingEntity previewMob;

    public SoulCageRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.entityDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
    }

    @Override
    public void render(SoulCageBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }
        float time = level.getGameTime() + partialTick;
        float progress = blockEntity.getShuaProgress(partialTick);

        // 上半部分（shua）：放入灵魂物品后平滑上浮 8 像素（0.5 格）。
        poseStack.pushPose();
        poseStack.translate(0.0D, progress * 0.5D, 0.0D);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.SOUL_CAGE_SHUA.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay,
                ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();

        ItemStack soul = blockEntity.getSoulStack();
        if (!soul.isEmpty()) {
            double itemY = 0.7D + progress * 0.25D;
            poseStack.pushPose();
            poseStack.translate(0.5D, itemY + Math.sin(time * 0.12D) * 0.06D, 0.5D);
            poseStack.mulPose(new Quaternionf().rotateY((time * 3.0F) * Mth.DEG_TO_RAD));
            poseStack.scale(0.55F, 0.55F, 0.55F);
            this.itemRenderer.renderStatic(soul, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                    poseStack, bufferSource, level, 0);
            poseStack.popPose();
        }

        LivingEntity mob = this.getPreviewMob(blockEntity, level);
        if (mob != null) {
            double baseY = 1.72D + progress * 0.5D;
            this.renderMob(mob, baseY, time, partialTick, poseStack, bufferSource, packedLight);
        }
    }

    private LivingEntity getPreviewMob(SoulCageBlockEntity blockEntity, Level level) {
        String mobId = blockEntity.getMobId();
        if (mobId == null) {
            this.previewMobId = null;
            this.previewMob = null;
            return null;
        }
        if (!mobId.equals(this.previewMobId) || this.previewMob == null || this.previewMob.level() != level) {
            this.previewMobId = mobId;
            this.previewMob = null;
            ResourceLocation id = ResourceLocation.tryParse(mobId);
            EntityType<?> type = id == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (type != null) {
                try {
                    Entity entity = type.create(level);
                    if (entity instanceof LivingEntity living) {
                        living.setPos(0.0D, 0.0D, 0.0D);
                        this.previewMob = living;
                    }
                } catch (Exception exception) {
                    this.previewMob = null;
                }
            }
        }
        return this.previewMob;
    }

    private void renderMob(LivingEntity entity, double baseY, float time, float partialTick,
                           PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float height = Math.max(0.5F, entity.getBbHeight());
        float width = Math.max(0.5F, entity.getBbWidth());
        float scale = Mth.clamp(Math.min(0.9F / height, 0.9F / width), 0.05F, 1.0F);
        float yaw = (time * 2.5F) % 360.0F;

        entity.setPos(0.0D, 0.0D, 0.0D);
        entity.tickCount = (int) time;
        entity.setYRot(yaw);
        entity.yBodyRot = yaw;
        entity.yBodyRotO = yaw;
        entity.yHeadRot = yaw;
        entity.yHeadRotO = yaw;

        poseStack.pushPose();
        poseStack.translate(0.5D, baseY, 0.5D);
        poseStack.scale(scale, scale, scale);
        this.entityDispatcher.render(entity, 0.0D, 0.0D, 0.0D, yaw, partialTick,
                poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
