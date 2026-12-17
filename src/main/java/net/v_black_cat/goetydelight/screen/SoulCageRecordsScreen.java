package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 最近一次攻击的浮层：只展示最后一条记录，关闭后回到主界面。
 */
public class SoulCageRecordsScreen extends Screen {
    private final Screen parent;
    @Nullable
    private final SoulCageBlockEntity.AttackRecord record;

    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 150;

    public SoulCageRecordsScreen(Screen parent, @Nullable SoulCageBlockEntity.AttackRecord record) {
        super(Component.translatable("goetydelight.soul_cage.records.title"));
        this.parent = parent;
        this.record = record;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(left + PANEL_WIDTH - 68, top + PANEL_HEIGHT - 26, 60, 18)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE014101C);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFF6A4888);
        graphics.drawString(this.font, this.title, left + 10, top + 10, 0xD8C8F0, false);

        if (this.record == null) {
            graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.empty"),
                    left + 10, top + 30, 0x8A7C9A, false);
        } else {
            String type = this.record.player
                    ? Component.translatable("goetydelight.soul_cage.records.player").getString()
                    : Component.translatable("goetydelight.soul_cage.records.mob").getString();
            int y = top + 30;
            graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.attacker",
                    this.record.attackerName, type), left + 10, y, 0xE0D8EC, false);
            y += 14;
            graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.damage",
                    String.format("%.1f", this.record.damage)), left + 10, y, 0xE0D8EC, false);
            y += 14;
            if (!this.record.weapon.isEmpty()) {
                graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.weapon",
                        this.record.weapon.getHoverName()), left + 10, y, 0xE0D8EC, false);
                y += 14;
            }
            if (!this.record.effects.isEmpty()) {
                graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.effects",
                        String.join(", ", this.record.effects)), left + 10, y, 0x9A8CAC, false);
                y += 14;
            }
            graphics.drawString(this.font, Component.translatable("goetydelight.soul_cage.records.type",
                    this.record.attackerType.toString()), left + 10, y, 0x9A8CAC, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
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
