package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.network.payload.CageActionPayload;
import net.v_black_cat.goetydelight.screen.SoulCageGui.CageButton;

import java.util.List;
import java.util.Locale;

public class SoulCageScreen extends AbstractContainerScreen<SoulCageMenu> {
    private static final int GUI_WIDTH = 278;
    private static final int GUI_HEIGHT = 240;
    private static final int CONTENT_X = 10;
    private static final int INVENTORY_PANEL_WIDTH = SoulCageMenu.STORAGE_COLUMNS * SoulCageMenu.SLOT_SPACING + 8;
    private static final int DETAILS_X = 178;
    private static final int DETAILS_WIDTH = 94;
    private static final int DETAIL_TEXT_X = DETAILS_X + 6;
    private static final int DETAIL_TEXT_WIDTH = DETAILS_WIDTH - 12;
    private static final int DROPS_Y = 184;
    private static final int DROPS_COLUMNS = 4;
    private static final int DROPS_ROWS = 3;
    private static final int DROP_SPACING = 20;
    private static final Component NO_VALUE = Component.literal("—");

    private final boolean showDropPreview =
            ModList.get().isLoaded("jeresources") || ModList.get().isLoaded("jei");
    private Button dummyButton;
    private Button recordsButton;
    private Button claimXpButton;
    private Button startButton;

    private String previewMobId;
    private LivingEntity previewEntity;
    private Component clippedText;

    public SoulCageScreen(SoulCageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.startButton = this.addButton("start", CONTENT_X, 23, 77,
                button -> this.sendAction(CageActionPayload.ACTION_TOGGLE_RUNNING, 0), true);
        this.dummyButton = this.addButton("dummy_off", 91, 23, 81,
                button -> this.sendAction(CageActionPayload.ACTION_TOGGLE_DUMMY, 0), false);
        this.recordsButton = this.addButton("records", CONTENT_X, 43, 89,
                button -> this.openRecords(), false);
        this.recordsButton.setTooltip(Tooltip.create(message("records.tooltip")));
        this.claimXpButton = this.addButton("claim_xp", 103, 43, 69,
                button -> this.sendAction(CageActionPayload.ACTION_CLAIM_EXPERIENCE, 0), false);

        this.addRenderableWidget(new CageButton(this.leftPos + 100, this.topPos + 62, 16, 18,
                Component.literal("-"), button -> this.sendAction(CageActionPayload.ACTION_INTERVAL_DELTA, -5), false)
        ).setTooltip(Tooltip.create(message("interval_decrease")));
        this.addRenderableWidget(new CageButton(this.leftPos + 156, this.topPos + 62, 16, 18,
                Component.literal("+"), button -> this.sendAction(CageActionPayload.ACTION_INTERVAL_DELTA, 5), false)
        ).setTooltip(Tooltip.create(message("interval_increase")));
        this.refreshButtons();
    }

    private Button addButton(String key, int x, int y, int width, Button.OnPress onPress, boolean primary) {
        return this.addRenderableWidget(new CageButton(this.leftPos + x, this.topPos + y, width, 17,
                message(key), onPress, primary));
    }

    private void sendAction(int action, int value) {
        PacketDistributor.sendToServer(new CageActionPayload(this.menu.getBlockEntity().getBlockPos(), action, value));
    }

    private void openRecords() {
        this.minecraft.setScreen(new SoulCageRecordsScreen(this, this.menu.getBlockEntity().getAttackRecords()));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.refreshButtons();
    }

    private void refreshButtons() {
        SoulCageBlockEntity cage = this.menu.getBlockEntity();
        String dummyAction = this.menu.getDataValue(10) != 0 ? "dummy_on" : "dummy_off";
        updateButton(this.dummyButton, message(dummyAction), message(dummyAction + ".tooltip"));
        this.recordsButton.setMessage(message("records", this.menu.getDataValue(11)));
        int experience = cage.getStoredExperience();
        updateButton(this.claimXpButton, message("claim_xp", experience),
                experience > 0 ? message("claim_xp.tooltip", experience) : message("claim_xp.empty_tooltip"));
        this.claimXpButton.active = experience > 0;
        String runningAction = cage.isRunning() ? "stop" : "start";
        updateButton(this.startButton, message(runningAction), message(runningAction + ".tooltip"));
    }

