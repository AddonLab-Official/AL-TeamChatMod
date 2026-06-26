package de.qenox.teamchatmod.gui;

import de.qenox.teamchatmod.config.ModConfig;
import de.qenox.teamchatmod.gui.widget.IntSliderWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class OverlayPositionScreen extends Screen {

    private static final int BOX_W = 150;
    private static final int BOX_H = 24;

    private final Screen parent;
    private final ModConfig cfg = ModConfig.get();

    public OverlayPositionScreen(Screen parent) {
        super(Text.literal("TeamChat — Position"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        cfg.positionMode = ModConfig.PositionMode.FREE;

        int w = 200;
        int h = 20;
        int x = this.width / 2 - w / 2;
        int y = this.height - 96;

        addDrawableChild(new IntSliderWidget(x, y, w, h, "Position X", "%", 0, 100,
                cfg.freeXPercent, v -> cfg.freeXPercent = v));
        addDrawableChild(new IntSliderWidget(x, y + 24, w, h, "Position Y", "%", 0, 100,
                cfg.freeYPercent, v -> cfg.freeYPercent = v));

        addDrawableChild(ButtonWidget.builder(Text.literal("Center"), b -> {
            cfg.freeXPercent = 50;
            cfg.freeYPercent = 50;
            clearAndInit();
        }).dimensions(this.width / 2 - 155, this.height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back to corner"), b -> {
            cfg.positionMode = ModConfig.PositionMode.ANCHORED;
            close();
        }).dimensions(this.width / 2 - 50, this.height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 + 55, this.height - 30, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, this.width / 2, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Place freely with the sliders — preview:"), this.width / 2, 30, 0xFFAAAAAA);

        int cx = Math.round(this.width * cfg.freeXPercent / 100f);
        int cy = Math.round(this.height * cfg.freeYPercent / 100f);
        int x1 = cx - BOX_W / 2;
        int y1 = cy - BOX_H / 2;
        context.fill(x1 - 1, y1 - 1, x1 + BOX_W + 1, y1 + BOX_H + 1, 0xFFFFFFFF);
        context.fill(x1, y1, x1 + BOX_W, y1 + BOX_H, 0xC0000000);
        Text sample = Text.literal("TeamChat");
        context.drawText(textRenderer, sample, cx - textRenderer.getWidth(sample) / 2,
                cy - textRenderer.fontHeight / 2, 0xFFFFFFFF, true);
    }

    @Override
    public void close() {
        cfg.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
