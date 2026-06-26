package de.qenox.teamchatmod.gui;

import de.qenox.teamchatmod.config.ModConfig;
import de.qenox.teamchatmod.gui.widget.IntSliderWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.math.MathHelper;

public final class OverlayColorScreen extends Screen {

    private static final int TEXT = 0;
    private static final int NAME = 1;
    private static final int SEP = 2;
    private static final int BG = 3;

    private static final String[] PRESET_NAMES = {"Red", "Yellow", "Green", "Blue", "White"};
    private static final int[] PRESET_COLORS = {0xFF5555, 0xFFFF55, 0x55FF55, 0x5555FF, 0xFFFFFF};

    private static final int COL_W = 70;
    private static final int COL_GAP = 6;
    private static final int SLIDERS_Y = 92;

    private final Screen parent;
    private final ModConfig cfg = ModConfig.get();

    private int startX;

    public OverlayColorScreen(Screen parent) {
        super(Text.literal("TeamChat — Colours"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int h = 20;

        int pw = 52;
        int gap = 6;
        int total = PRESET_COLORS.length * pw + (PRESET_COLORS.length - 1) * gap;
        int px = this.width / 2 - total / 2;
        for (int i = 0; i < PRESET_COLORS.length; i++) {
            int color = PRESET_COLORS[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(PRESET_NAMES[i]), b -> {
                cfg.textColor = color;
                cfg.textRainbow = false;
                clearAndInit();
            }).dimensions(px + i * (pw + gap), 36, pw, h).build());
        }

        addDrawableChild(ButtonWidget.builder(
                        Text.literal("Rainbow (text): " + (cfg.textRainbow ? "on" : "off")), b -> {
                            cfg.textRainbow = !cfg.textRainbow;
                            clearAndInit();
                        })
                .dimensions(this.width / 2 - 100, 60, 200, h).build());

        startX = this.width / 2 - (4 * COL_W + 3 * COL_GAP) / 2;
        addColumn(TEXT, columnX(0), !cfg.textRainbow);
        addColumn(NAME, columnX(1), true);
        addColumn(SEP, columnX(2), true);
        addColumn(BG, columnX(3), cfg.backgroundEnabled);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 - 75, this.height - 28, 150, h).build());
    }

    private int columnX(int index) {
        return startX + index * (COL_W + COL_GAP);
    }

    private void addColumn(int kind, int x, boolean active) {
        addChild(channelSlider(x, SLIDERS_Y, "R", 16, kind), active);
        addChild(channelSlider(x, SLIDERS_Y + 22, "G", 8, kind), active);
        addChild(channelSlider(x, SLIDERS_Y + 44, "B", 0, kind), active);
    }

    private <T extends ClickableWidget> T addChild(T widget, boolean active) {
        widget.active = active;
        return addDrawableChild(widget);
    }

    private IntSliderWidget channelSlider(int x, int y, String label, int shift, int kind) {
        int initial = colorOf(kind) >> shift & 0xFF;
        return new IntSliderWidget(x, y, COL_W, 20, label, "", 0, 255, initial,
                value -> setColorOf(kind, setChannel(colorOf(kind), shift, value)));
    }

    private int colorOf(int kind) {
        return switch (kind) {
            case TEXT -> cfg.textColor;
            case NAME -> cfg.nameColor;
            case SEP -> cfg.separatorColor;
            default -> cfg.backgroundColor;
        };
    }

    private void setColorOf(int kind, int value) {
        switch (kind) {
            case TEXT -> cfg.textColor = value;
            case NAME -> cfg.nameColor = value;
            case SEP -> cfg.separatorColor = value;
            default -> cfg.backgroundColor = value;
        }
    }

    private static int setChannel(int color, int shift, int value) {
        return (color & ~(0xFF << shift) | (value & 0xFF) << shift) & 0xFFFFFF;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, this.width / 2, 16, 0xFFFFFF);

        String[] headers = {"Text", "Name", "Sep.", "BG"};
        for (int i = 0; i < headers.length; i++) {
            int cx = columnX(i) + COL_W / 2;
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(headers[i]), cx, SLIDERS_Y - 11, 0xFFFFFF55);
        }

        int previewText = cfg.textRainbow
                ? MathHelper.hsvToRgb((System.currentTimeMillis() % 4000L) / 4000f, 0.9f, 1.0f) & 0xFFFFFF
                : cfg.textColor & 0xFFFFFF;

        int boxW = 200;
        int boxH = 28;
        int x = this.width / 2 - boxW / 2;
        int y = this.height - 56;
        if (cfg.backgroundEnabled) {
            context.fill(x, y, x + boxW, y + boxH, 0xFF000000 | (cfg.backgroundColor & 0xFFFFFF));
        }
        MutableText sample = Text.empty()
                .append(Text.literal("Steve").styled(s -> s.withColor(TextColor.fromRgb(cfg.nameColor & 0xFFFFFF))))
                .append(Text.literal(cfg.separator).styled(s -> s.withColor(TextColor.fromRgb(cfg.separatorColor & 0xFFFFFF))))
                .append(Text.literal("Hello team"));
        int tw = textRenderer.getWidth(sample);
        context.drawText(textRenderer, sample, this.width / 2 - tw / 2,
                y + (boxH - textRenderer.fontHeight) / 2, 0xFF000000 | previewText, cfg.textShadow);
    }

    @Override
    public void close() {
        cfg.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
