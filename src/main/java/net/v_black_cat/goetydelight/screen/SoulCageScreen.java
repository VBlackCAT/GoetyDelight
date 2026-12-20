package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.network.CageActionPacket;
import net.v_black_cat.goetydelight.network.NetworkHandler;

import java.util.List;

/**
 * 灵魂之笼主界面。
 */
public class SoulCageScreen extends AbstractContainerScreen<SoulCageMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(GoetyDelight.MODID, "textures/gui/soul_cage.png");

    private static final int GUI_WIDTH = 256;
    private static final int GUI_HEIGHT = 256;

    private Button dummyButton;
    private Button recordsButton;
    private Button claimXpButton;
    private Button startButton;

    private String previewMobId;
    private LivingEntity previewEntity;

    public SoulCageScreen(SoulCageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        this.dummyButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("goetydelight.soul_cage.dummy_on"),
                        button -> this.sendAction(CageActionPacket.ACTION_TOGGLE_DUMMY, 0))
                .bounds(this.leftPos + 8, this.topPos + 8, 60, 18)
                .build());
        this.startButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("goetydelight.soul_cage.start"),
                        button -> this.sendAction(CageActionPacket.ACTION_TOGGLE_RUNNING, 0))
                .bounds(this.leftPos + 72, this.topPos + 8, 24, 18)
                .build());
        this.recordsButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("goetydelight.soul_cage.records", 0),
                        button -> this.openRecords())
                .bounds(this.leftPos + 8, this.topPos + 28, 88, 18)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("-"),
                        button -> this.sendAction(CageActionPacket.ACTION_INTERVAL_DELTA, -5))
                .bounds(this.leftPos + 8, this.topPos + 52, 18, 16)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("+"),
                        button -> this.sendAction(CageActionPacket.ACTION_INTERVAL_DELTA, 5))
                .bounds(this.leftPos + 72, this.topPos + 52, 18, 16)
                .build());
        this.claimXpButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("goetydelight.soul_cage.claim_xp", 0),
                        button -> this.sendAction(CageActionPacket.ACTION_CLAIM_EXPERIENCE, 0))
                .bounds(this.leftPos + 56, this.topPos + 74, 40, 18)
                .build());
    }

    private void sendAction(int action, int value) {
        NetworkHandler.sendToServer(new CageActionPacket(this.menu.getBlockEntity().getBlockPos(), action, value));
    }

    private void openRecords() {
        this.minecraft.setScreen(new SoulCageRecordsScreen(this, this.menu.getBlockEntity().getLastAttack()));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        int records = this.menu.getDataValue(11);
        if (this.dummyButton != null) {
            this.dummyButton.setMessage(Component.translatable(this.menu.getDataValue(10) != 0
                    ? "goetydelight.soul_cage.dummy_on"
                    : "goetydelight.soul_cage.dummy_off"));
        }
        if (this.recordsButton != null) {
            this.recordsButton.setMessage(Component.translatable("goetydelight.soul_cage.records", records));
        }
        if (this.claimXpButton != null) {
            int experience = this.menu.getBlockEntity().getStoredExperience();
            this.claimXpButton.setMessage(Component.translatable("goetydelight.soul_cage.claim_xp", experience));
            this.claimXpButton.active = experience > 0;
        }
        if (this.startButton != null) {
            this.startButton.setMessage(Component.translatable(this.menu.getBlockEntity().isRunning()
                    ? "goetydelight.soul_cage.stop"
                    : "goetydelight.soul_cage.start"));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderSlotHints(graphics, mouseX, mouseY);
        this.renderDropTooltips(graphics, mouseX, mouseY);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    private void renderSlotHints(GuiGraphics graphics, int mouseX, int mouseY) {
        int soulX = this.leftPos + SoulCageMenu.SOUL_SLOT_X;
        int soulY = this.topPos + SoulCageMenu.SOUL_SLOT_Y;
        if (mouseX >= soulX && mouseX < soulX + 16 && mouseY >= soulY && mouseY < soulY + 16
                && this.menu.getSlot(SoulCageBlockEntity.SOUL_SLOT).getItem().isEmpty()) {
            graphics.renderTooltip(this.font, Component.translatable(
                    "goetydelight.soul_cage.slot_hint.soul_supply"), mouseX, mouseY);
            return;
        }

        int mobX = this.leftPos + SoulCageMenu.MOB_SLOT_X;
        int mobY = this.topPos + SoulCageMenu.MOB_SLOT_Y;
        if (mouseX >= mobX && mouseX < mobX + 16 && mouseY >= mobY && mouseY < mobY + 16
                && this.menu.getSlot(SoulCageBlockEntity.MOB_SLOT).getItem().isEmpty()) {
            graphics.renderTooltip(this.font, Component.translatable(
                    "goetydelight.soul_cage.slot_hint.mob_cage"), mouseX, mouseY);
        }
    }

    private List<ItemStack> getPreviewDrops() {
        SoulCageBlockEntity cage = this.menu.getBlockEntity();
        String mobId = cage.getMobId();
        if (mobId != null && net.v_black_cat.goetydelight.compat.jer.JerCompat.isLoaded()) {
            ResourceLocation id = ResourceLocation.tryParse(mobId);
            EntityType<?> type = id == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(id);
            List<ItemStack> jer = net.v_black_cat.goetydelight.compat.jer.JerCompat.getDrops(type);
            if (!jer.isEmpty()) {
                return jer;
            }
        }
        return cage.getPreviewDrops();
    }

    private void renderDropTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        List<ItemStack> drops = this.getPreviewDrops();
        int shown = Math.min(drops.size(), 4);
        int baseX = this.leftPos + 182;
        int baseY = this.topPos + 81;
        for (int i = 0; i < shown; i++) {
            if (mouseX >= baseX + i * 17 && mouseX < baseX + i * 17 + 16
                    && mouseY >= baseY && mouseY < baseY + 16) {
                graphics.renderTooltip(this.font, drops.get(i), mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        int x = this.leftPos;
        int y = this.topPos;
        int active = this.menu.getDataValue(0);
        int souls = this.menu.getDataValue(1);
        int interval = this.menu.getDataValue(2);
        int health = this.menu.getDataValue(3);
        int maxHealth = this.menu.getDataValue(4);
        boolean boss = this.menu.getDataValue(5) != 0;
        float attack = this.menu.getDataValue(6) / 10.0F;
        int armor = this.menu.getDataValue(7);
        float toughness = this.menu.getDataValue(8) / 10.0F;
        boolean hasMob = this.menu.getDataValue(9) != 0;
        int records = this.menu.getDataValue(11);

        // interval value
        graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.interval_value", String.format("%.2f", interval / 20.0F)),
                x + 30, y + 57, 0xC8B8E0, false);

        // status line under the control panel
        String statusKey;
        if (this.menu.getBlockEntity().isBannedTarget()) {
            statusKey = "goetydelight.soul_cage.banned";
        } else if (active != 0) {
            statusKey = "goetydelight.soul_cage.status_working";
        } else if (!this.menu.getBlockEntity().isRunning()) {
            statusKey = "goetydelight.soul_cage.status_stopped";
        } else if (!hasMob) {
            statusKey = "goetydelight.soul_cage.no_target";
        } else if (souls <= 0) {
            statusKey = "goetydelight.soul_cage.no_soul";
        } else if (records == 0) {
            statusKey = "goetydelight.soul_cage.no_records";
        } else {
            statusKey = "goetydelight.soul_cage.status_idle";
        }
        graphics.drawString(this.font, Component.translatable(statusKey),
                x + 8, y + 96, active != 0 ? 0x7CE08A : 0xB05050, false);

        // entity preview（按包围盒限制大小，避免超出展示框）
        LivingEntity entity = this.getPreviewEntity();
        if (entity != null) {
            float entitySize = Math.max(0.5F, Math.max(entity.getBbHeight(), entity.getBbWidth()));
            int entityScale = Mth.clamp((int) (44.0F / entitySize), 4, 30);
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 140, y + 82, entityScale,
                    (float) (x + 140) - mouseX, (float) (y + 82) - mouseY, entity);
        } else {
            graphics.drawCenteredString(this.font, Component.translatable("goetydelight.soul_cage.no_target"),
                    x + 140, y + 46, 0x776A86);
        }

        // info panel
        int infoX = x + 182;
        int infoY = y + 9;
        this.drawInfo(graphics, infoX, infoY, "health", health + " / " + maxHealth, 0xE0D8EC);
        this.drawInfo(graphics, infoX, infoY + 10, "attack", String.format("%.1f", attack), 0xE0D8EC);
        this.drawInfo(graphics, infoX, infoY + 20, "armor", Integer.toString(armor), 0xE0D8EC);
        this.drawInfo(graphics, infoX, infoY + 30, "toughness", String.format("%.1f", toughness), 0xE0D8EC);
        this.drawInfo(graphics, infoX, infoY + 40, "boss", Component.translatable(boss ? "gui.yes" : "gui.no").getString(), boss ? 0xFF7070 : 0xE0D8EC);
        this.drawInfo(graphics, infoX, infoY + 50, "soul", Integer.toString(souls), 0xB690E8);

        graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.drops"), infoX, infoY + 62, 0x9A8CAC, false);
        if (net.minecraftforge.fml.ModList.get().isLoaded("jeresources") || net.minecraftforge.fml.ModList.get().isLoaded("jei")) {
            List<ItemStack> drops = this.getPreviewDrops();
            int shown = Math.min(drops.size(), 4);
            for (int i = 0; i < shown; i++) {
                graphics.renderItem(drops.get(i), infoX + i * 17, infoY + 72);
            }
            if (drops.size() > shown) {
                graphics.drawString(this.font, "+" + (drops.size() - shown), infoX + shown * 17 + 2, infoY + 78, 0x8A7C9A, false);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 标题由顶部按钮占用，这里不再绘制默认标题。
    }

    private void drawInfo(GuiGraphics graphics, int x, int y, String key, String value, int color) {
        graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage." + key), x, y, 0x9A8CAC, false);
        graphics.drawString(this.font, value, x + 40, y, color, false);
    }

    private LivingEntity getPreviewEntity() {
        SoulCageBlockEntity cage = this.menu.getBlockEntity();
        String mobId = cage.getMobId();
        if (mobId == null) {
            this.previewMobId = null;
            this.previewEntity = null;
            return null;
        }
        if (!mobId.equals(this.previewMobId)) {
            this.previewMobId = mobId;
            this.previewEntity = null;
            ResourceLocation id = ResourceLocation.tryParse(mobId);
            EntityType<?> type = id == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (type != null && this.minecraft != null && this.minecraft.level != null) {
                try {
                    Entity entity = type.create(this.minecraft.level);
                    if (entity instanceof LivingEntity living) {
                        living.setPos(0.0D, 0.0D, 0.0D);
                        this.previewEntity = living;
                    }
                } catch (Exception exception) {
                    this.previewEntity = null;
                }
            }
        }
        if (this.previewEntity != null && this.minecraft != null && this.minecraft.player != null) {
            this.previewEntity.tickCount = this.minecraft.player.tickCount;
        }
        return this.previewEntity;
    }
}
