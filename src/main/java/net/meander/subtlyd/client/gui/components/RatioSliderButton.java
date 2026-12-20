package net.meander.subtlyd.client.gui.components;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;

public class RatioSliderButton extends AbstractSliderButton {
    private final Component prefix;
    private final double[] steps;
    private final Consumer<Double> onValueChanged;

    private Double exactValue;

    public RatioSliderButton(int x, int y, int width, int height, Component prefix, double[] steps, double currentValue, Consumer<Double> onValueChanged) {
        super(x, y, width, height, Component.empty(), getRatio(currentValue, steps));
        this.prefix = prefix;
        this.steps = steps;
        this.onValueChanged = onValueChanged;
        this.exactValue = isStep(currentValue, steps) ? null : currentValue;

        updateMessage();
    }

    private static double getRatio(double value, double[] steps) {
        if (steps.length < 2) {
            return 0.0;
        }

        double clamped = Math.clamp(value, steps[0], steps[steps.length - 1]);
        int lower = 0;

        while (lower < steps.length - 2 && clamped >= steps[lower + 1]) {
            lower++;
        }

        double fraction = (clamped - steps[lower]) / (steps[lower + 1] - steps[lower]);

        return (lower + fraction) / (steps.length - 1);
    }

    private static boolean isStep(double value, double[] steps) {
        for (double step : steps) {
            if (step == value) {
                return true;
            }
        }

        return false;
    }

    private double getSnappedValue() {
        int index = (int) Math.round(value * (steps.length - 1));
        index = Math.clamp(index, 0, steps.length - 1);

        return steps[index];
    }

    @Override
    protected void updateMessage() {
        double realValue = exactValue != null ? exactValue : getSnappedValue();
        String formattedValue;

        if (realValue < 1.0) {
            int denominator = (int) Math.round(1.0 / realValue);

            formattedValue = "1/" + denominator;
        } else if (realValue == Math.floor(realValue)) {
            formattedValue = String.valueOf((int) realValue);
        } else {
            formattedValue = String.valueOf(realValue);
        }

        setMessage(Component.literal(String.format("%s: %s", prefix.getString(), formattedValue)));
    }

    @Override
    protected void applyValue() {
        double realValue = getSnappedValue();

        setRatioValue(realValue);
        onValueChanged.accept(realValue);
    }

    public void setRatioValue(final double newValue) {
        value = getRatio(newValue, steps);
        exactValue = isStep(newValue, steps) ? null : newValue;

        updateMessage();
    }
}