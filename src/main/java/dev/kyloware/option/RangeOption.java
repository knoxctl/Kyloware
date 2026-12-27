package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.Predicate;

public class RangeOption extends Option<Double> {
    private final double step;

    public RangeOption(String name, double defaultValue, double min, double max) {
        this(name, defaultValue, min, max, 0.1);
    }

    public RangeOption(String name, double defaultValue, double min, double max, double step) {
        super(name, defaultValue, min, max);
        this.step = step;
    }

    public RangeOption(String name, double defaultValue, double min, double max, double step, Predicate<? super Double> visibilityPredicate) {
        super(name, defaultValue, min, max, visibilityPredicate);
        this.step = step;
    }

    public double getStep() {
        return this.step;
    }

    public int getIntValue() {
        return this.getValue().intValue();
    }

    public float getFloatValue() {
        return this.getValue().floatValue();
    }

    @Override
    public void parseValue(String serializedValue) {
        try {
            this.setValue(Double.parseDouble(serializedValue));
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.setValue(json.getAsDouble());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.getValue());
    }
}