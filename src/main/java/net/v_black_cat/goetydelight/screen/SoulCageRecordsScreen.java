package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.screen.SoulCageGui.CageButton;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Locale;

public class SoulCageRecordsScreen extends Screen {
    private static final int PANEL_WIDTH = 258;
    private static final int PANEL_HEIGHT = 138;
    private static final Component NO_VALUE = Component.literal("—");

    private final Screen parent;
    private final List<SoulCageBlockEntity.AttackRecord> records;
    private int page;
    private CageButton previous;
    private CageButton next;
    private int left;
    private int top;
    private Component clippedText;

    public SoulCageRecordsScreen(Screen parent, List<SoulCageBlockEntity.AttackRecord> records) {
        super(SoulCageScreen.message("records.title"));
        this.parent = parent;
        this.records = List.copyOf(records);
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        if (this.records.size() > 1) {
            int buttonY = this.top + PANEL_HEIGHT - 24;
            this.previous = this.addRenderableWidget(new CageButton(this.left + 10, buttonY,
                    20, 17, Component.literal("<"), button -> this.changePage(-1), false));
            this.next = this.addRenderableWidget(new CageButton(this.left + 142, buttonY,
                    20, 17, Component.literal(">"), button -> this.changePage(1), false));
            this.changePage(0);
        }
        this.addRenderableWidget(new CageButton(this.left + PANEL_WIDTH - 74, this.top + PANEL_HEIGHT - 24,
                64, 17, Component.translatable("gui.done"), button -> this.onClose(), true));
    }

    private void changePage(int offset) {
        this.page = Mth.clamp(this.page + offset, 0, this.records.size() - 1);
        this.previous.active = this.page > 0;
        this.next.active = this.page < this.records.size() - 1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.clippedText = null;
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.clippedText != null) {
            SoulCageGui.renderTextTooltip(graphics, this.font, this.clippedText, mouseX, mouseY);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        SoulCageGui.panel(graphics, this.left, this.top, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.fill(this.left + 1, this.top + 1, this.left + PANEL_WIDTH - 1, this.top + 3, 0xFF8E62B5);
        graphics.drawString(this.font, SoulCageGui.fit(this.font, this.title, PANEL_WIDTH - 20),
                this.left + 10, this.top + 10, SoulCageGui.ACCENT, false);

        if (this.records.isEmpty()) {
            graphics.drawCenteredString(this.font, SoulCageScreen.message("records.empty"),
                    this.left + PANEL_WIDTH / 2, this.top + 64, SoulCageGui.MUTED);
        } else {
            SoulCageBlockEntity.AttackRecord record = this.records.get(this.page);
            Component kind = SoulCageScreen.message(record.player ? "records.player" : "records.mob");
            Component attacker = Component.literal(record.attackerName).append(" / ").append(kind);
            this.drawRow(graphics, 0, "attacker", attacker, mouseX, mouseY);
            this.drawRow(graphics, 1, "damage", Component.literal(String.format(Locale.ROOT, "%.1f", record.damage)),
                    mouseX, mouseY);
            this.drawRow(graphics, 2, "weapon", record.weapon.isEmpty() ? NO_VALUE : record.weapon.getHoverName(),
                    mouseX, mouseY);
            this.drawRow(graphics, 3, "effects", record.effects.isEmpty() ? NO_VALUE
                    : Component.literal(String.join(", ", record.effects)), mouseX, mouseY);
            this.drawRow(graphics, 4, "type", Component.literal(record.attackerType.toString()), mouseX, mouseY);
            if (this.records.size() > 1) {
                graphics.drawCenteredString(this.font, Component.literal((this.page + 1) + " / " + this.records.size()),
                        this.left + 86, this.top + PANEL_HEIGHT - 19, SoulCageGui.MUTED);
            }
        }
    }

    private void drawRow(GuiGraphics graphics, int row, String key, Component value, int mouseX, int mouseY) {
        int x = this.left + 10;
        int y = this.top + 26 + row * 16;
        graphics.fill(x, y, x + PANEL_WIDTH - 20, y + 15, row % 2 == 0 ? SoulCageGui.RECESS : 0xFF291F35);
        this.drawCell(graphics, SoulCageScreen.message("records.label." + key), x + 5, y + 3, 60,
                SoulCageGui.MUTED, mouseX, mouseY);
        this.drawCell(graphics, value, x + 70, y + 3, PANEL_WIDTH - 95, SoulCageGui.TEXT, mouseX, mouseY);
    }

    private void drawCell(GuiGraphics graphics, Component text, int x, int y, int width, int color, int mouseX, int mouseY) {
        graphics.drawString(this.font, SoulCageGui.fit(this.font, text, width), x, y, color, false);
        if (this.font.width(text) > width && SoulCageGui.contains(mouseX, mouseY, x, y, width, this.font.lineHeight)) {
            this.clippedText = text;
        }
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
}
