package net.v_black_cat.goetydelight.block;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.v_black_cat.goetydelight.init.ModBlocks;
import org.joml.Quaternionf;

import java.lang.ref.WeakReference;

/**
 * 灵魂之笼的方块实体渲染：灵魂槽物品悬浮旋转 + 生物槽目标模型显示。
 * <p>
 * 笼体本身使用方块模型（active 状态时 "shua" 部分上移 16 像素）。
 */
public class SoulCageRenderer implements BlockEntityRenderer<SoulCageBlockEntity> {
    /**
     * Blockbench 预览是双面渲染，往笼子里看能看到盖子内壁；而区块渲染只画正面。
     * 所以整个笼子交给 BER 用这个关掉背面剔除的 cutout 类型来画。
     * 物品形态（图标/手持）也复用这个类型（见 GoetyDelight.ClientModEvents）。
     */
    public static final RenderType CAGE_RENDER_TYPE = RenderType.create(
            "soul_cage_cutout_no_cull",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            256,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeCutoutShader))
                    .setTextureState(new RenderStateShard.TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, true))
                    // 不显式打开 lightmap 的话，CompositeState 默认是关的，Sampler2 采样不到光照贴图
                    // → 渲染出来是纯黑剪影（alpha 正常、RGB 全 0）。
                    .setLightmapState(new RenderStateShard.LightmapStateShard(true))
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .createCompositeState(true));

    /**
     * 直接走 {@code BlockModelRenderer} 烘焙渲染，不能用 {@code BlockRenderDispatcher#renderSingleBlock}：
     * 后者看到 {@link net.minecraft.world.level.block.RenderShape#INVISIBLE} 会直接返回，
     * 而灵魂之笼正是 INVISIBLE（区块渲染不画它，交给 BER）。方块和物品渲染器共用这个方法。
     */
    public static void renderCageModel(net.minecraft.world.level.block.state.BlockState state, PoseStack poseStack,
                                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        net.minecraft.client.resources.model.BakedModel model = dispatcher.getBlockModel(state);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(CAGE_RENDER_TYPE),
                state, model, 1.0F, 1.0F, 1.0F, packedLight, packedOverlay, ModelData.EMPTY, CAGE_RENDER_TYPE);
    }

    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityDispatcher;

    private String previewMobId;
    // 渲染器在退回标题界面后仍存在，不能通过预览实体保留旧 ClientLevel。
    private WeakReference<LivingEntity> previewMob = new WeakReference<>(null);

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

        // 笼体本身也由 BER 画（方块 renderShape = INVISIBLE），这样才能关掉背面剔除。
        renderCageModel(ModBlocks.SOUL_CAGE.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay);

        // 上半部分（shua）：放入灵魂物品后平滑上浮 8 像素（0.5 格）。
        poseStack.pushPose();
        poseStack.translate(0.0D, progress * 0.5D, 0.0D);
        renderCageModel(ModBlocks.SOUL_CAGE_SHUA.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay);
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
            this.previewMob.clear();
            return null;
        }
        LivingEntity preview = this.previewMob.get();
        if (!mobId.equals(this.previewMobId) || preview == null || preview.level() != level) {
            this.previewMobId = mobId;
            preview = null;
            ResourceLocation id = ResourceLocation.tryParse(mobId);
            EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.get(id);
            if (type != null) {
                try {
                    Entity entity = type.create(level);
                    if (entity instanceof LivingEntity living) {
                        living.setPos(0.0D, 0.0D, 0.0D);
                        preview = living;
                    }
                } catch (Exception exception) {
                    preview = null;
                }
            }
            this.previewMob = new WeakReference<>(preview);
        }
        return preview;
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
