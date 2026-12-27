package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.Predicate;

public class BoolOption extends Option<Boolean> {
    public BoolOption(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public BoolOption(String name, boolean defaultValue, Predicate<? super Boolean> visibilityPredicate) {
        super(name, defaultValue, visibilityPredicate);
    }

    public void toggle() {
        this.setValue(!this.getValue());
    }

    @Override
    public void parseValue(String serializedValue) {
        this.setValue(Boolean.parseBoolean(serializedValue));
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.setValue(json.getAsBoolean());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.getValue());
    }
}