package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ActionOption extends Option<String> {
    private final Runnable action;

    public ActionOption(String name, Runnable action) {
        super(name, "Open");
        this.action = action;
    }

    public void run() {
        if (this.action != null) {
            this.action.run();
        }
    }

    @Override
    public void parseValue(String serializedValue) {
    }

    @Override
    public void fromJson(JsonElement json) {
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive("action");
    }
}