package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.kyloware.feature.Hotkey;

public class HotkeyOption extends Option<Hotkey> {
    public HotkeyOption(String name, Hotkey defaultValue) {
        super(name, defaultValue);
    }

    @Override
    public void parseValue(String serializedValue) {
        if (serializedValue == null || serializedValue.isBlank()) {
            return;
        }
        String[] parts = serializedValue.split(":");
        try {
            int code = Integer.parseInt(parts[0]);
            Hotkey.Mode mode = parts.length > 1 ? Hotkey.Mode.fromSerializedName(parts[1]) : Hotkey.Mode.TOGGLE;
            boolean mouse = parts.length > 2 && Boolean.parseBoolean(parts[2]);
            this.setValue(new Hotkey(code, mode, mouse));
        } catch (Exception ignored) {
        }
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null) {
            return;
        }
        if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            int code = object.has("code") ? object.get("code").getAsInt() : -1;
            Hotkey.Mode mode = object.has("state")
                    ? Hotkey.Mode.fromSerializedName(object.get("state").getAsString())
                    : Hotkey.Mode.TOGGLE;
            boolean mouse = object.has("mouse") && object.get("mouse").getAsBoolean();
            this.setValue(new Hotkey(code, mode, mouse));
        } else if (json.isJsonPrimitive()) {
            JsonPrimitive primitive = json.getAsJsonPrimitive();
            if (primitive.isNumber()) {
                this.setValue(Hotkey.toggle(primitive.getAsInt(), false));
            } else {
                this.parseValue(primitive.getAsString());
            }
        }
    }

    @Override
    public JsonElement toJson() {
        Hotkey hotkey = this.getValue();
        JsonObject object = new JsonObject();
        object.addProperty("code", hotkey.code());
        object.addProperty("state", hotkey.mode().getSerializedName());
        object.addProperty("mouse", hotkey.mouse());
        return object;
    }

    public String getDisplayName() {
        Hotkey hotkey = this.getValue();
        return hotkey == null || hotkey.isUnbound() ? "None" : hotkey.getDisplayName();
    }
}