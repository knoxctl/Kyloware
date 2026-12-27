package dev.kyloware.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.kyloware.client.GameAccess;
import dev.kyloware.client.Named;
import dev.kyloware.client.Switchable;
import dev.kyloware.config.ConfigCodec;
import dev.kyloware.option.Option;
import dev.kyloware.signals.FeatureToggleSignal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public abstract class Feature extends Named implements Switchable, GameAccess, ConfigCodec {
    private final FeatureCategory category;
    private final List<Option<?>> options;
    private Hotkey hotkey;
    private boolean enabled;
    private boolean drawn;

    public Feature(String name, String description, FeatureCategory category) {
        super(name);
        this.setDescription(description);
        this.category = category;
        this.options = new ArrayList<>();
        this.hotkey = Hotkey.UNBOUND;
        this.drawn = true;
    }

    public Feature(String name, FeatureCategory category) {
        this(name, "", category);
    }

    public <T extends Option<?>> T add(T option) {
        this.options.add(option);
        return option;
    }

    public boolean register(Option<?> option) {
        return this.options.add(option);
    }

    public boolean unregister(Option<?> option) {
        return this.options.remove(option);
    }

    public List<Option<?>> getOptions() {
        return this.options;
    }

    public FeatureCategory getCategory() {
        return this.category;
    }

    public Hotkey getHotkey() {
        return this.hotkey;
    }

    public void setHotkey(Hotkey hotkey) {
        this.hotkey = hotkey;
    }

    public void modifyHotkey(Function<Hotkey, Hotkey> modifier) {
        this.hotkey = modifier.apply(this.hotkey);
    }

    public boolean isDrawn() {
        return this.drawn;
    }

    public void setDrawn(boolean drawn) {
        this.drawn = drawn;
    }

    @Override
    public boolean isToggled() {
        return this.enabled;
    }

    @Override
    public void enable() {
        if (this.enabled) {
            return;
        }
        this.enabled = true;
        SIGNALS.register(this);
        SIGNALS.dispatch(new FeatureToggleSignal(this));
        this.onEnable();
    }

    @Override
    public void disable() {
        if (!this.enabled) {
            return;
        }
        SIGNALS.unregister(this);
        this.enabled = false;
        SIGNALS.dispatch(new FeatureToggleSignal(this));
        this.onDisable();
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public String getInfo() {
        return null;
    }

    public String getInfoString() {
        return this.getInfo() == null ? this.getName() : this.getName() + " [" + this.getInfo() + "]";
    }

    @Override
    public String getConfigName() {
        return this.getName();
    }

    @Override
    public void fromJson(JsonElement json) {
        if (!(json instanceof JsonObject object)) {
            return;
        }
        if (object.has("settings") && object.get("settings").isJsonObject()) {
            JsonObject settings = object.getAsJsonObject("settings");
            for (Option<?> option : this.options) {
                if (option.isExcludedFromConfig()) {
                    continue;
                }
                if (settings.has(option.getConfigName())) {
                    try {
                        option.fromJson(settings.get(option.getConfigName()));
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        if (object.has("drawn")) {
            this.setDrawn(object.get("drawn").getAsBoolean());
        }
        if (object.has("key")) {
            int code = object.get("key").getAsInt();
            Hotkey.Mode mode = object.has("state")
                    ? Hotkey.Mode.fromSerializedName(object.get("state").getAsString())
                    : Hotkey.Mode.TOGGLE;
            boolean mouse = object.has("mouse") && object.get("mouse").getAsBoolean();
            this.setHotkey(new Hotkey(code, mode, mouse));
        }
        if (object.has("enabled")) {
            this.setToggled(object.get("enabled").getAsBoolean());
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("enabled", this.enabled);
        object.addProperty("key", this.hotkey.code());
        object.addProperty("state", this.hotkey.mode().getSerializedName());
        object.addProperty("mouse", this.hotkey.mouse());
        object.addProperty("drawn", this.drawn);
        JsonObject settings = new JsonObject();
        for (Option<?> option : this.options) {
            if (!option.isGroupOnly() && !option.isExcludedFromConfig()) {
                try {
                    settings.add(option.getConfigName(), option.toJson());
                } catch (Exception ignored) {
                }
            }
        }
        object.add("settings", settings);
        return object;
    }
}