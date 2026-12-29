package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.InputType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.screen.SoulCageGui.CageButton;

import java.util.List;
import java.util.Locale;

public class SoulCageRecordsScreen extends Screen {
    private static final int MAX_PANEL_WIDTH = 300;
    private static final int MAX_PANEL_HEIGHT = 220;
    private static final int PADDING = 10;
    private static final int LIST_TOP = 42;
    private static final int LIST_BOTTOM_MARGIN = 30;
    private static final int LIST_FRAME_INSET = 1;
    private static final int ROW_HEIGHT = 24;
    private static final int ATTACKER_OFFSET = 28;
    private static final int DAMAGE_INSET = 7;
    private static final Component NO_VALUE = Component.literal("—");

    private final Screen parent;
    private final List<SoulCageBlockEntity.AttackRecord> records;
    private AttackList attackList;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;

    public SoulCageRecordsScreen(Screen parent, List<SoulCageBlockEntity.AttackRecord> records) {
        super(SoulCageScreen.message("records.title"));
        this.parent = parent;
        this.records = List.copyOf(records);
    }

    @Override
    protected void init() {
        this.setFocused(null);
        this.setDragging(false);
        this.panelWidth = Math.min(MAX_PANEL_WIDTH, this.width - 2 * PADDING);
        this.panelHeight = Math.min(MAX_PANEL_HEIGHT, this.height - 2 * PADDING);
        this.left = (this.width - this.panelWidth) / 2;
        this.top = (this.height - this.panelHeight) / 2;

        if (!this.records.isEmpty()) {
            double scrollAmount = this.attackList == null ? 0.0 : this.attackList.getScrollAmount();
            this.attackList = this.addRenderableWidget(new AttackList());
            this.attackList.setScrollAmount(scrollAmount);
        }
        this.addRenderableWidget(new CageButton(this.left + this.panelWidth - PADDING - 64,
                this.top + this.panelHeight - 24, 64, 17, Component.translatable("gui.done"),
                button -> this.onClose(), true));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int right = this.left + this.panelWidth - PADDING;
        int contentLeft = this.left + PADDING;
        SoulCageGui.panel(graphics, this.left, this.top, this.panelWidth, this.panelHeight);
        graphics.fill(this.left + 1, this.top + 1, this.left + this.panelWidth - 1, this.top + 3, 0xFF8E62B5);

        Component count = SoulCageScreen.message("records.total", this.records.size());
        int countX = right - this.font.width(count);
        graphics.drawString(this.font, SoulCageGui.fit(this.font, this.title, countX - contentLeft - 8),
                contentLeft, this.top + 10, SoulCageGui.ACCENT, false);
        graphics.drawString(this.font, count, countX, this.top + 10, SoulCageGui.MUTED, false);

        int listHeight = this.panelHeight - LIST_TOP - LIST_BOTTOM_MARGIN;
        SoulCageGui.frame(graphics, contentLeft, this.top + LIST_TOP, right - contentLeft, listHeight,
                SoulCageGui.BORDER, SoulCageGui.RECESS);
        if (this.attackList == null) {
            graphics.drawCenteredString(this.font, SoulCageScreen.message("records.empty"),
                    this.left + this.panelWidth / 2, this.top + LIST_TOP + (listHeight - this.font.lineHeight) / 2,
                    SoulCageGui.MUTED);
            return;
        }

        int headingY = this.top + LIST_TOP - 12;
        int damageRight = this.attackList.getRowRight() - DAMAGE_INSET;
        Component damageHeading = SoulCageScreen.message("records.label.damage");
        int damageX = damageRight - this.font.width(damageHeading);
        int attackerX = this.attackList.getRowLeft() + ATTACKER_OFFSET;
        graphics.drawString(this.font, SoulCageGui.fit(this.font, SoulCageScreen.message("records.label.attacker"),
                        damageX - attackerX - 8), attackerX, headingY, SoulCageGui.MUTED, false);
        graphics.drawString(this.font, damageHeading, damageX, headingY, SoulCageGui.MUTED, false);

        graphics.drawString(this.font, SoulCageGui.fit(this.font, SoulCageScreen.message("records.hint"),
                        this.panelWidth - 2 * PADDING - 72),
                contentLeft, this.top + this.panelHeight - 20, SoulCageGui.MUTED, false);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        this.minecraft.setLastInputType(InputType.MOUSE);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class AttackList extends ObjectSelectionList<AttackEntry> {
        AttackList() {
            super(SoulCageRecordsScreen.this.minecraft, panelWidth - 2 * (PADDING + LIST_FRAME_INSET),
                    panelHeight - LIST_TOP - LIST_BOTTOM_MARGIN - 2 * LIST_FRAME_INSET,
                    top + LIST_TOP + LIST_FRAME_INSET, ROW_HEIGHT);
            this.setX(left + PADDING + LIST_FRAME_INSET);
            for (SoulCageBlockEntity.AttackRecord record : records) {
                this.addEntry(new AttackEntry(record));
            }
        }

        @Override
        public int getRowWidth() {
            return this.getWidth() - 20;
        }

        @Override
        public int getRowLeft() {
            return this.getX() + this.getWidth() / 2 - this.getRowWidth() / 2;
        }

        @Override
        protected int getScrollbarPosition() {
            return this.getRight() - 8;
        }

        @Override
        protected void renderListBackground(GuiGraphics graphics) {
        }

        @Override
        protected void renderListSeparators(GuiGraphics graphics) {
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY) {
            return mouseX >= this.getX() && mouseX < this.getRight()
                    && mouseY >= this.getY() && mouseY < this.getBottom();
        }

        @Override
        protected void renderSelection(GuiGraphics graphics, int top, int width, int height, int outer, int inner) {
            if (this.isFocused() && this.minecraft.getLastInputType().isKeyboard()) {
                super.renderSelection(graphics, top, width, height, SoulCageGui.ACCENT, SoulCageGui.RECESS);
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
            this.minecraft.setLastInputType(InputType.MOUSE);
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        @Override
        protected void renderDecorations(GuiGraphics graphics, int mouseX, int mouseY) {
            int tooltipWidth = Math.min(224, SoulCageRecordsScreen.this.width - 24);
            AttackEntry focused = this.getFocused();
            if (focused != null && this.minecraft.getLastInputType().isKeyboard()) {
                int rowTop = this.getRowTop(this.children().indexOf(focused));
                int visibleTop = Math.max(rowTop, this.getY());
                int visibleBottom = Math.min(rowTop + ROW_HEIGHT - 4, this.getBottom());
                if (visibleBottom > visibleTop) {
                    ScreenRectangle row = new ScreenRectangle(this.getRowLeft(), visibleTop,
                            this.getRowWidth(), visibleBottom - visibleTop);
                    setTooltipForNextRenderPass(font.split(focused.details, tooltipWidth),
                            new BelowOrAboveWidgetTooltipPositioner(row), true);
                    return;
                }
            }

            AttackEntry hovered = this.getHovered();
            if (hovered != null && this.isOverRow(mouseX, mouseY, this.getRowTop(this.children().indexOf(hovered)))) {
                setTooltipForNextRenderPass(font.split(hovered.details, tooltipWidth));
            }
        }

        private boolean isOverRow(int mouseX, int mouseY, int rowTop) {
            return mouseY < this.getBottom()
                    && SoulCageGui.contains(mouseX, mouseY, this.getRowLeft(), rowTop, this.getRowWidth(), ROW_HEIGHT - 4);
        }
    }

    private class AttackEntry extends ObjectSelectionList.Entry<AttackEntry> {
        private final SoulCageBlockEntity.AttackRecord record;
        private final Component attacker;
        private final Component damage;
        private final Component details;

        AttackEntry(SoulCageBlockEntity.AttackRecord record) {
            this.record = record;
            this.attacker = Component.literal(record.attackerName);
            this.damage = Component.literal(String.format(Locale.ROOT, "%.1f", record.damage));
            Component kind = SoulCageScreen.message(record.player ? "records.player" : "records.mob");
            this.details = CommonComponents.joinLines(
                    SoulCageScreen.message("records.attacker", this.attacker, kind),
                    SoulCageScreen.message("records.damage", this.damage),
                    SoulCageScreen.message("records.weapon", record.weapon.isEmpty() ? NO_VALUE : record.weapon.getHoverName()),
                    SoulCageScreen.message("records.effects", record.effects.isEmpty() ? NO_VALUE
                            : Component.literal(String.join(", ", record.effects))),
                    SoulCageScreen.message("records.type", record.attackerType.toString()));
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovering, float partialTick) {
            boolean highlighted = hovering && attackList.isOverRow(mouseX, mouseY, top);
            graphics.fill(left, top, left + width, top + height, highlighted ? 0xFF4B365F
                    : index % 2 == 0 ? 0xFF261D30 : 0xFF2D2239);

            int textY = top + (height - font.lineHeight) / 2;
            int iconX = left + 6;
            if (this.record.weapon.isEmpty()) {
                graphics.drawString(font, NO_VALUE, iconX + (16 - font.width(NO_VALUE)) / 2,
                        textY, SoulCageGui.MUTED, false);
            } else {
                graphics.renderItem(this.record.weapon, iconX, top + (height - 16) / 2);
            }

            int attackerX = left + ATTACKER_OFFSET;
            int damageX = left + width - DAMAGE_INSET - font.width(this.damage);
            graphics.drawString(font, SoulCageGui.fit(font, this.attacker, damageX - attackerX - 8),
                    attackerX, textY, SoulCageGui.TEXT, false);
            graphics.drawString(font, this.damage, damageX, textY, SoulCageGui.ACCENT, false);
        }

        @Override
        public Component getNarration() {
            return this.details;
        }
    }
}
