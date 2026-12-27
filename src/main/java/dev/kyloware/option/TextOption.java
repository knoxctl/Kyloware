package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.Predicate;

public class TextOption extends Option<String> {
    public TextOption(String name, String defaultValue) {
        super(name, defaultValue);
    }

    public TextOption(String name, String defaultValue, Predicate<? super String> visibilityPredicate) {
        super(name, defaultValue, visibilityPredicate);
    }

    @Override
    public void parseValue(String serializedValue) {
        this.setValue(serializedValue);
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.setValue(json.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.getValue());
    }
}