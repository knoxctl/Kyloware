package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.Predicate;

public class ColorOption extends Option<Integer> {
    public ColorOption(String name, int defaultValue) {
        super(name, defaultValue);
    }

    public ColorOption(String name, int defaultValue, Predicate<? super Integer> visibilityPredicate) {
        super(name, defaultValue, visibilityPredicate);
    }

    public int getRed() {
        return (this.getValue() >> 16) & 0xFF;
    }

    public int getGreen() {
        return (this.getValue() >> 8) & 0xFF;
    }

    public int getBlue() {
        return this.getValue() & 0xFF;
    }

    public int getAlpha() {
        return (this.getValue() >> 24) & 0xFF;
    }

    @Override
    public void parseValue(String serializedValue) {
        try {
            String trimmed = serializedValue.startsWith("#") ? serializedValue.substring(1) : serializedValue;
            if (trimmed.length() == 6) {
                this.setValue(0xFF000000 | Integer.parseUnsignedInt(trimmed, 16));
            } else {
                this.setValue(Integer.parseUnsignedInt(trimmed, 16));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            if (json.getAsJsonPrimitive().isNumber()) {
                this.setValue(json.getAsInt());
            } else {
                this.parseValue(json.getAsString());
            }
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.getValue());
    }
}