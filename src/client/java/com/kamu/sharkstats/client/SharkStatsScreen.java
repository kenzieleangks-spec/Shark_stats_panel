package com.kamu.sharkstats.client;

import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import org.joml.Quaternionf;

public class SharkStatsScreen extends Screen {

    private static final int BG_SCREEN    = 0xCC0B1E2D;
    private static final int BG_PANEL     = 0xE60B1E2D;
    private static final int BG_HEADER    = 0xF206121C;
    private static final int BORDER_COLOR = 0xCC3FD0C9;
    private static final int ACCENT_CYAN  = 0xFF3FD0C9;
    private static final int TEXT_MAIN    = 0xFFE6F1F5;
    private static final int TEXT_DIM     = 0xFF7A9BA8;
    private static final int BAR_BG       = 0xFF06121C;

    private int panelW, panelH, panelX, panelY;
    private float playerYaw = 180f;
    private boolean dragging = false;
    private double lastMouseX = 0;

    public SharkStatsScreen() {
        super(Text.literal("🦈 Shark Stats Panel"));
    }

    @Override
    protected void init() {
        panelW = (int) (this.width * 0.78);
        panelH = (int) (this.height * 0.78);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Background gelap
        context.fill(0, 0, this.width, this.height, BG_SCREEN);

        // Bayangan & Panel
        context.fill(panelX + 4, panelY + 4, panelX + panelW + 4, panelY + panelH + 4, 0x66000000);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG_PANEL);

        // Header
        int headerH = 28;
        context.fill(panelX, panelY, panelX + panelW, panelY + headerH, BG_HEADER);

        // Border manual
        drawBorder(context, panelX, panelY, panelW, panelH, BORDER_COLOR);

        // Judul
        context.drawTextWithShadow(this.textRenderer, "🦈 SHARK STATS PANEL", panelX + 10, panelY + 9, ACCENT_CYAN);

        // Tombol X
        int xBtnX = panelX + panelW - 22;
        int xBtnY = panelY + 6;
        boolean hoverX = mouseX >= xBtnX && mouseX <= xBtnX + 16 && mouseY >= xBtnY && mouseY <= xBtnY + 16;
        context.fill(xBtnX, xBtnY, xBtnX + 16, xBtnY + 16, hoverX ? 0xFFC0392B : 0x00000000);
        context.drawTextWithShadow(this.textRenderer, "X", xBtnX + 5, xBtnY + 4, TEXT_MAIN);

