package de.qenox.teamchatmod.gui.widget;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public final class IntSliderWidget extends SliderWidget {

    private final int min;
    private final int max;
    private final String label;
    private final String suffix;
    private final IntConsumer onChange;
    private int current;

    public IntSliderWidget(int x, int y, int width, int height, String label, String suffix,
                           int min, int max, int initial, IntConsumer onChange) {
        super(x, y, width, height, Text.empty(), toFraction(initial, min, max));
        this.min = min;
        this.max = max;
        this.label = label;
        this.suffix = suffix;
        this.current = initial;
        this.onChange = onChange;
        updateMessage();
    }

    private static double toFraction(int value, int min, int max) {
        if (max == min) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, (value - min) / (double) (max - min)));
    }

    @Override
    protected void updateMessage() {
        setMessage(Text.literal(label + ": " + current + suffix));
    }

    @Override
    protected void applyValue() {
        current = (int) Math.round(min + this.value * (max - min));
        onChange.accept(current);
    }
}
