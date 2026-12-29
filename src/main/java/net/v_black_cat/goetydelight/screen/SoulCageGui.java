package net.v_black_cat.goetydelight.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

final class SoulCageGui {
    static final int TEXT = 0xFFF2E9FA;
    static final int MUTED = 0xFFC0AECE;
    static final int ACCENT = 0xFFE0B8FF;
    static final int BORDER = 0xFF544267;
    static final int PANEL = 0xFF21192A;
    static final int RECESS = 0xFF15101D;
    private static final Component ELLIPSIS = Component.literal("…");

    private SoulCageGui() {
    }

    static void frame(GuiGraphics graphics, int x, int y, int width, int height, int border, int fill) {
        graphics.fill(x, y, x + width, y + height, border);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
    }

    static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        frame(graphics, x, y, width, height, BORDER, PANEL);
    }

    static FormattedCharSequence fit(Font font, Component text, int width) {
        if (font.width(text) <= width) {
            return text.getVisualOrderText();
        }
        int textWidth = width - font.width(ELLIPSIS);
        if (textWidth <= 0) {
            return FormattedCharSequence.EMPTY;
        }
        return Language.getInstance().getVisualOrder(
                FormattedText.composite(font.substrByWidth(text, textWidth), ELLIPSIS));
    }

    static boolean contains(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    static void renderTextTooltip(GuiGraphics graphics, Font font, Component text, int mouseX, int mouseY) {
        graphics.renderTooltip(font, font.split(text, 180), mouseX, mouseY);
    }

    static final class CageButton extends Button {
        private final boolean primary;

        CageButton(int x, int y, int width, int height, Component message, OnPress onPress, boolean primary) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.primary = primary;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean highlighted = this.active && this.isHoveredOrFocused();
            int border = highlighted ? ACCENT : this.primary && this.active ? 0xFF9264BA : BORDER;
            int fill = !this.active ? RECESS : highlighted ? 0xFF62457E : this.primary ? 0xFF503369 : 0xFF352743;
            frame(graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(), border, fill);
            this.renderString(graphics, Minecraft.getInstance().font, this.active ? TEXT : MUTED);
        }
    }
}