    private static void updateButton(Button button, Component label, Component description) {
        if (button.getTooltip() == null || !button.getMessage().equals(label)) {
            button.setMessage(label);
            button.setTooltip(Tooltip.create(description));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.clippedText = null;
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (!this.menu.getCarried().isEmpty()) {
            return;
        }
        if (this.hoveredSlot == this.menu.getSlot(SoulCageBlockEntity.SOUL_SLOT) && !this.hoveredSlot.hasItem()) {
            graphics.renderTooltip(this.font, message("slot_hint.soul_supply"), mouseX, mouseY);
        } else if (this.hoveredSlot == this.menu.getSlot(SoulCageBlockEntity.MOB_SLOT) && !this.hoveredSlot.hasItem()) {
            graphics.renderTooltip(this.font, message("slot_hint.mob_cage"), mouseX, mouseY);
        } else if (this.clippedText != null) {
            SoulCageGui.renderTextTooltip(graphics, this.font, this.clippedText, mouseX, mouseY);
        } else {
            this.renderDropTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        SoulCageGui.frame(graphics, x, y, GUI_WIDTH, GUI_HEIGHT, SoulCageGui.BORDER, 0xFF191321);
        graphics.fill(x + 1, y + 1, x + GUI_WIDTH - 1, y + 3, 0xFF8E62B5);
        graphics.fill(x + 6, y + 5, x + GUI_WIDTH - 6, y + 20, SoulCageGui.PANEL);
        this.drawFitted(graphics, this.title, CONTENT_X, 9, 160, SoulCageGui.TEXT, mouseX, mouseY);
        this.renderStatus(graphics, mouseX, mouseY);

        SoulCageGui.panel(graphics, x + 6, y + 85, INVENTORY_PANEL_WIDTH, 64);
        SoulCageGui.panel(graphics, x + 6, y + 152, INVENTORY_PANEL_WIDTH, 85);
        SoulCageGui.panel(graphics, x + DETAILS_X, y + 23, DETAILS_WIDTH, 214);
        this.renderControls(graphics, mouseX, mouseY);
        this.renderInventoryPanels(graphics, mouseX, mouseY);
        this.renderTargetPanel(graphics, mouseX, mouseY);
    }

    private void renderStatus(GuiGraphics graphics, int mouseX, int mouseY) {
        SoulCageBlockEntity cage = this.menu.getBlockEntity();
        boolean active = this.menu.getDataValue(0) != 0;
        String status;
        int color = 0xFFF4C586;
        if (cage.isBannedTarget()) {
            status = "banned";
            color = 0xFFFFA1AA;
        } else if (active) {
            status = "status_working";
            color = 0xFF9BEAA5;
        } else if (!cage.isRunning()) {
            status = "status_stopped";
            color = SoulCageGui.MUTED;
        } else if (this.menu.getDataValue(9) == 0) {
            status = "no_target";
        } else if (this.menu.getDataValue(12) == 0) {
            status = "no_soul";
        } else if (this.menu.getDataValue(11) == 0) {
            status = "no_records";
        } else {
            status = "status_idle";
        }
        graphics.fill(this.leftPos + 183, this.topPos + 11, this.leftPos + 187, this.topPos + 15, color);
        this.drawFitted(graphics, message(status), 191, 9, 77, color, mouseX, mouseY);
    }

    private void renderControls(GuiGraphics graphics, int mouseX, int mouseY) {
        this.drawSlot(graphics, SoulCageMenu.SOUL_SLOT_X, SoulCageMenu.SOUL_SLOT_Y, 0xFF9472C2);
        this.drawSlot(graphics, SoulCageMenu.MOB_SLOT_X, SoulCageMenu.MOB_SLOT_Y, 0xFF57997C);
        this.drawFitted(graphics, message("slot_label.soul"), SoulCageMenu.SOUL_SLOT_X + 18, 67, 24,
                SoulCageGui.MUTED, mouseX, mouseY);
        this.drawFitted(graphics, message("slot_label.mob"), SoulCageMenu.MOB_SLOT_X + 18, 67, 24,
                SoulCageGui.MUTED, mouseX, mouseY);

        Component interval = message("interval_value", String.format(Locale.ROOT, "%.2f", this.menu.getDataValue(2) / 20.0));
        SoulCageGui.frame(graphics, this.leftPos + 118, this.topPos + 62, 36, 18, SoulCageGui.BORDER, SoulCageGui.RECESS);
        FormattedCharSequence value = SoulCageGui.fit(this.font, interval, 32);
        graphics.drawString(this.font, value, this.leftPos + 136 - this.font.width(value) / 2,
                this.topPos + 67, SoulCageGui.TEXT, false);
        if (SoulCageGui.contains(mouseX, mouseY, this.leftPos + 118, this.topPos + 62, 36, 18)) {
            this.clippedText = message("interval", interval);
        }
    }

    private void renderInventoryPanels(GuiGraphics graphics, int mouseX, int mouseY) {
        this.drawFitted(graphics, message("storage"), 10, 86, 160, SoulCageGui.ACCENT, mouseX, mouseY);
        this.drawFitted(graphics, this.playerInventoryTitle, 10, 154, 160, SoulCageGui.ACCENT, mouseX, mouseY);

        this.drawSlotGrid(graphics, SoulCageMenu.STORAGE_START_X, SoulCageMenu.STORAGE_START_Y,
                SoulCageMenu.STORAGE_COLUMNS, SoulCageMenu.STORAGE_ROWS);
        this.drawSlotGrid(graphics, SoulCageMenu.PLAYER_START_X, SoulCageMenu.PLAYER_START_Y, 9, 3);
        this.drawSlotGrid(graphics, SoulCageMenu.PLAYER_START_X, SoulCageMenu.HOTBAR_Y, 9, 1);
    }

    private void renderTargetPanel(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean hasMob = this.menu.getDataValue(9) != 0;
        int x = this.leftPos;
        int y = this.topPos;
        LivingEntity entity = this.getPreviewEntity();
        Component name = entity == null ? message("no_target") : entity.getType().getDescription();
        this.drawFitted(graphics, name, DETAIL_TEXT_X, 28, DETAIL_TEXT_WIDTH, SoulCageGui.TEXT, mouseX, mouseY);

        SoulCageGui.frame(graphics, x + DETAIL_TEXT_X, y + 39, DETAIL_TEXT_WIDTH, 61,
                SoulCageGui.BORDER, SoulCageGui.RECESS);
        if (entity != null) {
            float entitySize = Math.max(0.5F, Math.max(entity.getBbHeight(), entity.getBbWidth()));
            int entityScale = Mth.clamp((int) (45.0F / entitySize), 1, 36);
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    x + DETAIL_TEXT_X + 1, y + 40, x + DETAIL_TEXT_X + DETAIL_TEXT_WIDTH - 1, y + 99,
                    entityScale, 0.0F, mouseX, mouseY, entity);
        } else {
            graphics.drawCenteredString(this.font, NO_VALUE, x + DETAILS_X + DETAILS_WIDTH / 2,
                    y + 65, SoulCageGui.MUTED);
        }

        boolean boss = this.menu.getDataValue(5) != 0;
        this.drawStat(graphics, 105, "health", hasMob ? Component.literal(this.menu.getDataValue(3) + " / " + this.menu.getDataValue(4)) : NO_VALUE,
                SoulCageGui.TEXT, mouseX, mouseY);
        this.drawStat(graphics, 116, "attack", statValue(hasMob, this.menu.getDataValue(6) / 10.0, 1),
                SoulCageGui.TEXT, mouseX, mouseY);
        this.drawStat(graphics, 127, "armor", statValue(hasMob, this.menu.getDataValue(7), 0),
                SoulCageGui.TEXT, mouseX, mouseY);
        this.drawStat(graphics, 138, "toughness", statValue(hasMob, this.menu.getDataValue(8) / 10.0, 1),
                SoulCageGui.TEXT, mouseX, mouseY);
        this.drawStat(graphics, 149, "boss", hasMob ? Component.translatable(boss ? "gui.yes" : "gui.no") : NO_VALUE,
                boss ? 0xFFFFA1AA : SoulCageGui.TEXT, mouseX, mouseY);
        this.drawStat(graphics, 160, "soul", Component.literal(Integer.toString(this.menu.getDataValue(1))),
                SoulCageGui.ACCENT, mouseX, mouseY);

        graphics.fill(x + DETAIL_TEXT_X, y + 170, x + DETAIL_TEXT_X + DETAIL_TEXT_WIDTH, y + 171, SoulCageGui.BORDER);
        this.drawFitted(graphics, message("drops"), DETAIL_TEXT_X, 174, DETAIL_TEXT_WIDTH, SoulCageGui.ACCENT, mouseX, mouseY);
        List<ItemStack> drops = this.getVisibleDrops();
        if (drops.isEmpty()) {
            this.drawFitted(graphics, hasMob ? message("no_drop_preview") : NO_VALUE, DETAIL_TEXT_X, 191,
                    DETAIL_TEXT_WIDTH, SoulCageGui.MUTED, mouseX, mouseY);
        }
        for (int i = 0; i < drops.size(); i++) {
            int dropX = this.dropX(i);
            int dropY = this.dropY(i);
            SoulCageGui.frame(graphics, dropX - 1, dropY - 1, 18, 18, SoulCageGui.BORDER, SoulCageGui.RECESS);
            graphics.renderItem(drops.get(i), dropX, dropY);
        }
    }

    private void drawSlotGrid(GuiGraphics graphics, int startX, int startY, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                this.drawSlot(graphics, startX + col * SoulCageMenu.SLOT_SPACING,
                        startY + row * SoulCageMenu.SLOT_SPACING, SoulCageGui.BORDER);
            }
        }
    }

    private void drawSlot(GuiGraphics graphics, int x, int y, int border) {
        SoulCageGui.frame(graphics, this.leftPos + x - 1, this.topPos + y - 1, 18, 18, border, SoulCageGui.RECESS);
    }

    private void drawStat(GuiGraphics graphics, int y, String key, Component value, int color, int mouseX, int mouseY) {
        int valueWidth = Math.min(this.font.width(value), DETAIL_TEXT_WIDTH / 2 + 3);
        this.drawFitted(graphics, message(key), DETAIL_TEXT_X, y, DETAIL_TEXT_WIDTH - valueWidth - 4,
                SoulCageGui.MUTED, mouseX, mouseY);
        FormattedCharSequence visible = SoulCageGui.fit(this.font, value, valueWidth);
        this.drawFitted(graphics, value, DETAIL_TEXT_X + DETAIL_TEXT_WIDTH - this.font.width(visible), y,
                valueWidth, color, mouseX, mouseY);
    }

    private static Component statValue(boolean hasMob, double value, int decimalPlaces) {
        if (!hasMob) {
            return NO_VALUE;
        }
        return Component.literal(decimalPlaces == 0 ? Integer.toString((int) value)
                : String.format(Locale.ROOT, "%.1f", value));
    }

    private void drawFitted(GuiGraphics graphics, Component text, int x, int y, int width, int color, int mouseX, int mouseY) {
        graphics.drawString(this.font, SoulCageGui.fit(this.font, text, width), this.leftPos + x, this.topPos + y, color, false);
        if (this.font.width(text) > width
                && SoulCageGui.contains(mouseX - this.leftPos, mouseY - this.topPos, x, y, width, this.font.lineHeight)) {
            this.clippedText = text;
        }
    }

    private List<ItemStack> getVisibleDrops() {
        if (!this.showDropPreview) {
            return List.of();
        }
        List<ItemStack> drops = this.menu.getBlockEntity().getPreviewDrops();
        return drops.subList(0, Math.min(drops.size(), DROPS_COLUMNS * DROPS_ROWS));
    }

    private int dropX(int index) {
        return this.leftPos + DETAIL_TEXT_X + 2 + index % DROPS_COLUMNS * DROP_SPACING;
    }

    private int dropY(int index) {
        return this.topPos + DROPS_Y + index / DROPS_COLUMNS * 18;
    }

    private void renderDropTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<ItemStack> drops = this.getVisibleDrops();
        for (int i = 0; i < drops.size(); i++) {
            if (SoulCageGui.contains(mouseX, mouseY, this.dropX(i), this.dropY(i), 16, 16)) {
                graphics.renderTooltip(this.font, drops.get(i), mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Labels are drawn with their respective panels in renderBg.
    }

    static Component message(String key, Object... args) {
        return Component.translatable("goetydelight.soul_cage." + key, args);
    }

    private LivingEntity getPreviewEntity() {
        String mobId = this.menu.getBlockEntity().getMobId();
        if (mobId == null) {
            this.previewMobId = null;
            this.previewEntity = null;
            return null;
        }
        if (!mobId.equals(this.previewMobId)) {
            this.previewMobId = mobId;
            this.previewEntity = null;
            ResourceLocation id = ResourceLocation.tryParse(mobId);
            EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.get(id);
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
