package com.undoo.client.modules.settings;

public class SliderSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double step;

    public SliderSetting(
        String name,
        double defaultValue,
        double min,
        double max,
        double step
    ) {
        super(name, clamp(defaultValue, min, max));

        this.min = min;
        this.max = max;
        this.step = step <= 0 ? 1.0 : step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    @Override
    public Double getValue() {
        return super.getValue();
    }

    @Override
    public void setValue(Double value) {
        if (value == null) return;

        double clamped = clamp(value, min, max);
        double stepped = min +
            Math.round((clamped - min) / step) * step;

        super.setValue(clamp(stepped, min, max));
    }

    private static double clamp(
        double value,
        double min,
        double max
    ) {
        return Math.max(min, Math.min(max, value));
    }
}
