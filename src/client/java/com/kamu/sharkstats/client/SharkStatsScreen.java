package com.kamu.sharkstats.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SharkStatsScreen extends Screen {

    private static final int BG_SCREEN    = 0xCC0B1E2D;
    private static final int BG_PANEL     = 0xE60B1E2D;
    private static final int BG_HEADER    = 0xF206121C;
    private static final int BORDER_COLOR = 0xCC3FD0C9;
    private static final int ACCENT_CYAN  = 0xFF3FD0C9;
    private static final int TEXT_MAIN    = 0xFFE6F1F5;

    private int panelW, panelH, panelX, panelY;

    public SharkStatsScreen() {
        super(Text.literal("🦈 Shark Stats Panel"));
    }

    @Override
    protected void init() {
        panelW = (int) (this.width * 0.7);
        panelH = (int) (this.height * 0.7);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, BG_SCREEN);

        context.fill(panelX + 4, panelY + 4,
            panelX + panelW + 4, panelY + panelH + 4, 0x66000000);

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG_PANEL);

        int headerH = 28;
        context.fill(panelX, panelY, panelX + panelW, panelY + headerH, BG_HEADER);

        context.drawBorder(panelX, panelY, panelW, panelH, BORDER_COLOR);

        context.drawTextWithShadow(this.textRenderer,
            "🦈 SHARK STATS PANEL",
            panelX + 10, panelY + 9, ACCENT_CYAN);

        int xBtnX = panelX + panelW - 22;
        int xBtnY = panelY + 6;
        boolean hoverX = mouseX >= xBtnX && mouseX <= xBtnX + 16
                      && mouseY >= xBtnY && mouseY <= xBtnY + 16;
        context.fill(xBtnX, xBtnY, xBtnX + 16, xBtnY + 16,
            hoverX ? 0xFFC0392B : 0x00000000);
        context.drawTextWithShadow(this.textRenderer, "X",
            xBtnX + 5, xBtnY + 4, TEXT_MAIN);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int xBtnX = panelX + panelW - 22;
        int xBtnY = panelY + 6;
        if (mouseX >= xBtnX && mouseX <= xBtnX + 16
            && mouseY >= xBtnY && mouseY <= xBtnY + 16) {
            this.close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