        if (this.client != null && this.client.player != null) {
            ClientPlayerEntity player = this.client.player;

            // Layout kolom
            int leftBoxX = panelX + 14;
            int leftBoxY = panelY + headerH + 12;
            int leftBoxW = (int) (panelW * 0.42);
            int leftBoxH = panelH - headerH - 26;

            // Kotak kiri
            context.fill(leftBoxX, leftBoxY, leftBoxX + leftBoxW, leftBoxY + leftBoxH, 0x8006121C);
            drawBorder(context, leftBoxX, leftBoxY, leftBoxW, leftBoxH, 0x553FD0C9);

            // === RENDER 3D PLAYER ===
            int centerX = leftBoxX + leftBoxW / 2;
            int centerY = leftBoxY + (int) (leftBoxH * 0.75);
            int scale = (int) (leftBoxH * 0.65);

            context.enableScissor(leftBoxX, leftBoxY, leftBoxX + leftBoxW, leftBoxY + leftBoxH);

            EntityRenderDispatcher dispatcher = this.client.getEntityRenderDispatcher();
            VertexConsumerProvider.Immediate immediate = this.client.getBufferBuilders().getEntityVertexConsumers();

            MatrixStack matrices = context.getMatrices();
            matrices.push();
            matrices.translate(centerX, centerY, 50.0);
            matrices.scale(scale, scale, -scale);
            matrices.multiply(new Quaternionf().rotateY((float) Math.toRadians(playerYaw)));

            dispatcher.render(player, 0, 0, 0, 0, 1.0f, matrices, immediate, 0xF000F0);
            immediate.draw();

            matrices.pop();
            context.disableScissor();

            context.drawTextWithShadow(this.textRenderer, "Drag untuk memutar", leftBoxX + 6, leftBoxY + leftBoxH - 12, TEXT_DIM);

            // === KOLOM KANAN ===
            int rightX = leftBoxX + leftBoxW + 16;
            int rightY = leftBoxY + 4;

            context.drawTextWithShadow(this.textRenderer, "Nama: " + player.getName().getString(), rightX, rightY, TEXT_MAIN);
            context.drawTextWithShadow(this.textRenderer, "Level: " + player.experienceLevel, rightX, rightY + 14, ACCENT_CYAN);

            // HP Bar
            int barY = rightY + 34;
            context.drawTextWithShadow(this.textRenderer, "HP", rightX, barY, TEXT_DIM);
            drawBar(context, rightX + 40, barY - 2, 90, 8, player.getHealth() / player.getMaxHealth(), 0xFF3FD0C9);
            context.drawTextWithShadow(this.textRenderer, (int) player.getHealth() + "/" + (int) player.getMaxHealth(), rightX + 136, barY, TEXT_MAIN);

            // Armor Bar
            barY += 16;
            context.drawTextWithShadow(this.textRenderer, "Armor", rightX, barY, TEXT_DIM);
            drawBar(context, rightX + 40, barY - 2, 90, 8, Math.min(player.getArmor(), 20) / 20.0f, 0xFFA8B8C8);
            context.drawTextWithShadow(this.textRenderer, String.valueOf(player.getArmor()), rightX + 136, barY, TEXT_MAIN);

            // Statistik
            int statY = barY + 26;
            context.fill(rightX, statY - 6, panelX + panelW - 16, statY - 5, 0x44FFFFFF);

            int minedStone = player.getStatHandler().getStat(Stats.MINED.getOrCreateStat(Blocks.STONE));
            int killedZombie = player.getStatHandler().getStat(Stats.KILLED.getOrCreateStat(EntityType.ZOMBIE));
            int craftedPlanks = player.getStatHandler().getStat(Stats.CRAFTED.getOrCreateStat(Items.OAK_PLANKS));
            int usedSword = player.getStatHandler().getStat(Stats.USED.getOrCreateStat(Items.STONE_SWORD));
            int deaths = player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.DEATHS));

            context.drawTextWithShadow(this.textRenderer, "Batu ditambang: " + minedStone, rightX, statY, TEXT_MAIN);
            context.drawTextWithShadow(this.textRenderer, "Zombie dibunuh: " + killedZombie, rightX, statY + 14, TEXT_MAIN);
            context.drawTextWithShadow(this.textRenderer, "Papan di-craft: " + craftedPlanks, rightX, statY + 28, TEXT_MAIN);
            context.drawTextWithShadow(this.textRenderer, "Pedang batu dipakai: " + usedSword, rightX, statY + 42, TEXT_MAIN);
            context.drawTextWithShadow(this.textRenderer, "Kematian: " + deaths, rightX, statY + 56, TEXT_MAIN);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawBar(DrawContext context, int x, int y, int width, int height, float progress, int color) {
        context.fill(x, y, x + width, y + height, BAR_BG);
        int fillWidth = (int) (width * Math.max(0, Math.min(1, progress)));
        context.fill(x, y, x + fillWidth, y + height, color);
    }

    private void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int xBtnX = panelX + panelW - 22;
        int xBtnY = panelY + 6;
        if (mouseX >= xBtnX && mouseX <= xBtnX + 16 && mouseY >= xBtnY && mouseY <= xBtnY + 16) {
            this.close();
            return true;
        }

        int leftBoxX = panelX + 14;
        int leftBoxY = panelY + 40;
        int leftBoxW = (int) (panelW * 0.42);
        int leftBoxH = panelH - 54;
        if (mouseX >= leftBoxX && mouseX <= leftBoxX + leftBoxW && mouseY >= leftBoxY && mouseY <= leftBoxY + leftBoxH) {
            dragging = true;
            lastMouseX = mouseX;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            playerYaw += (float) (mouseX - lastMouseX) * 1.5f;
            lastMouseX = mouseX;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
                                   }
