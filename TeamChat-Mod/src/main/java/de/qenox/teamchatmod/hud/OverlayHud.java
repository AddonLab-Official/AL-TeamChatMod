package de.qenox.teamchatmod.hud;

import de.qenox.teamchatmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public final class OverlayHud {

    private static final long FADE_MS = 1_000L;
    private static final long RAINBOW_PERIOD_MS = 4_000L;
    private static final int MAX_STORED = 100;

    private static final int PAD_X = 3;
    private static final int LINE_GAP = 3;

    private final List<Entry> entries = new ArrayList<>();

    private record Entry(Text text, long createdAt) {
    }

    private record RenderLine(OrderedText text, float alpha) {
    }

    public synchronized void add(Text text) {
        entries.add(new Entry(text, System.currentTimeMillis()));
        while (entries.size() > MAX_STORED) {
            entries.remove(0);
        }
    }

    public synchronized void render(DrawContext context, MinecraftClient client) {
        ModConfig cfg = ModConfig.get();
        if (cfg.mode == ModConfig.DisplayMode.CHAT) {
            return;
        }
        if (entries.isEmpty() || client.options.hudHidden) {
            return;
        }

        long displayMs = cfg.displaySeconds * 1000L;
        long now = System.currentTimeMillis();
        entries.removeIf(e -> now - e.createdAt() >= displayMs);
        if (entries.isEmpty()) {
            return;
        }

        TextRenderer font = client.textRenderer;
        float scale = cfg.scalePercent / 100f;
        int lineHeight = font.fontHeight + LINE_GAP;

        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);

        int scaledWidth = (int) Math.ceil(client.getWindow().getScaledWidth() / scale);
        int scaledHeight = (int) Math.ceil(client.getWindow().getScaledHeight() / scale);
        int maxWidth = Math.max(40, Math.round(scaledWidth * cfg.maxWidthPercent / 100f));

        int from = Math.max(0, entries.size() - cfg.maxLines);
        List<RenderLine> lines = new ArrayList<>();
        for (int i = from; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            float alpha = alphaFor(now - entry.createdAt(), displayMs);
            for (OrderedText wrapped : font.wrapLines(entry.text(), maxWidth)) {
                lines.add(new RenderLine(wrapped, alpha));
            }
        }
        if (lines.isEmpty()) {
            context.getMatrices().popMatrix();
            return;
        }

        boolean free = cfg.positionMode == ModConfig.PositionMode.FREE;
        int originX = Math.round(scaledWidth * cfg.freeXPercent / 100f);
        int blockHeight = lines.size() * lineHeight;
        int startY = free
                ? Math.round(scaledHeight * cfg.freeYPercent / 100f) - blockHeight / 2
                : (cfg.anchor.isBottom() ? scaledHeight - cfg.marginY - blockHeight : cfg.marginY);

        int margin = 2;
        int[] widths = new int[lines.size()];
        int[] xs = new int[lines.size()];
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        for (int i = 0; i < lines.size(); i++) {
            int tw = font.getWidth(lines.get(i).text());
            widths[i] = tw;
            int x = free ? freeX(cfg.align, originX, tw)
                    : (cfg.anchor.isRight() ? scaledWidth - cfg.marginX - tw : cfg.marginX);
            xs[i] = x;
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x + tw);
        }
        int shiftX = 0;
        if (minX < margin) {
            shiftX = margin - minX;
        } else if (maxX > scaledWidth - margin) {
            shiftX = (scaledWidth - margin) - maxX;
        }
        startY = Math.max(margin, Math.min(startY, Math.max(margin, scaledHeight - margin - blockHeight)));

        float bgFactor = cfg.backgroundEnabled ? cfg.backgroundOpacityPercent / 100f : 0f;
        int baseTextRgb = cfg.textRainbow ? rainbowRgb(now) : (cfg.textColor & 0xFFFFFF);

        for (int i = 0; i < lines.size(); i++) {
            RenderLine line = lines.get(i);
            if (line.alpha() <= 0.02f) {
                continue;
            }
            int x = xs[i] + shiftX;
            int y = startY + i * lineHeight;
            int textWidth = widths[i];

            if (bgFactor > 0f) {
                int bgAlpha = (int) (0xFF * bgFactor * line.alpha()) << 24;
                context.fill(x - PAD_X, y - 1, x + textWidth + PAD_X, y + font.fontHeight + 1,
                        bgAlpha | (cfg.backgroundColor & 0xFFFFFF));
            }

            int textColor = ((int) (0xFF * line.alpha()) << 24) | baseTextRgb;
            context.drawText(font, line.text(), x, y, textColor, cfg.textShadow);
        }

        context.getMatrices().popMatrix();
    }

    private static int freeX(ModConfig.Align align, int originX, int textWidth) {
        return switch (align) {
            case LEFT -> originX;
            case CENTER -> originX - textWidth / 2;
            case RIGHT -> originX - textWidth;
        };
    }

    private static int rainbowRgb(long now) {
        float hue = (now % RAINBOW_PERIOD_MS) / (float) RAINBOW_PERIOD_MS;
        return MathHelper.hsvToRgb(hue, 0.9f, 1.0f) & 0xFFFFFF;
    }

    private static float alphaFor(long age, long displayMs) {
        long remaining = displayMs - age;
        if (remaining >= FADE_MS) {
            return 1.0f;
        }
        return Math.max(0f, remaining / (float) FADE_MS);
    }
}
