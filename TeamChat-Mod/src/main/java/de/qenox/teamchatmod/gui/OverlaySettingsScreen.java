package de.qenox.teamchatmod.gui;

import de.qenox.teamchatmod.config.ModConfig;
import de.qenox.teamchatmod.gui.widget.IntSliderWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public final class OverlaySettingsScreen extends Screen {

    private static final int COL_W = 150;
    private static final int ROW_H = 20;
    private static final int STEP = 22;
    private static final int HEADER_Y = 30;
    private static final int Y0 = 42;

    private static final String[] SEPARATORS = {": ", " » ", " >> ", " ▸ ", " | ", " - ", " · ", " :: "};

    private final Screen parent;
    private final ModConfig cfg = ModConfig.get();

    private int leftX;
    private int rightX;

    public OverlaySettingsScreen(Screen parent) {
        super(Text.literal("TeamChat Overlay"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        leftX = this.width / 2 - COL_W - 8;
        rightX = this.width / 2 + 8;
        boolean anchored = cfg.positionMode == ModConfig.PositionMode.ANCHORED;
        boolean free = !anchored;

        int ly = Y0;
        addChild(cycleButton(leftX, ly, this::modeLabel,
                () -> cfg.mode = next(cfg.mode, ModConfig.DisplayMode.values()), false), true);
        addChild(cycleButton(leftX, ly += STEP, this::positionModeLabel, () -> {
            cfg.positionMode = next(cfg.positionMode, ModConfig.PositionMode.values());
        }, true), true);
        addChild(cycleButton(leftX, ly += STEP, this::anchorLabel,
                () -> cfg.anchor = next(cfg.anchor, ModConfig.Anchor.values()), false), anchored);
        addChild(cycleButton(leftX, ly += STEP, this::alignLabel,
                () -> cfg.align = next(cfg.align, ModConfig.Align.values()), false), free);
        addChild(ButtonWidget.builder(Text.literal("Free position…"),
                        b -> client.setScreen(new OverlayPositionScreen(this)))
                .dimensions(leftX, ly += STEP, COL_W, ROW_H).build(), free);
        addChild(cycleButton(leftX, ly += STEP, this::separatorLabel, this::cycleSeparator, false), true);
        addChild(ButtonWidget.builder(Text.literal("Colours…"),
                        b -> client.setScreen(new OverlayColorScreen(this)))
                .dimensions(leftX, ly + STEP, COL_W, ROW_H).build(), true);

        int ry = Y0;
        addChild(cycleButton(rightX, ry, this::backgroundLabel,
                () -> cfg.backgroundEnabled = !cfg.backgroundEnabled, true), true);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Opacity", "%", 0, 100,
                cfg.backgroundOpacityPercent, v -> cfg.backgroundOpacityPercent = v), cfg.backgroundEnabled);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Scale", "%", 20, 200,
                cfg.scalePercent, v -> cfg.scalePercent = v), true);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Duration", "s", 1, 60,
                cfg.displaySeconds, v -> cfg.displaySeconds = v), true);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Max lines", "", 1, 30,
                cfg.maxLines, v -> cfg.maxLines = v), true);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Max width", "%", 20, 100,
                cfg.maxWidthPercent, v -> cfg.maxWidthPercent = v), true);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Margin X", "", 0, 100,
                cfg.marginX, v -> cfg.marginX = v), anchored);
        addChild(new IntSliderWidget(rightX, ry += STEP, COL_W, ROW_H, "Margin Y", "", 0, 100,
                cfg.marginY, v -> cfg.marginY = v), anchored);
        addChild(cycleButton(rightX, ry += STEP, this::shadowLabel,
                () -> cfg.textShadow = !cfg.textShadow, false), true);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 - 75, this.height - 28, 150, ROW_H).build());
    }

    private <T extends ClickableWidget> T addChild(T widget, boolean active) {
        widget.active = active;
        return addDrawableChild(widget);
    }

    private ButtonWidget cycleButton(int x, int y, Supplier<Text> label, Runnable onCycle, boolean rebuild) {
        return ButtonWidget.builder(label.get(), b -> {
            onCycle.run();
            if (rebuild) {
                clearAndInit();
            } else {
                b.setMessage(label.get());
            }
        }).dimensions(x, y, COL_W, ROW_H).build();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, this.width / 2, 14, 0xFFFFFF);
        context.drawText(textRenderer, Text.literal("Display & Position"), leftX, HEADER_Y, 0xFFFFFF55, false);
        context.drawText(textRenderer, Text.literal("Appearance"), rightX, HEADER_Y, 0xFFFFFF55, false);
    }

    @Override
    public void close() {
        cfg.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private Text modeLabel() {
        String v = switch (cfg.mode) {
            case OVERLAY -> "overlay only";
            case BOTH -> "overlay + chat";
            case CHAT -> "chat only (off)";
        };
        return Text.literal("Display: " + v);
    }

    private Text positionModeLabel() {
        return Text.literal("Position: " + (cfg.positionMode == ModConfig.PositionMode.FREE ? "free" : "anchored"));
    }

    private Text anchorLabel() {
        return Text.literal("Corner: " + prettify(cfg.anchor.name()));
    }

    private Text alignLabel() {
        return Text.literal("Alignment: " + prettify(cfg.align.name()));
    }

    private Text shadowLabel() {
        return Text.literal("Shadow: " + (cfg.textShadow ? "on" : "off"));
    }

    private Text backgroundLabel() {
        return Text.literal("Background: " + (cfg.backgroundEnabled ? "on" : "off"));
    }

    private Text separatorLabel() {
        return Text.literal("Separator: \"" + cfg.separator.strip() + "\"");
    }

    private void cycleSeparator() {
        int idx = -1;
        for (int i = 0; i < SEPARATORS.length; i++) {
            if (SEPARATORS[i].equals(cfg.separator)) {
                idx = i;
                break;
            }
        }
        cfg.separator = SEPARATORS[(idx + 1) % SEPARATORS.length];
    }

    private static <E extends Enum<E>> E next(E current, E[] values) {
        return values[(current.ordinal() + 1) % values.length];
    }

    private static String prettify(String enumName) {
        return enumName.toLowerCase().replace('_', '-');
    }
}
