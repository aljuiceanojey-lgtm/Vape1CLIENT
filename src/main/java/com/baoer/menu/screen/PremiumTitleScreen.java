package com.baoer.menu.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PremiumTitleScreen extends Screen {

    private final List<FloatingParticle> particles = new ArrayList<>();
    private float animTime = 0.0f;

    public PremiumTitleScreen() {
        super(Text.literal("宝儿1''"));
    }

    @Override
    protected void init() {
        super.init();

        if (particles.isEmpty()) {
            Random random = new Random();
            for (int i = 0; i < 45; i++) {
                particles.add(new FloatingParticle(
                        random.nextFloat(),
                        random.nextFloat(),
                        0.008f + random.nextFloat() * 0.018f,
                        (random.nextFloat() - 0.5f) * 0.008f,
                        1 + random.nextInt(3),
                        0.25f + random.nextFloat() * 0.55f
                ));
            }
        }

        int buttonWidth = 210;
        int buttonHeight = 24;
        int centerX = this.width / 2 - buttonWidth / 2;
        int startY = this.height / 2 - 18;
        int spacing = 30;

        this.addDrawableChild(new PremiumButton(
                centerX, startY, buttonWidth, buttonHeight,
                Text.literal("Singleplayer"),
                btn -> {
                    if (this.client != null) {
                        this.client.setScreen(new SelectWorldScreen(this));
                    }
                }
        ));

        this.addDrawableChild(new PremiumButton(
                centerX, startY + spacing, buttonWidth, buttonHeight,
                Text.literal("Multiplayer"),
                btn -> {
                    if (this.client != null) {
                        this.client.setScreen(new MultiplayerScreen(this));
                    }
                }
        ));

        this.addDrawableChild(new PremiumButton(
                centerX, startY + spacing * 2, (buttonWidth - 6) / 2, buttonHeight,
                Text.literal("Options"),
                btn -> {
                    if (this.client != null) {
                        this.client.setScreen(new OptionsScreen(this, this.client.options));
                    }
                }
        ));

        this.addDrawableChild(new PremiumButton(
                centerX + (buttonWidth + 6) / 2, startY + spacing * 2, (buttonWidth - 6) / 2, buttonHeight,
                Text.literal("Quit"),
                btn -> {
                    if (this.client != null) {
                        this.client.scheduleStop();
                    }
                }
        ));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        animTime += delta * 0.03f;

        // 1. Moving panorama background
        this.renderPanoramaBackground(context, delta);

        // 2. Blur behind the menu
        this.applyBlur(context);

        // 3. Dark gradient tint
        context.fillGradient(0, 0, this.width, this.height, 0x77090B14, 0xAA140E24);

        // 4. Moving particles
        renderParticles(context, delta);

        // 5. Frosted glass card
        int cardWidth = 260;
        int cardHeight = 205;
        int cardX = this.width / 2 - cardWidth / 2;
        int cardY = this.height / 2 - 95;

        context.fill(cardX, cardY, cardX + cardWidth, cardY + cardHeight, 0x8810131F);
        drawBorder(context, cardX, cardY, cardWidth, cardHeight, 0x55FFFFFF);

        float pulse = (MathHelper.sin(animTime) + 1.0f) * 0.5f;
        int accentLeft = lerpColor(0xFF6C63FF, 0xFFE066FF, pulse);
        int accentRight = lerpColor(0xFF00D4FF, 0xFF6C63FF, pulse);
        context.fillGradient(cardX, cardY, cardX + cardWidth, cardY + 2, accentLeft, accentRight);

        // 6. Title: "宝儿1''" + PREMIUM badge
        context.getMatrices().pushMatrix();
        float titleScale = 2.1f;
        context.getMatrices().scale(titleScale, titleScale);
        int scaledCenterX = (int) ((this.width / 2.0f) / titleScale);
        int scaledTitleY = (int) ((cardY + 20) / titleScale);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("宝儿1''"), scaledCenterX, scaledTitleY, 0xFFFFFFFF);
        context.getMatrices().popMatrix();

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("★  P R E M I U M  ★"),
                this.width / 2,
                cardY + 50,
                0xFFB8C0FF
        );

        super.render(context, mouseX, mouseY, delta);

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("宝儿1'' Client • Fabric 1.21.11"),
                8,
                this.height - 14,
                0x88FFFFFF
        );
    }

    private void renderParticles(DrawContext context, float delta) {
        float step = delta * 0.05f;
        for (FloatingParticle p : particles) {
            p.y -= p.speedY * step;
            p.x += p.speedX * step;

            if (p.y < -0.05f) p.y = 1.05f;
            if (p.x < -0.05f) p.x = 1.05f;
            if (p.x > 1.05f) p.x = -0.05f;

            int px = (int) (p.x * this.width);
            int py = (int) (p.y * this.height);
            int alpha = (int) (p.alpha * 180) << 24;
            context.fill(px, py, px + p.size, py + p.size, alpha | 0x00A5B4FC);
        }
    }

    private static void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static int lerpColor(int c1, int c2, float t) {
        int a = (int) MathHelper.lerp(t, (c1 >> 24) & 0xFF, (c2 >> 24) & 0xFF);
        int r = (int) MathHelper.lerp(t, (c1 >> 16) & 0xFF, (c2 >> 16) & 0xFF);
        int g = (int) MathHelper.lerp(t, (c1 >> 8) & 0xFF, (c2 >> 8) & 0xFF);
        int b = (int) MathHelper.lerp(t, c1 & 0xFF, c2 & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static class FloatingParticle {
        float x, y, speedY, speedX, alpha;
        int size;

        FloatingParticle(float x, float y, float speedY, float speedX, int size, float alpha) {
            this.x = x;
            this.y = y;
            this.speedY = speedY;
            this.speedX = speedX;
            this.size = size;
            this.alpha = alpha;
        }
    }

    private static class PremiumButton extends ButtonWidget {
        private float hoverProgress = 0.0f;

        public PremiumButton(int x, int y, int width, int height, Text message, PressAction onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            float target = this.isHovered() ? 1.0f : 0.0f;
            hoverProgress = MathHelper.lerp(Math.min(1.0f, delta * 0.25f), hoverProgress, target);

            int bgColor = lerpColor(0x661C2033, 0xAA3A3F6E, hoverProgress);
            int borderColor = lerpColor(0x44FFFFFF, 0xCC9FA8FF, hoverProgress);
            int textColor = lerpColor(0xFFD0D6F9, 0xFFFFFFFF, hoverProgress);

            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();

            context.fill(x, y, x + w, y + h, bgColor);
            drawBorder(context, x, y, w, h, borderColor);

            if (hoverProgress > 0.02f) {
                int barAlpha = (int) (hoverProgress * 255) << 24;
                context.fill(x, y, x + 2, y + h, barAlpha | 0x008A9BFF);
            }

            int textY = y + (h - 8) / 2;
            context.drawCenteredTextWithShadow(
                    MinecraftClient.getInstance().textRenderer,
                    this.getMessage(),
                    x + w / 2,
                    textY,
                    textColor
            );
        }
    }
}
